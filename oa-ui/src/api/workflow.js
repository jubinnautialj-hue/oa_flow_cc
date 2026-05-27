import request from '@/utils/request'

// Design APIs
export function listDesign(params) {
  return request({ url: '/workflow/design/list', method: 'get', params })
}
export function getDesign(id) {
  return request({ url: `/workflow/design/${id}`, method: 'get' })
}
export function saveDesign(data) {
  return request({ url: '/workflow/design/save', method: 'post', data })
}
export function deployDesign(id) {
  return request({ url: `/workflow/design/deploy/${id}`, method: 'post' })
}
export function simulateDesign(id) {
  return request({ url: `/workflow/design/simulate/${id}`, method: 'get' })
}
export function getDesignXml(id) {
  return request({ url: `/workflow/design/xml/${id}`, method: 'get' })
}
export function importXml(data) {
  return request({ url: '/workflow/design/importXml', method: 'post', data })
}
export function deleteDesign(ids) {
  return request({ url: `/workflow/design/${ids}`, method: 'delete' })
}
export function savePermission(data) {
  return request({ url: '/workflow/design/permission', method: 'post', data })
}
export function getPermission(designId) {
  return request({ url: `/workflow/design/permission/${designId}`, method: 'get' })
}

// Category APIs
export function listCategory() {
  return request({ url: '/workflow/category/list', method: 'get' })
}
export function addCategory(data) {
  return request({ url: '/workflow/category', method: 'post', data })
}
export function updateCategory(data) {
  return request({ url: '/workflow/category', method: 'put', data })
}
export function deleteCategory(id) {
  return request({ url: `/workflow/category/${id}`, method: 'delete' })
}

// Process APIs
export function startProcess(data) {
  return request({ url: '/workflow/process/start', method: 'post', data })
}
export function getMyTasks(params) {
  return request({ url: '/workflow/process/tasks', method: 'get', params })
}
export function completeTask(data) {
  return request({ url: '/workflow/process/complete', method: 'post', data })
}
export function getProcessHistory(processInstanceId) {
  return request({ url: `/workflow/process/history/${processInstanceId}`, method: 'get' })
}
