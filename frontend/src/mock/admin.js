import { demoUsers, findUserByToken } from './db.js'
import { contracts } from './contract.js'

function success(data) {
  return { code: 0, message: 'success', data }
}

function fail(code, message) {
  return { code, message, data: null }
}

function formatTime(date) {
  const pad = (num) => String(num).padStart(2, '0')
  return (
    `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())} ` +
    `${pad(date.getHours())}:${pad(date.getMinutes())}:${pad(date.getSeconds())}`
  )
}

function requireAdmin(headers) {
  const viewer = findUserByToken(headers)
  if (!viewer) {
    return { error: fail(401, '未登录或登录已过期') }
  }
  if (viewer.role !== 'ADMIN') {
    return { error: fail(403, '无操作权限') }
  }
  return { viewer }
}

function paginate(list, query) {
  const page = Math.max(1, Number(query.page) || 1)
  const size = Math.min(50, Math.max(1, Number(query.size) || 10))
  const start = (page - 1) * size
  return { total: list.length, page, size, records: list.slice(start, start + size) }
}

// ---------------- 运行期存储 ----------------
const announcementStore = []
let nextAnnouncementId = 50001
const disputeStore = []
let nextDisputeId = 51001
const auditStore = []
let nextAuditId = 52001

function contractTitle(contractId) {
  const c = contracts.find((item) => item.contractId === contractId)
  return c ? c.title : null
}

function nickname(userId) {
  const u = demoUsers.find((item) => item.userId === userId)
  return u ? u.nickname : null
}

