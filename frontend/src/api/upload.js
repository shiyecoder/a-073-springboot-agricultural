import request from '@/utils/request'

/**
 * 文件上传接口
 */

/**
 * 上传文件
 * @param {File} file - 要上传的文件对象
 * @returns {Promise} 返回上传结果，包含文件访问路径
 */
export function uploadFile(file) {
  const formData = new FormData()
  formData.append('file', file)

  return request({
    url: '/upload/file',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}
