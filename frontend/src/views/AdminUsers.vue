<template>
  <div v-loading="loading" class="admin-users-page">
    <header class="page-header">
      <div>
        <h1>用户管理</h1>
        <p>管理用户账号状态与管理员权限</p>
      </div>
      <el-button text :loading="loading" @click="load">
        <el-icon><Refresh /></el-icon>
        刷新
      </el-button>
    </header>

    <div class="filters">
      <el-input
        v-model="keyword"
        placeholder="搜索用户名 / 昵称"
        clearable
        style="width: 220px"
        @keyup.enter="load"
        @clear="load"
      />
      <el-select v-model="roleFilter" placeholder="角色" clearable style="width: 130px" @change="load">
        <el-option label="管理员" value="ADMIN" />
        <el-option label="普通用户" value="USER" />
      </el-select>
      <el-select v-model="statusFilter" placeholder="状态" clearable style="width: 130px" @change="load">
        <el-option label="正常" value="NORMAL" />
        <el-option label="已封禁" value="BANNED" />
      </el-select>
      <el-button type="primary" @click="load">查询</el-button>
    </div>

    <el-table :data="records" stripe class="user-table">
      <el-table-column prop="userId" label="ID" width="70" />
      <el-table-column prop="username" label="用户名" min-width="120" />
      <el-table-column prop="nickname" label="昵称" min-width="120" />
      <el-table-column label="角色" width="100">
        <template #default="{ row }">
          <el-tag :type="row.role === 'ADMIN' ? 'danger' : 'info'" effect="plain">
            {{ row.role === 'ADMIN' ? '管理员' : '用户' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === 'BANNED' ? 'danger' : 'success'" effect="light">
            {{ row.status === 'BANNED' ? '已封禁' : '正常' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="风险等级" width="100">
        <template #default="{ row }">
          <span v-if="row.manualRiskLevel">{{ row.manualRiskLevel }}</span>
          <span v-else class="muted">—</span>
        </template>
      </el-table-column>
      <el-table-column label="余额" width="100">
        <template #default="{ row }">{{ formatMoney(row.balance) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="280" fixed="right">
        <template #default="{ row }">
          <template v-if="row.status === 'BANNED'">
            <el-button size="small" type="success" plain @click="unban(row)">解封</el-button>
          </template>
          <template v-else>
            <el-button
              v-if="row.role !== 'ADMIN'"
              size="small"
              type="danger"
              plain
              @click="ban(row)"
            >封禁</el-button>
          </template>
          <el-button
            v-if="row.role !== 'ADMIN'"
            size="small"
            type="primary"
            plain
            @click="promote(row)"
          >设为管理员</el-button>
          <el-button
            v-if="row.role === 'ADMIN'"
            size="small"
            type="warning"
            plain
            @click="demote(row)"
          >取消管理员</el-button>
        </template>
      </el-table-column>
      <template #empty>
        <el-empty description="暂无用户" />
      </template>
    </el-table>

    <div v-if="total > size" class="pagination">
      <el-pagination
        v-model:current-page="page"
        :page-size="size"
        :total="total"
        layout="prev, pager, next"
        @current-change="load"
      />
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Refresh } from '@element-plus/icons-vue'
import { getAdminUsersApi, banUserApi, unbanUserApi, promoteUserApi, demoteUserApi } from '../api/admin'
import { formatMoney } from '../utils/contract'

const loading = ref(false)
const records = ref([])
const page = ref(1)
const size = 10
const total = ref(0)
const keyword = ref('')
const roleFilter = ref('')
const statusFilter = ref('')

async function load() {
  loading.value = true
  try {
    const data = await getAdminUsersApi({
      page: page.value,
      size,
      keyword: keyword.value || undefined,
      role: roleFilter.value || undefined,
      status: statusFilter.value || undefined
    })
    records.value = data?.records || []
    total.value = Number(data?.total || 0)
  } catch {
    records.value = []
  } finally {
    loading.value = false
  }
}

async function confirm(message) {
  try {
    await ElMessageBox.confirm(message, '确认', { type: 'warning' })
    return true
  } catch {
    return false
  }
}

async function ban(row) {
  if (!(await confirm(`确认封禁用户「${row.nickname}」吗？`))) return
  try {
    await banUserApi(row.userId)
    ElMessage.success('已封禁')
    load()
  } catch {}
}

async function unban(row) {
  if (!(await confirm(`确认解封用户「${row.nickname}」吗？`))) return
  try {
    await unbanUserApi(row.userId)
    ElMessage.success('已解封')
    load()
  } catch {}
}

async function promote(row) {
  if (!(await confirm(`确认将「${row.nickname}」设为管理员吗？`))) return
  try {
    await promoteUserApi(row.userId)
    ElMessage.success('已设为管理员')
    load()
  } catch {}
}

async function demote(row) {
  if (!(await confirm(`确认取消「${row.nickname}」的管理员权限吗？`))) return
  try {
    await demoteUserApi(row.userId)
    ElMessage.success('已取消管理员')
    load()
  } catch {}
}

onMounted(load)
</script>

<style scoped>
.admin-users-page { max-width: 1200px; margin: 0 auto; padding: 32px 24px 48px; }
.page-header { display: flex; justify-content: space-between; align-items: flex-end; gap: 16px; margin-bottom: 24px; }
.page-header h1 { margin: 0 0 8px; color: var(--ink); font-size: 30px; }
.page-header p { margin: 0; color: var(--ink-3); }
.filters { display: flex; flex-wrap: wrap; gap: 10px; margin-bottom: 18px; }
.user-table { width: 100%; }
.muted { color: var(--ink-4); }
.pagination { display: flex; justify-content: center; margin-top: 24px; }
</style>
