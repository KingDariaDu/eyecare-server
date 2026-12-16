/**
 * utils/format.js - 展示格式化工具
 */
const STATUS_TEXT = { 0: '待确认', 1: '已确认', 2: '已完成', 3: '已取消' };
const STATUS_CLASS = { 0: 'tag-pending', 1: 'tag-confirmed', 2: 'tag-completed', 3: 'tag-cancelled' };

function statusText(status) {
  return STATUS_TEXT[status] || '未知';
}

function statusClass(status) {
  return STATUS_CLASS[status] || 'tag-cancelled';
}

/** 视力对比描述：返回 {diff, text, trend} */
function visionDiff(current, previous) {
  if (current === null || current === undefined || previous === null || previous === undefined) {
    return { text: '首次记录', trend: 'flat' };
  }
  const diff = (Number(current) - Number(previous)).toFixed(1);
  if (diff > 0) return { text: '较上次 +' + diff, trend: 'up' };
  if (diff < 0) return { text: '较上次 ' + diff, trend: 'down' };
  return { text: '与上次持平', trend: 'flat' };
}

/** 0/1 转 是/否 */
function yesNo(v) {
  return v === 1 ? '是' : '否';
}

module.exports = { statusText, statusClass, visionDiff, yesNo };