export default [
  // ==================== 争议仲裁工单 ====================
  {
    url: '/api/admin/disputes',
    method: 'get',
    response: ({ query, headers }) => {
      const auth = requireAdmin(headers)
      if (auth.error) return auth.error
      let list = [...disputeStore].sort((a, b) => b.id - a.id)
      if (query.status) list = list.filter((i) => i.status === query.status)
      if (query.contractId) list = list.filter((i) => i.contractId === Number(query.contractId))
      return success(paginate(list, query))
    }
  },
  {
    url: /^\/api\/admin\/disputes\/\d+$/,
    method: 'get',
    response: ({ url, headers }) => {
      const auth = requireAdmin(headers)
      if (auth.error) return auth.error
      const id = Number(url.split('/').pop())
      const t = disputeStore.find((i) => i.id === id)
      if (!t) return fail(404, '工单不存在')
      return success(t)
    }
  },
  {
    url: '/api/admin/disputes',
    method: 'post',
    response: ({ body, headers }) => {
      const auth = requireAdmin(headers)
      if (auth.error) return auth.error
      const c = contracts.find((item) => item.contractId === Number(body?.contractId))
      if (!c) return fail(404, '合约不存在')
      const t = {
        id: nextDisputeId++,
        contractId: c.contractId,
        contractTitle: c.title,
        applicantId: auth.viewer.userId,
        applicantNickname: auth.viewer.nickname,
        title: body?.title,
        description: body?.description || null,
        status: 'OPEN',
        result: null,
        resultNote: null,
        handledBy: null,
        handlerNickname: null,
        handledAt: null,
        createdAt: formatTime(new Date())
      }
      disputeStore.push(t)
      return success(t)
    }
  },
  {
    url: /^\/api\/admin\/disputes\/\d+\/handle$/,
    method: 'post',
    response: ({ url, body, headers }) => {
      const auth = requireAdmin(headers)
      if (auth.error) return auth.error
      const id = Number(url.split('/').slice(-2, -1)[0])
      const t = disputeStore.find((i) => i.id === id)
      if (!t) return fail(404, '工单不存在')
      t.result = body?.result ?? null
      t.resultNote = body?.resultNote || null
      t.handledBy = auth.viewer.userId
      t.handlerNickname = auth.viewer.nickname
      t.handledAt = formatTime(new Date())
      t.status = 'RESOLVED'
      // 同步合约状态
      if (t.result) {
        const c = contracts.find((item) => item.contractId === t.contractId)
        if (c && c.status === 'VOTING') {
          c.status = t.result === 'SUCCESS' ? 'SUCCESS' : 'FAILED'
          c.settleResult = c.status
        }
      }
      return success(t)
    }
  },
  {
    url: /^\/api\/admin\/disputes\/\d+\/close$/,
    method: 'post',
    response: ({ url, headers }) => {
      const auth = requireAdmin(headers)
      if (auth.error) return auth.error
      const id = Number(url.split('/').slice(-2, -1)[0])
      const t = disputeStore.find((i) => i.id === id)
      if (!t) return fail(404, '工单不存在')
      t.status = 'CLOSED'
      t.handledBy = auth.viewer.userId
      t.handlerNickname = auth.viewer.nickname
      t.handledAt = formatTime(new Date())
      return success(null)
    }
  },

  // ==================== 内容审核 ====================
  {
    url: '/api/admin/contracts/audit-candidates',
    method: 'get',
    response: ({ query, headers }) => {
      const auth = requireAdmin(headers)
      if (auth.error) return auth.error
      let list = contracts.map((c) => ({
        contractId: c.contractId,
        title: c.title,
        description: c.acceptCriteria,
        category: c.category,
        status: c.status,
        deposit: c.deposit,
        deadline: c.deadline,
        userId: c.ownerUserId,
        nickname: c.ownerNickname,
        auditStatus: c.auditStatus || 'NORMAL',
        auditReason: c.auditReason || null,
        proofSubmitted: c.proofSubmitted || false,
        proofSubmittedAt: null,
        createdAt: c.createdAt
      }))
      if (query.auditStatus) list = list.filter((i) => i.auditStatus === query.auditStatus)
      if (query.status) list = list.filter((i) => i.status === query.status)
      if (query.keyword) list = list.filter((i) => i.title.includes(query.keyword))
      return success(paginate(list, query))
    }
  },
  {
    url: '/api/admin/contracts/audit-records',
    method: 'get',
    response: ({ query, headers }) => {
      const auth = requireAdmin(headers)
      if (auth.error) return auth.error
      let list = auditStore.filter((a) => a.auditType === 'CONTENT')
      if (query.contractId) list = list.filter((a) => a.contractId === Number(query.contractId))
      return success(paginate(list, query))
    }
  },
  {
    url: /^\/api\/admin\/contracts\/\d+\/audit$/,
    method: 'post',
    response: ({ url, body, headers }) => {
      const auth = requireAdmin(headers)
      if (auth.error) return auth.error
      const contractId = Number(url.split('/').slice(-2, -1)[0])
      const c = contracts.find((item) => item.contractId === contractId)
      if (!c) return fail(404, '合约不存在')
      const record = {
        id: nextAuditId++,
        contractId,
        contractTitle: c.title,
        auditType: 'CONTENT',
        violationType: body?.action === 'PASS' ? null : body?.violationType,
        reason: body?.reason || null,
        action: body?.action,
        auditorId: auth.viewer.userId,
        auditorNickname: auth.viewer.nickname,
        auditedAt: formatTime(new Date())
      }
      auditStore.unshift(record)
      if (body?.action === 'TAKEDOWN') {
        c.auditStatus = 'TAKEN_DOWN'
        c.auditReason = body?.reason || null
      }
      return success(null)
    }
  },

  // ==================== 虚假履约核查 ====================
  {
    url: '/api/admin/contracts/fake-proof-candidates',
    method: 'get',
    response: ({ query, headers }) => {
      const auth = requireAdmin(headers)
      if (auth.error) return auth.error
      // mock 演示：非 ACTIVE 的合约视为"已提交凭证"候选
      const list = contracts
        .filter((c) => c.status !== 'ACTIVE')
        .map((c) => ({
          contractId: c.contractId,
          title: c.title,
          description: c.acceptCriteria,
          category: c.category,
          status: c.status,
          deposit: c.deposit,
          deadline: c.deadline,
          userId: c.ownerUserId,
          nickname: c.ownerNickname,
          auditStatus: c.auditStatus || 'NORMAL',
          auditReason: c.auditReason || null,
          proofSubmitted: true,
          proofSubmittedAt: null,
          createdAt: c.createdAt
        }))
      return success(paginate(list, query))
    }
  },
  {
    url: '/api/admin/contracts/fake-proof-records',
    method: 'get',
    response: ({ query, headers }) => {
      const auth = requireAdmin(headers)
      if (auth.error) return auth.error
      let list = auditStore.filter((a) => a.auditType === 'FAKE_PROOF')
      if (query.contractId) list = list.filter((a) => a.contractId === Number(query.contractId))
      return success(paginate(list, query))
    }
  },
  {
    url: /^\/api\/admin\/contracts\/\d+\/fake-proof-audit$/,
    method: 'post',
    response: ({ url, body, headers }) => {
      const auth = requireAdmin(headers)
      if (auth.error) return auth.error
      const contractId = Number(url.split('/').slice(-2, -1)[0])
      const c = contracts.find((item) => item.contractId === contractId)
      if (!c) return fail(404, '合约不存在')
      const record = {
        id: nextAuditId++,
        contractId,
        contractTitle: c.title,
        auditType: 'FAKE_PROOF',
        violationType: body?.action === 'PASS' ? null : body?.violationType,
        reason: body?.reason || null,
        action: body?.action,
        auditorId: auth.viewer.userId,
        auditorNickname: auth.viewer.nickname,
        auditedAt: formatTime(new Date())
      }
      auditStore.unshift(record)
      if (body?.action === 'FLAG' || body?.action === 'TAKEDOWN') {
        c.auditStatus = 'TAKEN_DOWN'
        c.auditReason = body?.reason || null
        const owner = demoUsers.find((u) => u.userId === c.ownerUserId)
        if (owner) owner.manualRiskLevel = 'HIGH'
      }
      return success(null)
    }
  },

  // ==================== 用户/管理员账号管理 ====================
  {
    url: '/api/admin/users',
    method: 'get',
    response: ({ query, headers }) => {
      const auth = requireAdmin(headers)
      if (auth.error) return auth.error
      let list = demoUsers.map((u) => ({
        userId: u.userId,
        username: u.username,
        nickname: u.nickname,
        avatar: u.avatar,
        role: u.role || 'USER',
        status: u.status || 'NORMAL',
        manualRiskLevel: u.manualRiskLevel || null,
        balance: u.balance,
        frozen: u.frozen,
        createdAt: formatTime(new Date())
      }))
      if (query.keyword) {
        list = list.filter((i) => i.username.includes(query.keyword) || i.nickname.includes(query.keyword))
      }
      if (query.role) list = list.filter((i) => i.role === query.role)
      if (query.status) list = list.filter((i) => i.status === query.status)
      return success(paginate(list, query))
    }
  },
  {
    url: /^\/api\/admin\/users\/\d+\/ban$/,
    method: 'post',
    response: ({ url, headers }) => {
      const auth = requireAdmin(headers)
      if (auth.error) return auth.error
      const id = Number(url.split('/').slice(-2, -1)[0])
      const u = demoUsers.find((i) => i.userId === id)
      if (!u) return fail(404, '用户不存在')
      u.status = 'BANNED'
      return success(null)
    }
  },
  {
    url: /^\/api\/admin\/users\/\d+\/unban$/,
    method: 'post',
    response: ({ url, headers }) => {
      const auth = requireAdmin(headers)
      if (auth.error) return auth.error
      const id = Number(url.split('/').slice(-2, -1)[0])
      const u = demoUsers.find((i) => i.userId === id)
      if (!u) return fail(404, '用户不存在')
      u.status = 'NORMAL'
      return success(null)
    }
  },
  {
    url: /^\/api\/admin\/users\/\d+\/promote$/,
    method: 'post',
    response: ({ url, headers }) => {
      const auth = requireAdmin(headers)
      if (auth.error) return auth.error
      const id = Number(url.split('/').slice(-2, -1)[0])
      const u = demoUsers.find((i) => i.userId === id)
      if (!u) return fail(404, '用户不存在')
      u.role = 'ADMIN'
      return success(null)
    }
  },
  {
    url: /^\/api\/admin\/users\/\d+\/demote$/,
    method: 'post',
    response: ({ url, headers }) => {
      const auth = requireAdmin(headers)
      if (auth.error) return auth.error
      const id = Number(url.split('/').slice(-2, -1)[0])
      const u = demoUsers.find((i) => i.userId === id)
      if (!u) return fail(404, '用户不存在')
      u.role = 'USER'
      return success(null)
    }
  },

  // ==================== 平台公告（管理端） ====================
  {
    url: '/api/admin/announcements',
    method: 'get',
    response: ({ query, headers }) => {
      const auth = requireAdmin(headers)
      if (auth.error) return auth.error
      let list = [...announcementStore].sort((a, b) => b.id - a.id)
      if (query.status) list = list.filter((i) => i.status === query.status)
      return success(paginate(list, query))
    }
  },
  {
    url: '/api/admin/announcements',
    method: 'post',
    response: ({ body, headers }) => {
      const auth = requireAdmin(headers)
      if (auth.error) return auth.error
      const a = {
        id: nextAnnouncementId++,
        title: body?.title,
        content: body?.content,
        status: 'DRAFT',
        publisherId: auth.viewer.userId,
        publisherNickname: auth.viewer.nickname,
        publishedAt: null,
        offlineAt: null,
        createdAt: formatTime(new Date()),
        updatedAt: formatTime(new Date())
      }
      announcementStore.push(a)
      return success(a)
    }
  },
  {
    url: /^\/api\/admin\/announcements\/\d+$/,
    method: 'put',
    response: ({ url, body, headers }) => {
      const auth = requireAdmin(headers)
      if (auth.error) return auth.error
      const id = Number(url.split('/').pop())
      const a = announcementStore.find((i) => i.id === id)
      if (!a) return fail(404, '公告不存在')
      a.title = body?.title
      a.content = body?.content
      a.updatedAt = formatTime(new Date())
      return success(a)
    }
  },
  {
    url: /^\/api\/admin\/announcements\/\d+\/publish$/,
    method: 'post',
    response: ({ url, headers }) => {
      const auth = requireAdmin(headers)
      if (auth.error) return auth.error
      const id = Number(url.split('/').slice(-2, -1)[0])
      const a = announcementStore.find((i) => i.id === id)
      if (!a) return fail(404, '公告不存在')
      a.status = 'PUBLISHED'
      a.publishedAt = formatTime(new Date())
      a.offlineAt = null
      return success(null)
    }
  },
  {
    url: /^\/api\/admin\/announcements\/\d+\/offline$/,
    method: 'post',
    response: ({ url, headers }) => {
      const auth = requireAdmin(headers)
      if (auth.error) return auth.error
      const id = Number(url.split('/').slice(-2, -1)[0])
      const a = announcementStore.find((i) => i.id === id)
      if (!a) return fail(404, '公告不存在')
      a.status = 'OFFLINE'
      a.offlineAt = formatTime(new Date())
      return success(null)
    }
  },
  {
    url: /^\/api\/admin\/announcements\/\d+$/,
    method: 'delete',
    response: ({ url, headers }) => {
      const auth = requireAdmin(headers)
      if (auth.error) return auth.error
      const id = Number(url.split('/').pop())
      const idx = announcementStore.findIndex((i) => i.id === id)
      if (idx < 0) return fail(404, '公告不存在')
      announcementStore.splice(idx, 1)
      return success(null)
    }
  },

  // ==================== 平台公告（C 端公开读，不鉴权） ====================
  {
    url: '/api/announcements',
    method: 'get',
    response: ({ query }) => {
      const list = announcementStore
        .filter((a) => a.status === 'PUBLISHED')
        .sort((a, b) => b.id - a.id)
        .map((a) => ({ id: a.id, title: a.title, publishedAt: a.publishedAt }))
      return success(paginate(list, query))
    }
  },
  {
    url: /^\/api\/announcements\/\d+$/,
    method: 'get',
    response: ({ url }) => {
      const id = Number(url.split('/').pop())
      const a = announcementStore.find((i) => i.id === id && i.status === 'PUBLISHED')
      if (!a) return fail(404, '公告不存在或未发布')
      return success({ id: a.id, title: a.title, content: a.content, publishedAt: a.publishedAt, createdAt: a.createdAt })
    }
  }
]
