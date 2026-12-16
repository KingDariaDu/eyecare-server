// 检测结果录入页：从"我的已确认预约"中选择，填写左右眼视力
const api = require('../../utils/api');
const auth = require('../../utils/auth');
const v = require('../../utils/validate');

Page({
  data: {
    appointments: [],
    index: -1,
    leftEye: '',
    rightEye: '',
    remark: '',
    submitting: false,
    preAppointmentId: null,
    preExamId: null
  },

  onLoad(options) {
    this.setData({
      preAppointmentId: options.appointmentId ? Number(options.appointmentId) : null,
      preExamId: options.examId ? Number(options.examId) : null
    });
    if (!auth.isLogin()) {
      wx.navigateTo({ url: '/pages/login/login' });
      return;
    }
    this.loadAppointments();
  },

  async loadAppointments() {
    try {
      const page = await api.myAppointments(1, 100);
      const records = (page.records || []).filter((a) => a.status === 1 || a.status === 2);
      const appointments = records.map((a) => ({
        id: a.id,
        examId: a.examId,
        label: a.examName + ' · ' + a.appointmentTime + (a.status === 2 ? '（已完成，可更新）' : '')
      }));
      let index = -1;
      if (this.data.preAppointmentId) {
        index = appointments.findIndex((a) => a.id === this.data.preAppointmentId);
      }
      if (index < 0 && appointments.length > 0) index = 0;
      this.setData({ appointments, index });
    } catch (e) {
      // 静默
    }
  },

  onAppointmentChange(e) {
    this.setData({ index: Number(e.detail.value) });
  },

  onLeftInput(e) {
    this.setData({ leftEye: e.detail.value });
  },

  onRightInput(e) {
    this.setData({ rightEye: e.detail.value });
  },

  onRemarkInput(e) {
    this.setData({ remark: e.detail.value });
  },

  async submit() {
    if (this.data.submitting) return;
    if (this.data.index < 0) {
      wx.showToast({ title: '请选择预约记录', icon: 'none' });
      return;
    }
    const err = v.checkVision(this.data.leftEye) || v.checkVision(this.data.rightEye);
    if (err) {
      wx.showToast({ title: err, icon: 'none' });
      return;
    }
    const target = this.data.appointments[this.data.index];
    this.setData({ submitting: true });
    try {
      await api.createResult({
        appointmentId: target.id,
        examId: target.examId,
        leftEye: Number(this.data.leftEye),
        rightEye: Number(this.data.rightEye),
        remark: this.data.remark || undefined
      });
      wx.showToast({ title: '录入成功', icon: 'success' });
      setTimeout(() => {
        wx.navigateTo({ url: '/pages/result/result' });
      }, 700);
    } catch (e) {
      // 统一提示
    } finally {
      this.setData({ submitting: false });
    }
  }
});
