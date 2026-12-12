// app.js - 小程序入口
App({
  globalData: {
    userInfo: null,
    // 集中配置后端地址：真机调试改成本机局域网IP，如 'http://192.168.1.100:8888'
    apiBaseUrl: 'http://localhost:8888'
  },

  onLaunch: function () {
    // 启动时恢复登录态
    const token = wx.getStorageSync('token');
    if (token && token !== '') {
      this.globalData.userInfo = wx.getStorageSync('userInfo') || null;
    }
  },

  /**
   * 统一请求封装：自动附加 baseUrl 与 X-Token 头
   * @param {object} opt {url, method, data, success, fail}
   */
  request: function (opt) {
    const token = wx.getStorageSync('token');
    wx.request({
      url: this.globalData.apiBaseUrl + opt.url,
      method: opt.method || 'GET',
      header: Object.assign(
        { 'Content-Type': 'application/x-www-form-urlencoded' },
        token ? { 'X-Token': token } : {},
        opt.header || {}
      ),
      data: opt.data || {},
      success: opt.success,
      fail: opt.fail || function () {
        wx.showToast({ title: '网络错误，请重试', icon: 'none' });
      }
    });
  },

  /**
   * 检查登录态，未登录则跳转登录页
   * @returns {boolean} 是否已登录
   */
  checkLogin: function () {
    const token = wx.getStorageSync('token');
    if (!token || token === '') {
      wx.redirectTo({ url: '/pages/login/login' });
      return false;
    }
    return true;
  },

  login: function (callback) {
    // 登录逻辑（统一由 login.js 处理）
  },
  makeAppointment: function (data, callback) {
    // 预约逻辑
  },
  sendMessage: function (data, callback) {
    // 留言逻辑
  }
});
