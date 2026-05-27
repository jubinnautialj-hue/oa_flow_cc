import request from '@/utils/request'

// User APIs
export function listUser(params) {
  return request({ url: '/system/user/list', method: 'get', params })
}
export function getUser(id) {
  return request({ url: `/system/user/${id}`, method: 'get' })
}
export function addUser(data) {
  return request({ url: '/system/user', method: 'post', data })
}
export function updateUser(data) {
  return request({ url: '/system/user', method: 'put', data })
}
export function deleteUser(ids) {
  return request({ url: `/system/user/${ids}`, method: 'delete' })
}
export function resetUserPwd(data) {
  return request({ url: '/system/user/resetPwd', method: 'put', data })
}
export function changeUserStatus(data) {
  return request({ url: '/system/user/changeStatus', method: 'put', data })
}

// Role APIs
export function listRole(params) {
  return request({ url: '/system/role/list', method: 'get', params })
}
export function allRoles() {
  return request({ url: '/system/role/all', method: 'get' })
}
export function getRole(id) {
  return request({ url: `/system/role/${id}`, method: 'get' })
}
export function addRole(data) {
  return request({ url: '/system/role', method: 'post', data })
}
export function updateRole(data) {
  return request({ url: '/system/role', method: 'put', data })
}
export function deleteRole(ids) {
  return request({ url: `/system/role/${ids}`, method: 'delete' })
}
export function getRoleMenuIds(roleId) {
  return request({ url: `/system/role/menuIds/${roleId}`, method: 'get' })
}

// Menu APIs
export function listMenu(params) {
  return request({ url: '/system/menu/list', method: 'get', params })
}
export function getMenuTree(params) {
  return request({ url: '/system/menu/tree', method: 'get', params })
}
export function getMenu(id) {
  return request({ url: `/system/menu/${id}`, method: 'get' })
}
export function addMenu(data) {
  return request({ url: '/system/menu', method: 'post', data })
}
export function updateMenu(data) {
  return request({ url: '/system/menu', method: 'put', data })
}
export function deleteMenu(id) {
  return request({ url: `/system/menu/${id}`, method: 'delete' })
}

// Dept APIs
export function getDeptTree(params) {
  return request({ url: '/system/dept/tree', method: 'get', params })
}
export function getDept(id) {
  return request({ url: `/system/dept/${id}`, method: 'get' })
}
export function addDept(data) {
  return request({ url: '/system/dept', method: 'post', data })
}
export function updateDept(data) {
  return request({ url: '/system/dept', method: 'put', data })
}
export function deleteDept(id) {
  return request({ url: `/system/dept/${id}`, method: 'delete' })
}

// Post APIs
export function listPost(params) {
  return request({ url: '/system/post/list', method: 'get', params })
}
export function allPosts() {
  return request({ url: '/system/post/all', method: 'get' })
}
export function getPost(id) {
  return request({ url: `/system/post/${id}`, method: 'get' })
}
export function addPost(data) {
  return request({ url: '/system/post', method: 'post', data })
}
export function updatePost(data) {
  return request({ url: '/system/post', method: 'put', data })
}
export function deletePost(ids) {
  return request({ url: `/system/post/${ids}`, method: 'delete' })
}
