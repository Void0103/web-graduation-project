import request from '@/utils/request'

// 获取用户列表（分页）
export function getUsers(page = 0, size = 10) {
  return request({
    url: '/admin/user',
    method: 'get',
    params: { page, size }
  })
}

// 获取所有用户列表
export function getAllUsers() {
  return request({
    url: '/admin/user/list',
    method: 'get'
  })
}

// 获取用户详情
export function getUserById(id) {
  return request({
    url: `/admin/user/${id}`,
    method: 'get'
  })
}

// 创建用户
export function createUser(data) {
  return request({
    url: '/admin/user',
    method: 'post',
    data
  })
}

// 更新用户
export function updateUser(id, data) {
  return request({
    url: `/admin/user/${id}`,
    method: 'put',
    data
  })
}

// 删除用户
export function deleteUser(id) {
  return request({
    url: `/admin/user/${id}`,
    method: 'delete'
  })
}

// 获取用户考试记录
export function getUserRecords(userId) {
  return request({
    url: `/admin/user/${userId}/records`,
    method: 'get'
  })
}

