import request, { normalizePageResult } from './request'

// 3.3 合约详情（含见证人、凭证、计票等完整信息）
export function getContractDetailApi(contractId) {
  return request.get(`/contracts/${contractId}`)
}

// 3.1 创建对赌
export function createContractApi(data) {
  return request.post('/contracts', data)
}

// 3.2 我的合约（分页结构统一归一化）
export function getMyContractsApi(params) {
  return request
    .get('/contracts/my', { params })
    .then((data) => normalizePageResult(data))
}

// 3.4 生成邀请链接 —— 后端实际路径 /api/contracts/{id}/witness-invite
export function createInviteApi(contractId) {
  return request.post(`/contracts/${contractId}/witness-invite`)
}

// 3.5 按邀请码查看合约摘要 —— 后端 GET /api/witness-invites/{code}
export function getInviteInfoApi(inviteCode) {
  return request.get(`/witness-invites/${inviteCode}`)
}

// 3.5 接受邀请成为见证人 —— 后端实际路径 /api/witness-invites/{code}/accept
export function acceptInviteApi(inviteCode) {
  return request.post(`/witness-invites/${inviteCode}/accept`)
}

// 4.1 我的待裁决列表
export function getPendingVotesApi() {
  return request.get('/verdicts/pending')
}

// 4.1+ 我的裁决记录（问题2：仅自己提交过裁决的合约）
export function getMyVerdictsApi(params) {
  return request
    .get('/verdicts/my', { params })
    .then((data) => normalizePageResult(data))
}

// 4.2 提交投票（verdict 为 SUCCESS / FAIL）
export function submitVoteApi(contractId, data) {
  return request.post(`/contracts/${contractId}/vote`, data)
}

// 问题1：管理员兜底裁决 - 无见证人的待裁决合约列表
export function getAdminPendingVerdictsApi(params) {
  return request
    .get('/admin/verdicts/pending', { params })
    .then((data) => normalizePageResult(data))
}

// 问题1：管理员兜底裁决 - 对无见证人合约直接裁决并结算
export function adminVerdictApi(contractId, data) {
  return request.post(`/admin/contracts/${contractId}/verdict`, data)
}

// 3.6 提交凭证
export function submitProofApi(contractId, data) {
  return request.post(`/contracts/${contractId}/proof`, data)
}
