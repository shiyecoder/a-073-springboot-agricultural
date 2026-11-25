/**
 * 时间格式化工具
 * 提供全局时间格式化函数，可作为 Vue 插件安装
 */

/**
 * 格式化时间
 * @param {Date|number|string} time - 时间值，支持 Date 对象、时间戳、字符串
 * @param {string} format - 格式模板，默认 'YYYY-MM-DD HH:mm:ss'
 * @returns {string} 格式化后的时间字符串
 */
export function formatTime(time, format = 'YYYY-MM-DD HH:mm:ss') {
  if (!time) return ''

  let date

  // 根据不同的输入类型创建 Date 对象
  if (time instanceof Date) {
    date = time
  } else if (typeof time === 'number') {
    date = new Date(time)
  } else if (typeof time === 'string') {
    // 兼容处理：将字符串中的 '-' 替换为 '/'，解决 Safari 兼容性问题
    date = new Date(time.replace(/-/g, '/'))
  } else {
    return ''
  }

  // 如果日期无效，返回空字符串
  if (isNaN(date.getTime())) return ''

  // 补零函数
  const pad = (num) => String(num).padStart(2, '0')

  const year = date.getFullYear()
  const month = pad(date.getMonth() + 1)
  const day = pad(date.getDate())
  const hours = pad(date.getHours())
  const minutes = pad(date.getMinutes())
  const seconds = pad(date.getSeconds())

  // 替换格式模板中的占位符
  return format
    .replace('YYYY', year)
    .replace('MM', month)
    .replace('DD', day)
    .replace('HH', hours)
    .replace('mm', minutes)
    .replace('ss', seconds)
}

/**
 * Vue 插件：将 formatTime 注册为全局属性 $formatTime
 * 在模板中可直接通过 $formatTime(time) 使用
 */
export const timePlugin = {
  install(app) {
    app.config.globalProperties.$formatTime = formatTime
  }
}
