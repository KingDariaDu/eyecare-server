/**
 * utils/auth.js - 登录态工具
 */
const TOKEN_KEY = 'token';
const USER_KEY = 'userInfo';

function getToken() {
  return wx.getStorageSync(TOKEN_KEY) || '';
}

function getUser() {
  return wx.getStorageSync(USER_KEY) || null;
}

function isLogin() {
  return !!getToken();
}

function setLogin(token, user) {
  wx.setStorageSync(TOKEN_KEY, token);
  wx.setStorageSync(USER_KEY, user);
  const app = getApp();
  if (app) app.globalData.userInfo = user;
}

function updateUser(user) {
  wx.setStorageSync(USER_KEY, user);
  const app = getApp();
  if (app) app.globalData.userInfo = user;
}

function clearLogin() {
  wx.removeStorageSync(TOKEN_KEY);
  wx.removeStorageSync(USER_KEY);
  const app = getApp();
  if (app) app.globalData.userInfo = null;
}

/** 未登录则跳登录页并返回 false */
function requireLogin() {
  if (isLogin()) return true;
  wx.navigateTo({ url: '/pages/login/login' });
  return false;
}

module.exports = { getToken, getUser, isLogin, setLogin, updateUser, clearLogin, requireLogin };
