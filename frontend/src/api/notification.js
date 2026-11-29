import request, { normalizePageResult } from './request'

// 8.1 通知列表（分页结构统一归一化）
export function getNotificationsApi(params) {
  return request
    .get('/notifications', { params })
    .then((data) => normalizePageResult(data))
}

// 8.1 未读数（铃铛红点数据源；profile 接口不返回未读数，必须单独拉）
export function getUnreadCountApi() {
  return request.get('/notifications/unread-count')
}

// 8.3 标记已读：后端统一入口 POST /notifications/read（文档 8.3），
// 单条已读传 ids 数组，全部已读传 all=true
export function markNotificationReadApi(notificationId) {
  return request.post('/notifications/read', { ids: [notificationId] })
}

export function markAllNotificationsReadApi() {
  return request.post('/notifications/read', { all: true })
}
