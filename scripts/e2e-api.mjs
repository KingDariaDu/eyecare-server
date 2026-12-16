#!/usr/bin/env node
/**
 * eyecare-server V2 接口端到端测试脚本
 * 用法: node scripts/e2e-api.mjs [baseUrl]
 * 覆盖: 认证/鉴权/越权/预约状态机/结果录入/问卷/留言/统计/分页/校验
 */
const BASE = process.argv[2] || 'http://localhost:8888';

let pass = 0;
let fail = 0;
const failures = [];

function check(name, cond, extra) {
  if (cond) {
    pass++;
    console.log('  PASS ' + name);
  } else {
    fail++;
    failures.push(name + (extra ? ' -> ' + JSON.stringify(extra) : ''));
    console.log('  FAIL ' + name + (extra ? ' -> ' + JSON.stringify(extra) : ''));
  }
}

async function call(method, path, { token, body } = {}) {
  const headers = { 'Content-Type': 'application/json' };
  if (token) headers['X-Token'] = token;
  const res = await fetch(BASE + path, {
    method,
    headers,
    body: body === undefined ? undefined : JSON.stringify(body)
  });
  const text = await res.text();
  let json = null;
  try { json = JSON.parse(text); } catch (e) { json = { raw: text }; }
  return { status: res.status, ...json };
}

function tomorrow() {
  const d = new Date(Date.now() + 24 * 3600 * 1000);
  const p = (n) => String(n).padStart(2, '0');
  return d.getFullYear() + '-' + p(d.getMonth() + 1) + '-' + p(d.getDate());
}
function yesterday() {
  const d = new Date(Date.now() - 24 * 3600 * 1000);
  const p = (n) => String(n).padStart(2, '0');
  return d.getFullYear() + '-' + p(d.getMonth() + 1) + '-' + p(d.getDate());
}

const section = (t) => console.log('\n== ' + t + ' ==');

const stamp = Date.now().toString().slice(-6);
const userA = { username: 'e2e_a' + stamp, password: 'abc123456', phone: '1380000' + stamp.slice(-4) };
const userB = { username: 'e2e_b' + stamp, password: 'abc123456', phone: '1390000' + stamp.slice(-4) };

let adminToken = '';
let tokenA = '';
let tokenB = '';
let apptId = 0;

section('1. 登录与鉴权');
{
  const r = await call('POST', '/api/v1/auth/login', { body: { username: 'admin', password: '123456' } });
  check('管理员登录成功(code=0)', r.code === 0, r);
  check('返回 token', typeof r.data?.token === 'string' && r.data.token.length > 20, r.data);
  check('返回角色 ADMIN', r.data?.user?.role === 'ADMIN', r.data?.user);
  check('返回有效期(秒)', r.data?.expiresIn > 0, r.data?.expiresIn);
  adminToken = r.data?.token;

  const me = await call('GET', '/api/v1/auth/me', { token: adminToken });
  check('GET /auth/me 返回当前用户', me.code === 0 && me.data?.username === 'admin', me);
  check('不暴露 password 字段', me.data && me.data.password === undefined, me.data);

  const noToken = await call('GET', '/api/v1/auth/me');
  check('未登录访问 -> code 401', noToken.code === 401, noToken);

  const badToken = await call('GET', '/api/v1/auth/me', { token: 'invalid.token.value' });
  check('伪造 token -> code 401', badToken.code === 401, badToken);
}

section('2. 注册与校验');
{
  const r = await call('POST', '/api/v1/auth/register', { body: userA });
  check('注册用户A成功', r.code === 0, r);
  const dup = await call('POST', '/api/v1/auth/register', { body: userA });
  check('重复用户名 -> code 409', dup.code === 409, dup);
  const badPwd = await call('POST', '/api/v1/auth/register', { body: { username: 'e2e_short' + stamp, password: '123', phone: '13800001234' } });
  check('密码过短 -> code 400', badPwd.code === 400, badPwd);
  const badPhone = await call('POST', '/api/v1/auth/register', { body: { username: 'e2e_phone' + stamp, password: 'abc123456', phone: '12345' } });
  check('手机号非法 -> code 400', badPhone.code === 400, badPhone);
  const r2 = await call('POST', '/api/v1/auth/register', { body: userB });
  check('注册用户B成功', r2.code === 0, r2);
}

section('3. 登录普通用户与角色隔离');
{
  const r = await call('POST', '/api/v1/auth/login', { body: { username: userA.username, password: userA.password } });
  check('用户A登录成功', r.code === 0 && r.data?.user?.role === 'USER', r);
  tokenA = r.data?.token;
  const r2 = await call('POST', '/api/v1/auth/login', { body: { username: userB.username, password: userB.password } });
  tokenB = r2.data?.token;
  check('用户B登录成功', r2.code === 0, r2);

  const forbidden = await call('GET', '/api/v1/users', { token: tokenA });
  check('普通用户访问用户管理 -> code 403', forbidden.code === 403, forbidden);

  const ok = await call('GET', '/api/v1/users?pageNum=1&pageSize=2', { token: adminToken });
  check('管理员分页查询用户', ok.code === 0 && Array.isArray(ok.data?.records), ok);
  check('分页返回 total/pages', ok.data?.total >= 3 && ok.data?.pages >= 1, ok.data);
  check('分页 pageSize 生效(<=2条)', ok.data?.records.length <= 2, ok.data?.records?.length);

  const forbiddenExam = await call('POST', '/api/v1/exams', { token: tokenA, body: { name: '越权项目' } });
  check('普通用户新增项目 -> code 403', forbiddenExam.code === 403, forbiddenExam);
}

