// 我的：个人资料维护 + 修改密码 + 退出登录
const api = require('../../utils/api');
const auth = require('../../utils/auth');
const v = require('../../utils/validate');

const GENDERS = ['男', '女', '其他'];

// WXML 不支持方法调用，头像文字在 JS 侧算好
function avatarOf(user) {
  const name = (user && (user.name || user.username)) || '?';
  return String(name).charAt(0);
}

Page({
  data: {
    isLogin: false,
    user: null,
    avatar: '?',
    form: { name: '', gender: '男', age: '', email: '', phone: '' },
    genderIndex: 0,
    genders: GENDERS,
    stats: { appointmentCount: 0, completedCount: 0, resultCount: 0 },
    saving: false,
    showPwd: false,
    pwd: { oldPassword: '', newPassword: '' }
  },

  onShow() {
    const logged = auth.isLogin();
    this.setData({ isLogin: logged });
    if (logged) {
      this.loadProfile();
      this.loadStats();
    }
  },

  async loadProfile() {
    try {
      const user = await api.me();
      auth.updateUser(user);
      const genderIndex = Math.max(0, GENDERS.indexOf(user.gender));
      this.setData({
        user,
        avatar: avatarOf(user),
        genderIndex,
        form: {
          name: user.name || '',
          gender: GENDERS[genderIndex],
          age: user.age || '',
          email: user.email || '',
          phone: user.phone || ''
        }
      });
    } catch (e) {
      // 静默
    }
  },

  async loadStats() {
    try {
      const stats = await api.myStats();
      this.setData({ stats });
    } catch (e) {
      // 静默
    }
  },

  onFormInput(e) {
    const field = e.currentTarget.dataset.field;
    this.setData({ ['form.' + field]: e.detail.value });
  },

  onGenderChange(e) {
    const genderIndex = Number(e.detail.value);
    this.setData({ genderIndex, 'form.gender': GENDERS[genderIndex] });
  },

  async saveProfile() {
    if (this.data.saving) return;
    const f = this.data.form;
    if (f.age !== '' && (Number(f.age) < 1 || Number(f.age) > 120)) {
      wx.showToast({ title: '请输入 1~120 的年龄', icon: 'none' });
      return;
    }
    if (f.phone && v.checkPhone(f.phone)) {
      wx.showToast({ title: v.checkPhone(f.phone), icon: 'none' });
      return;
    }
    this.setData({ saving: true });
    try {
      const user = await api.updateProfile({
        name: f.name || undefined,
        gender: f.gender,
        age: f.age === '' ? undefined : Number(f.age),
        email: f.email || undefined,
        phone: f.phone || undefined
      });
      auth.updateUser(user);
      this.setData({ user, avatar: avatarOf(user) });
      wx.showToast({ title: '保存成功', icon: 'success' });
    } catch (e) {
      // 统一提示
    } finally {
      this.setData({ saving: false });
    }
  },

  togglePwd() {
    this.setData({ showPwd: !this.data.showPwd, pwd: { oldPassword: '', newPassword: '' } });
  },

  onPwdInput(e) {
    const field = e.currentTarget.dataset.field;
    this.setData({ ['pwd.' + field]: e.detail.value });
  },

  async submitPwd() {
    const p = this.data.pwd;
    if (!p.oldPassword) {
      wx.showToast({ title: '请输入旧密码', icon: 'none' });
      return;
    }
    const err = v.checkPassword(p.newPassword);
    if (err) {
      wx.showToast({ title: err, icon: 'none' });
      return;
    }
    try {
      await api.changePassword(p.oldPassword, p.newPassword);
      wx.showToast({ title: '密码已修改', icon: 'success' });
      this.setData({ showPwd: false, pwd: { oldPassword: '', newPassword: '' } });
    } catch (e) {
      // 统一提示
    }
  },

  logout() {
    wx.showModal({
      title: '退出登录',
      content: '确认退出当前账号吗？',
      success: async (res) => {
        if (!res.confirm) return;
        try {
          await api.logout();
        } catch (e) {
          // 忽略服务端登出失败，本地照常清理
        }
        auth.clearLogin();
        wx.reLaunch({ url: '/pages/login/login' });
      }
    });
  },

  goLogin() {
    wx.navigateTo({ url: '/pages/login/login' });
  },

  goAppointment() {
    wx.switchTab({ url: '/pages/appointment/appointment' });
  },

  goResult() {
    wx.navigateTo({ url: '/pages/result/result' });
  }
});
