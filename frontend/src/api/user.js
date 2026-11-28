import request, { normalizePageResult } from './request'

// 诚信统计（后端已有 /api/profile/credit）
export function getMyStatsApi() {
  return request.get('/profile/credit')
}

// 修改个人资料（昵称）—— 后端 PUT /api/auth/profile
export function updateProfileApi(data) {
  return request.put('/auth/profile', data)
}

// 我的资金流水（分页结构统一归一化）
export function getTransactionsApi(params) {
  return request
    .get('/account/transactions', { params })
    .then((data) => normalizePageResult(data))
}
