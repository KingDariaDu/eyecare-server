// 预约页：创建预约 + 我的预约列表（取消 / 录入结果 / 查看结果）
const api = require('../../utils/api');
const auth = require('../../utils/auth');
const fmt = require('../../utils/format');

function today() {
  const d = new Date();
  const p = (n) => String(n).padStart(2, '0');
  return d.getFullYear() + '-' + p(d.getMonth() + 1) + '-' + p(d.getDate());
}

Page({
  data: {
    isLogin: false,
    exams: [],
    examIndex: -1,
    today: today(),
    date: today(),
    remark: '',
    list: [],
    total: 0,
    pageNum: 1,
    pageSize: 10,
    hasMore: true,
    submitting: false,
    loading: false
  },

  onLoad() {
    this.loadExams();
  },

  onShow() {
    const logged = auth.isLogin();
    this.setData({ isLogin: logged });
    if (logged) {
      this.loadList(true);
    }
  },

  async loadExams() {
    try {
      const exams = await api.listExams();
      this.setData({ exams });
    } catch (e) {
      // 静默
    }
  },

  async loadList(reset) {
    const pageNum = reset ? 1 : this.data.pageNum;
    if (!reset && !this.data.hasMore) return;
    this.setData({ loading: true });
    try {
      const page = await api.myAppointments(pageNum, this.data.pageSize);
      const records = (page.records || []).map((item) => {
        item.statusText = fmt.statusText(item.status);
        item.statusClass = fmt.statusClass(item.status);
        return item;
      });
      const list = reset ? records : this.data.list.concat(records);
      this.setData({
        list,
        total: page.total,
        pageNum: pageNum + 1,
        hasMore: list.length < page.total
      });
    } catch (e) {
      // 静默
    } finally {
      this.setData({ loading: false });
    }
  },

  onExamChange(e) {
    this.setData({ examIndex: Number(e.detail.value) });
  },

  onDateChange(e) {
    this.setData({ date: e.detail.value });
  },

  onRemarkInput(e) {
    this.setData({ remark: e.detail.value });
  },

  async submit() {
    if (this.data.submitting) return;
    if (!this.data.isLogin) {
      wx.navigateTo({ url: '/pages/login/login' });
      return;
    }
    if (this.data.examIndex < 0) {
      wx.showToast({ title: '请选择检查项目', icon: 'none' });
      return;
    }
    if (!this.data.date) {
      wx.showToast({ title: '请选择预约日期', icon: 'none' });
      return;
    }
    this.setData({ submitting: true });
    try {
      await api.createAppointment({
        examId: this.data.exams[this.data.examIndex].id,
        appointmentTime: this.data.date,
        remark: this.data.remark || undefined
      });
      wx.showToast({ title: '预约成功', icon: 'success' });
      this.setData({ remark: '' });
      await this.loadList(true);
    } catch (e) {
      // 统一提示
    } finally {
      this.setData({ submitting: false });
    }
  },

  loadMore() {
    this.loadList(false);
  },

  cancel(e) {
    const id = e.currentTarget.dataset.id;
    wx.showModal({
      title: '取消预约',
      content: '确认取消这条预约吗？',
      confirmColor: '#ff4d4f',
      success: async (res) => {
        if (!res.confirm) return;
        try {
          await api.cancelAppointment(id);
          wx.showToast({ title: '已取消', icon: 'success' });
          this.loadList(true);
        } catch (err) {
          // 统一提示
        }
      }
    });
  },

  goDetect(e) {
    const { id, exam, name } = e.currentTarget.dataset;
    wx.navigateTo({
      url: '/pages/eyecare/eyecare?appointmentId=' + id + '&examId=' + exam + '&examName=' + encodeURIComponent(name || '')
    });
  },

  goResult() {
    wx.navigateTo({ url: '/pages/result/result' });
  },

  goLogin() {
    wx.navigateTo({ url: '/pages/login/login' });
  }
});
