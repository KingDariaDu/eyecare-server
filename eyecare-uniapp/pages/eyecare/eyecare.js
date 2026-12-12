Page({
  onLoad(options) {
    const token = wx.getStorageSync('token');
    if (!token || token === '') {
      wx.redirectTo({ url: '/pages/login/login' });
    }
  },
  submitForm: function(e) {
    const formData = e.detail.value;
    const eyeData = {
      left_eye: formData.left_eye,
      right_eye: formData.right_eye
    };
    
    wx.request({
      url: 'http://localhost:8888/result/create',
      method: 'POST',
      header: {
        'Content-Type': 'application/x-www-form-urlencoded'
      },
      data: {
        appointmentId: formData.appointmentId,
        examId: formData.examId,
        data: JSON.stringify(eyeData)
      },
      success(res) {
        wx.showToast({
          title: '提交成功',
          icon: 'success'
        });
      },
      fail(err) {
        wx.showToast({
          title: '提交失败',
          icon: 'error'
        });
      }
    });
  }
});