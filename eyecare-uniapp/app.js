/**
 * app.js - 小程序入口
 * 职责：全局配置、登录态初始化、统一请求封装（Promise）、401 自动跳登录
 */
const BASE_URL = 'http://localhost:8888/api/v1'; // 真机调试改为电脑局域网 IP
const TOKEN_KEY = 'token';
const USER_KEY = 'userInfo';

App({
  globalData: {
    baseUrl: BASE_URL,
    userInfo: null
  },

  onLaunch() {
    const user = wx.getStorageSync(USER_KEY);
    if (user) {
      this.globalData.userInfo = user;
    }
  },

  /** 当前是否已登录 */
  isLogin() {
    return !!wx.getStorageSync(TOKEN_KEY);
  },

  /**
   * 统一请求封装
   * @param {object} options {url, method, data, loading, silent}
   * @returns {Promise<any>} resolve 业务数据 data
   */
  request(options) {
    const { url, method = 'GET', data = {}, loading = false, silent = false } = options;
    const token = wx.getStorageSync(TOKEN_KEY);
    return new Promise((resolve, reject) => {
      if (loading) {
        wx.showLoading({ title: '加载中', mask: true });
      }
      wx.request({
        url: BASE_URL + url,
        method,
        data,
        header: Object.assign(
          { 'Content-Type': 'application/json' },
          token ? { 'X-Token': token } : {}
        ),
        timeout: 15000,
        success: (res) => {
          const body = res.data || {};
          if (body.code === 0) {
            resolve(body.data);
            return;
          }
          // 登录失效：清空本地态并跳转登录页
          if (body.code === 401) {
            this.clearLogin();
            const pages = getCurrentPages();
            const current = pages.length ? pages[pages.length - 1].route : '';
            if (current !== 'pages/login/login') {
              wx.showToast({ title: '登录已失效，请重新登录', icon: 'none' });
              setTimeout(() => {
                wx.reLaunch({ url: '/pages/login/login' });
              }, 600);
            }
            reject(new Error(body.msg || '登录已失效'));
            return;
          }
          if (!silent) {
            wx.showToast({ title: body.msg || '请求失败', icon: 'none' });
          }
          reject(new Error(body.msg || '请求失败'));
        },
        fail: () => {
          if (!silent) {
            wx.showToast({ title: '网络异常，请检查后端是否启动', icon: 'none' });
          }
          reject(new Error('网络异常'));
        },
        complete: () => {
          if (loading) wx.hideLoading();
        }
      });
    });
  },

  /** 保存登录态 */
  setLogin(token, user) {
    wx.setStorageSync(TOKEN_KEY, token);
    wx.setStorageSync(USER_KEY, user);
    this.globalData.userInfo = user;
  },

  /** 清空登录态 */
  clearLogin() {
    wx.removeStorageSync(TOKEN_KEY);
    wx.removeStorageSync(USER_KEY);
    this.globalData.userInfo = null;
  },

  /** 获取本地缓存的用户信息 */
  getUser() {
    return wx.getStorageSync(USER_KEY) || null;
  },

  /** 未登录时跳转登录页，返回是否已登录 */
  requireLogin() {
    if (this.isLogin()) return true;
    wx.navigateTo({ url: '/pages/login/login' });
    return false;
  }
});
