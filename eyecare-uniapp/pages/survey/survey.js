Page({
  onLoad(options) {
    const token = wx.getStorageSync('token');
    if (!token || token === '') {
      wx.redirectTo({ url: '/pages/login/login' });
    }
  },
  data: {
    questions: {
      deviceUsage: '',
      wearGlasses: '',
      regularCheck: '',
      lateNightUsage: ''
    }
  },
  
  formSubmit: function(e) {
    const formData = e.detail.value;
    const surveyData = {
      device_usage: formData.deviceUsage,
      wear_glasses: formData.wearGlasses,
      regular_check: formData.regularCheck,
      late_night_usage: formData.lateNightUsage
    };
    
    wx.request({
      url: 'http://localhost:8888/result/create',
      method: 'POST',
      header: {
        'Content-Type': 'application/x-www-form-urlencoded'
      },
      data: {
        appointmentId:1,
        examId:10,
        data: JSON.stringify(surveyData)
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