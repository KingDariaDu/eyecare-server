/**
 * utils/validate.js - 表单校验
 */
const USERNAME_RE = /^[A-Za-z0-9_]{3,20}$/;
const PHONE_RE = /^1[3-9]\d{9}$/;

function checkUsername(v) {
  if (!v) return '请输入用户名';
  if (!USERNAME_RE.test(v)) return '用户名需 3~20 位字母、数字或下划线';
  return '';
}

function checkPassword(v) {
  if (!v) return '请输入密码';
  if (v.length < 6 || v.length > 32) return '密码长度需 6~32 位';
  return '';
}

function checkPhone(v) {
  if (!v) return '请输入手机号';
  if (!PHONE_RE.test(v)) return '手机号格式不正确';
  return '';
}

function checkVision(v) {
  if (v === '' || v === null || v === undefined) return '请填写视力';
  const n = Number(v);
  if (isNaN(n) || n < 3 || n > 5.3) return '视力应在 3.0~5.3 之间';
  return '';
}

module.exports = { checkUsername, checkPassword, checkPhone, checkVision };
