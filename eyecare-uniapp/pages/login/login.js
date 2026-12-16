// 登录页：登录 + 忘记密码（凭用户名+手机号重置）
const api = require('../../utils/api');
const auth = require('../../utils/auth');
const v = require('../../utils/validate');

Page({
  data: {
    username: '',
    password: '',
    loading: false,
    showReset: false,
    resetForm: { username: '', phone: '', newPassword: '' }
  },

  onLoad() {
    if (auth.isLogin()) {
      wx.switchTab({ url: '/eyecare' });
    }
  },

  onUsernameInput(e) {
    this.setData({ username: e.detail.value });
  },

  onPasswordInput(e) {
    this.setData({ password: e.detail.value });
  },

  async handleLogin() {
    if (this.data.loading) return;
    const err = v.checkUsername(this.data.username) || v.checkPassword(this.data.password);
    if (err) {
      wx.showToast({ title: err, icon: 'none' });
      return;
    }
    this.setData({ loading: true });
    try {
      const data = await api.login(this.data.username.trim(), this.data.password);
      auth.setLogin(data.token, data.user);
      wx.showToast({ title: '登录成功', icon: 'success' });
      setTimeout(() => {
        wx.switchTab({ url: '/eyecare' });
      }, 500);
    } catch (e) {
      // 错误提示已由请求层统一处理
    } finally {
      this.setData({ loading: false });
    }
  },

  goRegister() {
    wx.navigateTo({ url: '/pages/register/register' });
  },

  goHome() {
    wx.switchTab({ url: '/eyecare' });
  },

  toggleReset() {
    this.setData({ showReset: !this.data.showReset });
  },

  onResetInput(e) {
    const field = e.currentTarget.dataset.field;
    this.setData({ ['resetForm.' + field]: e.detail.value });
  },

  async submitReset() {
    const f = this.data.resetForm;
    const err = v.checkUsername(f.username) || v.checkPhone(f.phone) || v.checkPassword(f.newPassword);
    if (err) {
      wx.showToast({ title: err, icon: 'none' });
      return;
    }
    try {
      await api.resetPassword({ username: f.username.trim(), phone: f.phone, newPassword: f.newPassword });
      wx.showToast({ title: '密码已重置', icon: 'success' });
      this.setData({ showReset: false, resetForm: { username: '', phone: '', newPassword: '' } });
    } catch (e) {
      // 统一提示
    }
  }
});
