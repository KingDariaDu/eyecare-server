// 检查结果页：最近一次结果 + 视力趋势 + 历史记录
const api = require('../../utils/api');
const auth = require('../../utils/auth');
const fmt = require('../../utils/format');

Page({
  data: {
    isLogin: false,
    list: [],
    total: 0,
    pageNum: 1,
    pageSize: 10,
    hasMore: true,
    loading: false,
    latest: null,
    diffText: '',
    diffTrend: 'flat',
    trend: [],
    canChart: false
  },

  onShow() {
    const logged = auth.isLogin();
    this.setData({ isLogin: logged });
    if (logged) {
      this.loadList(true);
      this.loadTrend();
    }
  },

  async loadList(reset) {
    const pageNum = reset ? 1 : this.data.pageNum;
    if (!reset && !this.data.hasMore) return;
    this.setData({ loading: true });
    try {
      const page = await api.myResults(pageNum, this.data.pageSize);
      const records = page.records || [];
      const list = reset ? records : this.data.list.concat(records);
      this.setData({
        list,
        total: page.total,
        pageNum: pageNum + 1,
        hasMore: list.length < page.total,
        latest: reset ? (records[0] || null) : this.data.latest
      });
    } catch (e) {
      // 静默
    } finally {
      this.setData({ loading: false });
    }
  },

  async loadTrend() {
    try {
      const trend = (await api.myTrend(1)) || [];
      const usable = trend.filter((t) => t.leftEye != null || t.rightEye != null);
      if (trend.length >= 2) {
        const prev = trend[trend.length - 2];
        const curr = trend[trend.length - 1];
        const diff = fmt.visionDiff(curr.leftEye, prev.leftEye);
        this.setData({ diffText: diff.text, diffTrend: diff.trend });
      } else {
        this.setData({ diffText: '首次记录，暂无对比', diffTrend: 'flat' });
      }
      this.setData({ trend: usable, canChart: usable.length >= 2 }, () => {
        if (usable.length >= 2) {
          // 等 canvas 节点渲染完成再绘制
          setTimeout(() => this.drawTrendChart(), 60);
        }
      });
    } catch (e) {
      // 静默
    }
  },

  /** 用 canvas 2d 绘制左右眼视力折线图（无第三方依赖） */
  drawTrendChart() {
    const pts = this.data.trend;
    if (!pts || pts.length < 2) return;
    wx.createSelectorQuery().in(this).select('#trendCanvas')
      .fields({ node: true, size: true })
      .exec((res) => {
        const item = res && res[0];
        if (!item || !item.node) return;
        const canvas = item.node;
        const ctx = canvas.getContext('2d');
        let dpr = 2;
        try {
          const info = wx.getWindowInfo ? wx.getWindowInfo() : wx.getSystemInfoSync();
          dpr = info.pixelRatio || 2;
        } catch (e) {
          dpr = 2;
        }
        const W = item.width;
        const H = item.height;
        canvas.width = W * dpr;
        canvas.height = H * dpr;
        ctx.setTransform(1, 0, 0, 1, 0, 0);
        ctx.scale(dpr, dpr);
        ctx.clearRect(0, 0, W, H);

        const padL = 34;
        const padR = 12;
        const padT = 14;
        const padB = 22;
        const plotW = W - padL - padR;
        const plotH = H - padT - padB;

        const values = [];
        pts.forEach((p) => {
          if (p.leftEye != null) values.push(Number(p.leftEye));
          if (p.rightEye != null) values.push(Number(p.rightEye));
        });
        if (!values.length) return;

        let min = Math.min.apply(null, values);
        let max = Math.max.apply(null, values);
        if (max - min < 0.3) {
          min -= 0.15;
          max += 0.15;
        }
        min = Math.floor(min * 10) / 10 - 0.1;
        max = Math.ceil(max * 10) / 10 + 0.1;
        if (max - min < 0.5) max = min + 0.5;

        const yOf = (v) => padT + plotH - ((Number(v) - min) / (max - min)) * plotH;
        const xOf = (i) => padL + (pts.length === 1 ? plotW / 2 : (plotW * i) / (pts.length - 1));

        // 横向网格 + 纵轴刻度
        ctx.lineWidth = 1;
        ctx.font = '10px sans-serif';
        const steps = 4;
        for (let s = 0; s <= steps; s++) {
          const val = min + ((max - min) * s) / steps;
          const y = yOf(val);
          ctx.strokeStyle = '#eef2f7';
          ctx.beginPath();
          ctx.moveTo(padL, y);
          ctx.lineTo(W - padR, y);
          ctx.stroke();
          ctx.fillStyle = '#9aa7b4';
          ctx.fillText(val.toFixed(1), 5, y + 3.5);
        }

        // 左右眼折线
        const series = [
          { key: 'leftEye', color: '#1E90FF' },
          { key: 'rightEye', color: '#00B578' }
        ];
        series.forEach((s) => {
          ctx.strokeStyle = s.color;
          ctx.lineWidth = 2;
          ctx.lineJoin = 'round';
          ctx.lineCap = 'round';
          ctx.beginPath();
          let started = false;
          pts.forEach((p, i) => {
            const v = p[s.key];
            if (v == null) return;
            const x = xOf(i);
            const y = yOf(v);
            if (!started) {
              ctx.moveTo(x, y);
              started = true;
            } else {
              ctx.lineTo(x, y);
            }
          });
          ctx.stroke();

          pts.forEach((p, i) => {
            const v = p[s.key];
            if (v == null) return;
            const x = xOf(i);
            const y = yOf(v);
            ctx.fillStyle = '#ffffff';
            ctx.beginPath();
            ctx.arc(x, y, 4, 0, Math.PI * 2);
            ctx.fill();
            ctx.fillStyle = s.color;
            ctx.beginPath();
            ctx.arc(x, y, 3, 0, Math.PI * 2);
            ctx.fill();
          });
        });

        // 横轴日期
        ctx.fillStyle = '#9aa7b4';
        ctx.font = '10px sans-serif';
        const labelOf = (p) => String(p.examTime || '').slice(5, 10);
        const idxs = pts.length <= 4
          ? pts.map((_, i) => i)
          : [0, Math.floor((pts.length - 1) / 2), pts.length - 1];
        idxs.forEach((i) => {
          const text = labelOf(pts[i]);
          const w = ctx.measureText(text).width;
          const x = Math.min(Math.max(xOf(i) - w / 2, padL - 6), W - padR - w);
          ctx.fillText(text, x, H - 6);
        });
      });
  },

  loadMore() {
    this.loadList(false);
  },

  goAppointment() {
    wx.switchTab({ url: '/pages/appointment/appointment' });
  },

  goLogin() {
    wx.navigateTo({ url: '/pages/login/login' });
  }
});
