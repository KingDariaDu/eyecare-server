// 留言反馈页：提交留言 + 我的留言（含管理员回复）
const api = require('../../utils/api');
const auth = require('../../utils/auth');

Page({
  data: {
    content: '',
    list: [],
    total: 0,
    pageNum: 1,
    pageSize: 10,
    hasMore: true,
    submitting: false
  },

  onLoad() {
    if (!auth.isLogin()) {
      wx.navigateTo({ url: '/pages/login/login' });
      return;
    }
    this.loadList(true);
  },

  async loadList(reset) {
    const pageNum = reset ? 1 : this.data.pageNum;
    if (!reset && !this.data.hasMore) return;
    try {
      const page = await api.myMessages(pageNum, this.data.pageSize);
      const records = page.records || [];
      const list = reset ? records : this.data.list.concat(records);
      this.setData({
        list,
        total: page.total,
        pageNum: pageNum + 1,
        hasMore: list.length < page.total
      });
    } catch (e) {
      // 静默
    }
  },

  onContentInput(e) {
    this.setData({ content: e.detail.value });
  },

  async submit() {
    if (this.data.submitting) return;
    const content = (this.data.content || '').trim();
    if (content.length < 2) {
      wx.showToast({ title: '请至少输入 2 个字', icon: 'none' });
      return;
    }
    this.setData({ submitting: true });
    try {
      await api.createMessage(content);
      wx.showToast({ title: '留言成功', icon: 'success' });
      this.setData({ content: '' });
      this.loadList(true);
    } catch (e) {
      // 统一提示
    } finally {
      this.setData({ submitting: false });
    }
  },

  loadMore() {
    this.loadList(false);
  }
});
