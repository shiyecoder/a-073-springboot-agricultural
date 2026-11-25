import request from '@/utils/request'

/**
 * 系统管理相关接口
 * 包含用户管理、角色管理、菜单管理
 */

// ==================== 用户管理 ====================

/** 获取用户列表（分页） */
export function getUserList(params) {
  return request({
    url: '/api/system/user/list',
    method: 'get',
    params
  })
}

/** 根据 ID 获取用户详情 */
export function getUserById(id) {
  return request({
    url: `/api/system/user/${id}`,
    method: 'get'
  })
}

/** 新增或编辑用户（根据是否有 id 判断） */
export function saveUser(data) {
  return request({
    url: '/api/system/user/save',
    method: 'post',
    data
  })
}

/** 删除用户 */
export function deleteUser(id) {
  return request({
    url: `/api/system/user/${id}`,
    method: 'delete'
  })
}

// ==================== 角色管理 ====================

/** 获取角色列表（分页） */
export function getRoleList(params) {
  return request({
    url: '/api/system/role/list',
    method: 'get',
    params
  })
}

/** 根据 ID 获取角色详情 */
export function getRoleById(id) {
  return request({
    url: `/api/system/role/${id}`,
    method: 'get'
  })
}

/** 获取所有角色（不分页，用于下拉选择） */
export function getAllRoles() {
  return request({
    url: '/api/system/role/all',
    method: 'get'
  })
}

/** 新增或编辑角色 */
export function saveRole(data) {
  return request({
    url: '/api/system/role/save',
    method: 'post',
    data
  })
}

/** 删除角色 */
export function deleteRole(id) {
  return request({
    url: `/api/system/role/${id}`,
    method: 'delete'
  })
}

/** 为角色分配菜单权限 */
export function assignMenus(data) {
  return request({
    url: '/api/system/role/assignMenus',
    method: 'post',
    data
  })
}

/** 获取角色已分配的菜单 ID 列表 */
export function getRoleMenuIds(roleId) {
  return request({
    url: `/api/system/role/menuIds/${roleId}`,
    method: 'get'
  })
}

// ==================== 菜单管理 ====================

/** 获取菜单树形列表 */
export function getMenuList() {
  return request({
    url: '/api/system/menu/list',
    method: 'get'
  })
}

/** 获取当前用户的菜单（用于动态路由） */
export function getUserMenus() {
  return request({
    url: '/api/system/menu/userMenus',
    method: 'get'
  })
}

/** 根据 ID 获取菜单详情 */
export function getMenuById(id) {
  return request({
    url: `/api/system/menu/${id}`,
    method: 'get'
  })
}

/** 新增或编辑菜单 */
export function saveMenu(data) {
  return request({
    url: '/api/system/menu/save',
    method: 'post',
    data
  })
}

/** 删除菜单 */
export function deleteMenu(id) {
  return request({
    url: `/api/system/menu/${id}`,
    method: 'delete'
  })
}
