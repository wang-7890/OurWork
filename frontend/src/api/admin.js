import request, { normalizePageResult } from './request'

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
