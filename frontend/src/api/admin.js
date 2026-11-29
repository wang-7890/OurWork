import request, { normalizePageResult } from './request'

// ==================== 争议仲裁工单 ====================
export function getDisputesApi(params) {
  return request.get('/admin/disputes', { params }).then((d) => normalizePageResult(d))
}
export function getDisputeDetailApi(id) {
  return request.get(`/admin/disputes/${id}`)
}
export function createDisputeApi(data) {
  return request.post('/admin/disputes', data)
}
export function handleDisputeApi(id, data) {
  return request.post(`/admin/disputes/${id}/handle`, data)
}
export function closeDisputeApi(id) {
  return request.post(`/admin/disputes/${id}/close`)
}

// ==================== 内容审核 ====================
export function getAuditCandidatesApi(params) {
  return request.get('/admin/contracts/audit-candidates', { params }).then((d) => normalizePageResult(d))
}
export function getAuditRecordsApi(params) {
  return request.get('/admin/contracts/audit-records', { params }).then((d) => normalizePageResult(d))
}
export function auditContractApi(contractId, data) {
  return request.post(`/admin/contracts/${contractId}/audit`, data)
}

// ==================== 虚假履约核查 ====================
export function getFakeProofCandidatesApi(params) {
  return request.get('/admin/contracts/fake-proof-candidates', { params }).then((d) => normalizePageResult(d))
}
export function getFakeProofRecordsApi(params) {
  return request.get('/admin/contracts/fake-proof-records', { params }).then((d) => normalizePageResult(d))
}
export function fakeProofAuditApi(contractId, data) {
  return request.post(`/admin/contracts/${contractId}/fake-proof-audit`, data)
}

// ==================== 用户/管理员账号管理 ====================
export function getAdminUsersApi(params) {
  return request.get('/admin/users', { params }).then((d) => normalizePageResult(d))
}
export function banUserApi(userId) {
  return request.post(`/admin/users/${userId}/ban`)
}
export function unbanUserApi(userId) {
  return request.post(`/admin/users/${userId}/unban`)
}
export function promoteUserApi(userId) {
  return request.post(`/admin/users/${userId}/promote`)
}
export function demoteUserApi(userId) {
  return request.post(`/admin/users/${userId}/demote`)
}

// ==================== 平台公告（管理端） ====================
export function getAdminAnnouncementsApi(params) {
  return request.get('/admin/announcements', { params }).then((d) => normalizePageResult(d))
}
export function createAnnouncementApi(data) {
  return request.post('/admin/announcements', data)
}
export function updateAnnouncementApi(id, data) {
  return request.put(`/admin/announcements/${id}`, data)
}
export function publishAnnouncementApi(id) {
  return request.post(`/admin/announcements/${id}/publish`)
}
export function offlineAnnouncementApi(id) {
  return request.post(`/admin/announcements/${id}/offline`)
}
export function deleteAnnouncementApi(id) {
  return request.delete(`/admin/announcements/${id}`)
}

// ==================== 平台公告（C 端公开读） ====================
export function getAnnouncementsApi(params) {
  return request.get('/announcements', { params }).then((d) => normalizePageResult(d))
}
export function getAnnouncementDetailApi(id) {
  return request.get(`/announcements/${id}`)
}
