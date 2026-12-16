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
    diffTrend: 'flat'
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
      const trend = await api.myTrend(1) || [];
      if (trend.length >= 2) {
        const prev = trend[trend.length - 2];
        const curr = trend[trend.length - 1];
        const diff = fmt.visionDiff(curr.leftEye, prev.leftEye);
        this.setData({ diffText: diff.text, diffTrend: diff.trend });
      } else {
        this.setData({ diffText: '首次记录，暂无对比', diffTrend: 'flat' });
      }
    } catch (e) {
      // 静默
    }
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