section('4. 预约状态机');
{
  const exams = await call('GET', '/api/v1/exams', { token: tokenA });
  check('检查项目列表 10 项', exams.code === 0 && exams.data?.length === 10, exams.data?.length);

  const past = await call('POST', '/api/v1/appointments', { token: tokenA, body: { examId: 1, appointmentTime: yesterday() } });
  check('预约过去日期 -> code 400', past.code === 400, past);

  const created = await call('POST', '/api/v1/appointments', { token: tokenA, body: { examId: 1, appointmentTime: tomorrow(), remark: '端到端测试' } });
  check('创建预约成功', created.code === 0, created);
  check('初始状态为待确认(0)', created.data?.status === 0, created.data);
  apptId = created.data?.id;

  const dup = await call('POST', '/api/v1/appointments', { token: tokenA, body: { examId: 1, appointmentTime: tomorrow() } });
  check('同日同项目重复预约 -> code 409', dup.code === 409, dup);

  const early = await call('POST', '/api/v1/results', { token: tokenA, body: { appointmentId: apptId, examId: 1, leftEye: 5.0, rightEye: 4.8 } });
  check('待确认状态录入结果 -> code 400', early.code === 400, early);

  const my = await call('GET', '/api/v1/appointments/my', { token: tokenA });
  check('我的预约列表包含该预约', my.code === 0 && my.data?.records?.some(a => a.id === apptId), my.data);

  const bCancel = await call('POST', '/api/v1/appointments/' + apptId + '/cancel', { token: tokenB });
  check('B 取消 A 的预约 -> code 403', bCancel.code === 403, bCancel);

  const confirm = await call('POST', '/api/v1/appointments/' + apptId + '/confirm', { token: adminToken });
  check('管理员确认预约', confirm.code === 0, confirm);

  const confirmAgain = await call('POST', '/api/v1/appointments/' + apptId + '/confirm', { token: adminToken });
  check('重复确认 -> code 400', confirmAgain.code === 400, confirmAgain);
}

section('5. 检测结果录入');
{
  const badRange = await call('POST', '/api/v1/results', { token: tokenA, body: { appointmentId: apptId, examId: 1, leftEye: 6.0, rightEye: 4.8 } });
  check('视力超出范围 -> code 400', badRange.code === 400, badRange);

  const wrongExam = await call('POST', '/api/v1/results', { token: tokenA, body: { appointmentId: apptId, examId: 2, leftEye: 5.0, rightEye: 4.8 } });
  check('项目与预约不一致 -> code 400', wrongExam.code === 400, wrongExam);

  const bRecord = await call('POST', '/api/v1/results', { token: tokenB, body: { appointmentId: apptId, examId: 1, leftEye: 5.0, rightEye: 4.8 } });
  check('B 为 A 的预约录入 -> code 403', bRecord.code === 403, bRecord);

  const ok = await call('POST', '/api/v1/results', { token: tokenA, body: { appointmentId: apptId, examId: 1, leftEye: 5.0, rightEye: 4.8, remark: '首检' } });
  check('本人录入结果成功', ok.code === 0 && ok.data?.leftEye !== undefined, ok);
  check('结果带项目名称', ok.data?.examName === '裸眼视力检查', ok.data);

  const overwrite = await call('POST', '/api/v1/results', { token: tokenA, body: { appointmentId: apptId, examId: 1, leftEye: 4.9, rightEye: 4.7 } });
  check('同一预约重复录入 -> 覆盖而非新增', overwrite.code === 0 && overwrite.data?.leftEye == 4.9, overwrite.data);

  const appts = await call('GET', '/api/v1/appointments/my', { token: tokenA });
  const target = appts.data?.records?.find(a => a.id === apptId);
  check('录入后预约自动置为已完成(2)', target?.status === 2, target);

  const myResults = await call('GET', '/api/v1/results/my', { token: tokenA });
  check('我的结果列表 1 条', myResults.code === 0 && myResults.data?.total === 1, myResults.data);
  check('结果不含他人数据', myResults.data?.records?.every(r => r.appointmentId === apptId), myResults.data?.records);

  const trend = await call('GET', '/api/v1/results/trend?examId=1', { token: tokenA });
  check('视力趋势返回 1 条', trend.code === 0 && trend.data?.length === 1, trend.data);

  const adminAll = await call('GET', '/api/v1/results?pageNum=1&pageSize=10', { token: adminToken });
  check('管理员查看全部结果', adminAll.code === 0 && adminAll.data?.total >= 1, adminAll.data);
  const userAll = await call('GET', '/api/v1/results', { token: tokenA });
  check('普通用户访问全部结果 -> code 403', userAll.code === 403, userAll);
}

