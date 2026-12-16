// 调查问卷页：结构化问卷 + 我的提交记录
const api = require('../../utils/api');
const auth = require('../../utils/auth');

Page({
  data: {
    deviceHours: '',
    wearGlasses: 0,
    regularCheck: 0,
    lateNight: 0,
    remark: '',
    submitting: false,
    list: [],
    loading: false
  },

  onLoad() {
    if (!auth.isLogin()) {
      wx.navigateTo({ url: '/pages/login/login' });
      return;
    }
    this.loadHistory();
  },

  async loadHistory() {
    try {
      const list = await api.mySurveys() || [];
      this.setData({ list });
    } catch (e) {
      // 静默
    }
  },

  onHoursInput(e) {
    this.setData({ deviceHours: e.detail.value });
  },

  onRemarkInput(e) {
    this.setData({ remark: e.detail.value });
  },

  onWearChange(e) {
    this.setData({ wearGlasses: e.detail.value ? 1 : 0 });
  },

  onCheckChange(e) {
    this.setData({ regularCheck: e.detail.value ? 1 : 0 });
  },

  onLateChange(e) {
    this.setData({ lateNight: e.detail.value ? 1 : 0 });
  },

  async submit() {
    if (this.data.submitting) return;
    const hours = Number(this.data.deviceHours);
    if (this.data.deviceHours === '' || isNaN(hours) || hours < 0 || hours > 24) {
      wx.showToast({ title: '请填写 0~24 小时的设备使用时长', icon: 'none' });
      return;
    }
    this.setData({ submitting: true });
    try {
      await api.submitSurvey({
        deviceHours: hours,
        wearGlasses: this.data.wearGlasses,
        regularCheck: this.data.regularCheck,
        lateNight: this.data.lateNight,
        remark: this.data.remark || undefined
      });
      wx.showToast({ title: '提交成功', icon: 'success' });
      this.setData({ deviceHours: '', wearGlasses: 0, regularCheck: 0, lateNight: 0, remark: '' });
      this.loadHistory();
    } catch (e) {
      // 统一提示
    } finally {
      this.setData({ submitting: false });
    }
  }
});
