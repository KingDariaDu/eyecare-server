// 首页：登录态感知 + 数据概览 + 功能入口
const api = require('./utils/api');
const { getUser, isLogin } = require('./utils/auth');
const { statusText, statusClass } = require('./utils/format');

Page({
  data: {
    isLogin: false,
    greetingName: '',
    stats: { appointmentCount: 0, pendingCount: 0, resultCount: 0 },
    latest: null,
    loading: false
  },

  onShow() {
    const logged = isLogin();
    this.setData({ isLogin: logged });
    if (logged) {
      this.loadHome();
    } else {
      this.setData({
        greetingName: '',
        stats: { appointmentCount: 0, pendingCount: 0, resultCount: 0 },
        latest: null
      });
    }
  },

  async loadHome() {
    const user = getUser();
    this.setData({ greetingName: (user && (user.name || user.username)) || '用户' });
    try {
      const [stats, appts] = await Promise.all([
        api.myStats(),
        api.myAppointments(1, 1)
      ]);
      const latest = appts && appts.records && appts.records.length ? appts.records[0] : null;
      if (latest) {
        latest.statusText = statusText(latest.status);
        latest.statusClass = statusClass(latest.status);
      }
      this.setData({ stats, latest });
    } catch (e) {
      // 401 由全局处理，其它错误静默
    }
  },

  goLogin() {
    wx.navigateTo({ url: '/pages/login/login' });
  },

  goAppointment() {
    wx.switchTab({ url: '/pages/appointment/appointment' });
  },

  goResult() {
    if (!isLogin()) return this.goLogin();
    wx.navigateTo({ url: '/pages/result/result' });
  },

  goSurvey() {
    if (!isLogin()) return this.goLogin();
    wx.navigateTo({ url: '/pages/survey/survey' });
  },

  goMessage() {
    if (!isLogin()) return this.goLogin();
    wx.navigateTo({ url: '/pages/message/message' });
  },

  goUser() {
    wx.switchTab({ url: '/pages/user/user' });
  }
});
