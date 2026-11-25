import request from '@/utils/request'

/**
 * 个人中心相关接口
 */

/** 获取当前用户的个人信息 */
export function getProfileInfo() {
  return request({
    url: '/api/profile/info',
    method: 'get'
  })
}

/** 更新个人信息 */
export function updateProfile(data) {
  return request({
    url: '/api/profile/update',
    method: 'post',
    data
  })
}

/** 修改密码 */
export function updatePassword(data) {
  return request({
    url: '/api/profile/updatePassword',
    method: 'post',
    data
  })
}

/** 更新头像 */
export function updateAvatar(data) {
  return request({
    url: '/api/profile/updateAvatar',
    method: 'post',
    data
  })
}
