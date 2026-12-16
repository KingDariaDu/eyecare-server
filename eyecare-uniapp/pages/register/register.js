// 注册页
const api = require('../../utils/api');
const v = require('../../utils/validate');

Page({
  data: {
    username: '',
    password: '',
    confirmPassword: '',
    phone: '',
    name: '',
    loading: false
  },

  onInput(e) {
    const field = e.currentTarget.dataset.field;
    this.setData({ [field]: e.detail.value });
  },

  async handleRegister() {
    if (this.data.loading) return;
    const err = v.checkUsername(this.data.username)
      || v.checkPassword(this.data.password)
      || v.checkPhone(this.data.phone);
    if (err) {
      wx.showToast({ title: err, icon: 'none' });
      return;
    }
    if (this.data.password !== this.data.confirmPassword) {
      wx.showToast({ title: '两次输入的密码不一致', icon: 'none' });
      return;
    }
    this.setData({ loading: true });
    try {
      await api.register({
        username: this.data.username.trim(),
        password: this.data.password,
        phone: this.data.phone,
        name: this.data.name || undefined
      });
      wx.showToast({ title: '注册成功', icon: 'success' });
      setTimeout(() => {
        wx.navigateBack();
      }, 600);
    } catch (e) {
      // 统一提示
    } finally {
      this.setData({ loading: false });
    }
  },

  goLogin() {
    wx.navigateBack();
  }
});