section('6. 问卷');
{
  const bad = await call('POST', '/api/v1/surveys', { token: tokenA, body: { deviceHours: 30, wearGlasses: 1, regularCheck: 0, lateNight: 1 } });
  check('设备时长 >24 -> code 400', bad.code === 400, bad);
  const ok = await call('POST', '/api/v1/surveys', { token: tokenA, body: { deviceHours: 5.5, wearGlasses: 1, regularCheck: 0, lateNight: 1, remark: '端到端' } });
  check('提交问卷成功', ok.code === 0 && ok.data?.id > 0, ok);
  const my = await call('GET', '/api/v1/surveys/my', { token: tokenA });
  check('我的问卷 1 条', my.code === 0 && my.data?.length === 1, my.data);
  const admin = await call('GET', '/api/v1/surveys?pageNum=1&pageSize=10', { token: adminToken });
  check('管理员查看问卷', admin.code === 0 && admin.data?.total >= 1, admin.data);
}

section('7. 留言与回复');
{
  const created = await call('POST', '/api/v1/messages', { token: tokenA, body: { content: '这是一条端到端测试留言' } });
  check('提交留言成功', created.code === 0 && created.data?.status === 0, created);
  const msgId = created.data?.id;

  const myMsg = await call('GET', '/api/v1/messages/my', { token: tokenA });
  check('我的留言 1 条', myMsg.code === 0 && myMsg.data?.total === 1, myMsg.data);

  const adminList = await call('GET', '/api/v1/messages?status=0', { token: adminToken });
  check('管理员查看待回复留言', adminList.code === 0 && adminList.data?.total >= 1, adminList.data);

  const reply = await call('POST', '/api/v1/messages/' + msgId + '/reply', { token: adminToken, body: { reply: '已收到，我们会尽快处理' } });
  check('管理员回复成功', reply.code === 0 && reply.data?.status === 1, reply);

  const after = await call('GET', '/api/v1/messages/my', { token: tokenA });
  check('用户看到回复内容', after.data?.records?.[0]?.reply === '已收到，我们会尽快处理', after.data?.records?.[0]);
}

section('8. 统计');
{
  const overview = await call('GET', '/api/v1/stats/overview', { token: adminToken });
  check('管理员统计总览', overview.code === 0 && overview.data?.userCount >= 3, overview.data);
  check('统计含已完成预约数', overview.data?.completedCount >= 1, overview.data);
  const mine = await call('GET', '/api/v1/stats/mine', { token: tokenA });
  check('我的统计', mine.code === 0 && mine.data?.appointmentCount >= 1, mine.data);
  const forbidden = await call('GET', '/api/v1/stats/overview', { token: tokenA });
  check('普通用户访问总览 -> code 403', forbidden.code === 403, forbidden);
}

section('9. 登出与令牌吊销');
{
  const r = await call('POST', '/api/v1/auth/logout', { token: tokenB });
  check('登出成功', r.code === 0, r);
  const after = await call('GET', '/api/v1/auth/me', { token: tokenB });
  check('登出后令牌失效 -> code 401', after.code === 401, after);
}

section('10. 级联删除');
{
  const users = await call('GET', '/api/v1/users?keyword=' + userA.username, { token: adminToken });
  const target = users.data?.records?.[0];
  check('关键字分页查询到用户A', !!target, users.data);

  const selfDel = await call('DELETE', '/api/v1/users/5', { token: adminToken });
  check('管理员删除自己 -> code 400', selfDel.code === 400, selfDel);

  const del = await call('DELETE', '/api/v1/users/' + target.id, { token: adminToken });
  check('删除用户A成功', del.code === 0, del);

  const check1 = await call('GET', '/api/v1/auth/login', { token: '' });
  const login = await call('POST', '/api/v1/auth/login', { body: { username: userA.username, password: userA.password } });
  check('被删除用户无法登录', login.code !== 0, login);

  const adminRes = await call('GET', '/api/v1/results?pageNum=1&pageSize=10', { token: adminToken });
  check('级联删除其检测结果', adminRes.data?.records?.every(r => r.appointmentId !== apptId), adminRes.data?.records);

  const cleanB = await call('GET', '/api/v1/users?keyword=' + userB.username, { token: adminToken });
  const bId = cleanB.data?.records?.[0]?.id;
  if (bId) await call('DELETE', '/api/v1/users/' + bId, { token: adminToken });
}

section('11. 接口文档与异常');
{
  const docs = await fetch(BASE + '/v3/api-docs');
  const text = await docs.text();
  check('OpenAPI 文档可访问(200)', docs.status === 200, docs.status);
  check('文档包含 v1 接口', text.includes('/api/v1/appointments'), text.length);

  const notFound = await call('GET', '/api/v1/not-exist', { token: adminToken });
  check('不存在的接口 -> code 404', notFound.code === 404, notFound);
}

console.log('\n===================================');
console.log('通过 ' + pass + ' 项，失败 ' + fail + ' 项');
if (fail > 0) {
  console.log('失败项:');
  failures.forEach(f => console.log(' - ' + f));
  process.exit(1);
}
