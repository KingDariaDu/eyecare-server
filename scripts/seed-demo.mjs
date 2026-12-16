/**
 * 演示数据初始化脚本（幂等）
 * 用法：node scripts/seed-demo.mjs [baseUrl]
 * 作用：创建演示用户、预约、检测结果、问卷与留言，便于后台/小程序演示
 */
const BASE = (process.argv[2] || 'http://localhost:8888') + '/api/v1';

async function call(path, { method = 'GET', token, body } = {}) {
  const res = await fetch(BASE + path, {
    method,
    headers: {
      'Content-Type': 'application/json',
      ...(token ? { 'X-Token': token } : {})
    },
    body: body ? JSON.stringify(body) : undefined
  });
  const json = await res.json();
  if (json.code !== 0) {
    throw new Error(method + ' ' + path + ' 失败: ' + json.msg);
  }
  return json.data;
}

function dayOffset(n) {
  const d = new Date();
  d.setDate(d.getDate() + n);
  const p = (x) => String(x).padStart(2, '0');
  return d.getFullYear() + '-' + p(d.getMonth() + 1) + '-' + p(d.getDate());
}

async function main() {
  // 1. 管理员登录
  const admin = await call('/auth/login', { method: 'POST', body: { username: 'admin', password: '123456' } });
  const adminToken = admin.token;

  // 2. 演示用户（存在则直接登录）
  const username = 'student01';
  const password = '123456';
  let userToken;
  try {
    await call('/auth/register', {
      method: 'POST',
      body: { username, password, name: '王小明', gender: '男', age: 12, phone: '13800138001', email: 'student01@example.com' }
    });
    console.log('已创建演示用户', username);
  } catch (e) {
    console.log('演示用户已存在，跳过注册');
  }
  const login = await call('/auth/login', { method: 'POST', body: { username, password } });
  userToken = login.token;

  // 3. 预约：一条确认、一条待确认
  const exams = await call('/exams', { token: userToken });
  const examA = exams[0];
  const examB = exams[3] || exams[1];

  const created = [];
  for (const [exam, day, remark] of [[examB, 1, '希望上午到店'], [examA, 3, '']]) {
    try {
      const appointment = await call('/appointments', {
        method: 'POST',
        token: userToken,
        body: { examId: exam.id, appointmentTime: dayOffset(day), remark: remark || undefined }
      });
      created.push({ appointment, exam });
      console.log('已创建预约', appointment.id, exam.name, appointment.appointmentTime);
    } catch (e) {
      console.log('预约创建跳过：', e.message);
    }
  }

  // 4. 确认第一条预约并录入检测结果
  if (created.length > 0) {
    const first = created[0];
    await call('/appointments/' + first.appointment.id + '/confirm', { method: 'POST', token: adminToken });
    await call('/results', {
      method: 'POST',
      token: adminToken,
      body: {
        appointmentId: first.appointment.id,
        examId: first.exam.id,
        leftEye: 4.8,
        rightEye: 4.6,
        remark: '轻度近视，建议每 3 个月复查'
      }
    });
    console.log('已确认预约并录入检测结果：', first.appointment.id);

    // 再补一条历史结果（一个月前），便于展示趋势
    try {
      const history = await call('/appointments', {
        method: 'POST',
        token: userToken,
        body: { examId: examA.id, appointmentTime: dayOffset(1) }
      });
      await call('/appointments/' + history.id + '/confirm', { method: 'POST', token: adminToken });
      await call('/results', {
        method: 'POST',
        token: adminToken,
        body: { appointmentId: history.id, examId: examA.id, leftEye: 5.0, rightEye: 4.9, remark: '本次检查正常' }
      });
      console.log('已补充历史检测结果');
    } catch (e) {
      console.log('历史结果跳过：', e.message);
    }
  }

  // 5. 问卷与留言
  try {
    await call('/surveys', {
      method: 'POST',
      token: userToken,
      body: { deviceHours: 4.5, wearGlasses: 1, regularCheck: 0, lateNight: 1, remark: '每晚写作业到十点' }
    });
    console.log('已提交问卷');
  } catch (e) {
    console.log('问卷跳过：', e.message);
  }

  try {
    const message = await call('/messages', {
      method: 'POST',
      token: userToken,
      body: { content: '想咨询一下复查需要提前准备什么？' }
    });
    console.log('已提交留言', message.id);

    const pending = await call('/messages?pageNum=1&pageSize=1&status=0', { token: adminToken });
    if (pending.records.length > 0) {
      await call('/messages/' + pending.records[0].id + '/reply', {
        method: 'POST',
        token: adminToken,
        body: { reply: '带好既往检查报告即可，当天现场缴费。' }
      });
      console.log('管理员已回复留言');
    }
  } catch (e) {
    console.log('留言跳过：', e.message);
  }

  const overview = await call('/stats/overview', { token: adminToken });
  console.log('当前概览：', JSON.stringify(overview));
}

main().catch((e) => {
  console.error('演示数据初始化失败：', e.message);
  process.exit(1);
});
