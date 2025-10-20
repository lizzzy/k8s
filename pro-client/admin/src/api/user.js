import request from '../utils/request'

// 添加用户
export function addUser(data) {
  return request({
    url: '/addUser',
    method: 'post',
    params: data
  })
}

// 删除用户
export function deleteUser(uname) {
  return request({
    url: '/delUser',
    method: 'delete',
    params: { uname }
  })
}

// 更新用户
export function updateUser(data) {
  return request({
    url: '/updateUser',
    method: 'put',
    params: data  // 包含 uname 和 password
  })
}

// 查询用户
export function findUser(uname) {
  return request({
    url: `/findUser/${uname}`,
    method: 'get'
  })
}
