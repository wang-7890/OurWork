<template>
  <div v-loading="loading" class="admin-disputes-page">
    <header class="page-header">
      <div>
        <h1>争议仲裁工单</h1>
        <p>处理合约争议，进行仲裁裁定</p>
      </div>
      <div class="header-actions">
        <el-button text :loading="loading" @click="load">
          <el-icon><Refresh /></el-icon>
          刷新
        </el-button>
        <el-button type="primary" @click="openCreate">发起工单</el-button>
      </div>
    </header>

    <div class="filters">
      <el-select v-model="statusFilter" placeholder="工单状态" clearable style="width: 150px" @change="load">
        <el-option label="待处理" value="OPEN" />
        <el-option label="处理中" value="PROCESSING" />
        <el-option label="已裁定" value="RESOLVED" />
        <el-option label="已关闭" value="CLOSED" />
      </el-select>
      <el-button type="primary" @click="load">查询</el-button>
    </div>

    <div v-if="records.length" class="ticket-list">
      <el-card v-for="t in records" :key="t.id" class="ticket-card" shadow="never">
        <div class="card-head">
          <div class="title-tags">
            <el-tag :type="statusTagType(t.status)" size="small" effect="light">
              {{ statusText(t.status) }}
            </el-tag>
            <el-tag v-if="t.result" size="small" effect="plain" round>
              {{ t.result === 'SUCCESS' ? '裁决成功' : '裁决失败' }}
            </el-tag>
          </div>
          <h2 class="card-title">{{ t.title }}</h2>
          <div class="card-meta">
            <span>合约：{{ t.contractTitle || t.contractId }}</span>
            <span>发起人：{{ t.applicantNickname || '—' }}</span>
            <span>创建时间：{{ formatDateTime(t.createdAt) }}</span>
          </div>
        </div>
        <div class="card-footer">
          <el-button size="small" @click="openDetail(t)">详情</el-button>
          <template v-if="t.status === 'OPEN' || t.status === 'PROCESSING'">
            <el-button size="small" type="primary" @click="openHandle(t)">裁定</el-button>
            <el-button size="small" type="warning" plain @click="close(t)">关闭</el-button>
          </template>
        </div>
      </el-card>
    </div>
    <el-empty v-else-if="!loading" description="暂无争议工单" />

    <div v-if="total > size" class="pagination">
      <el-pagination
        v-model:current-page="page"
        :page-size="size"
        :total="total"
        layout="prev, pager, next"
        @current-change="load"
      />
    </div>

    <!-- 发起工单弹窗 -->
    <el-dialog v-model="createVisible" title="发起争议工单" width="560px">
      <el-form ref="createFormRef" :model="createForm" :rules="createRules" label-position="top">
        <el-form-item label="合约 ID" prop="contractId">
          <el-input v-model.trim="createForm.contractId" placeholder="请输入争议合约 ID" />
        </el-form-item>
        <el-form-item label="争议事由" prop="title">
          <el-input v-model.trim="createForm.title" maxlength="100" show-word-limit />
        </el-form-item>
        <el-form-item label="争议详情" prop="description">
          <el-input v-model.trim="createForm.description" type="textarea" :rows="4" maxlength="500" show-word-limit />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitCreate">创建</el-button>
      </template>
    </el-dialog>

    <!-- 裁定弹窗 -->
    <el-dialog v-model="handleVisible" title="争议裁定" width="560px">
      <template v-if="current">
        <div class="dialog-contract">
          <strong>{{ current.title }}</strong>
          <p class="muted">合约：{{ current.contractTitle || current.contractId }}</p>
        </div>
        <el-form ref="handleFormRef" :model="handleForm" label-position="top">
          <el-form-item label="裁定结果">
            <el-radio-group v-model="handleForm.result" class="verdict-group">
              <el-radio value="SUCCESS" border>履约成功</el-radio>
              <el-radio value="FAIL" border>履约失败</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item label="裁定说明">
            <el-input v-model.trim="handleForm.resultNote" type="textarea" :rows="4" maxlength="500" show-word-limit />
          </el-form-item>
        </el-form>
      </template>
      <template #footer>
        <el-button @click="handleVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitHandle">确认裁定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Refresh } from '@element-plus/icons-vue'
import {
  getDisputesApi,
  getDisputeDetailApi,
  createDisputeApi,
  handleDisputeApi,
  closeDisputeApi
} from '../api/admin'
import { formatDateTime } from '../utils/contract'

const loading = ref(false)
const submitting = ref(false)
const records = ref([])
const page = ref(1)
const size = 10
const total = ref(0)
const statusFilter = ref('')

const createVisible = ref(false)
const handleVisible = ref(false)
const current = ref(null)
const createFormRef = ref()
const handleFormRef = ref()
const createForm = reactive({ contractId: '', title: '', description: '' })
const handleForm = reactive({ result: '', resultNote: '' })
const createRules = {
  contractId: [{ required: true, message: '请输入合约 ID', trigger: 'blur' }],
  title: [{ required: true, message: '请输入争议事由', trigger: 'blur' }]
}

function statusText(status) {
  return { OPEN: '待处理', PROCESSING: '处理中', RESOLVED: '已裁定', CLOSED: '已关闭' }[status] || status
}
function statusTagType(status) {
  return { OPEN: 'warning', PROCESSING: 'primary', RESOLVED: 'success', CLOSED: 'info' }[status] || 'info'
}

async function load() {
  loading.value = true
  try {
    const data = await getDisputesApi({
      page: page.value,
      size,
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

function openCreate() {
  createForm.contractId = ''
  createForm.title = ''
  createForm.description = ''
  createVisible.value = true
}

async function submitCreate() {
  const valid = await createFormRef.value.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  try {
    await createDisputeApi({
      contractId: Number(createForm.contractId),
      title: createForm.title,
      description: createForm.description
    })
    ElMessage.success('工单已创建')
    createVisible.value = false
    load()
  } catch {
  } finally {
    submitting.value = false
  }
}

async function openDetail(t) {
  try {
    const detail = await getDisputeDetailApi(t.id)
    ElMessageBox.alert(
      `事由：${detail.title}\n详情：${detail.description || '无'}\n裁定说明：${detail.resultNote || '无'}`,
      '工单详情',
      { confirmButtonText: '关闭' }
    )
  } catch {}
}

function openHandle(t) {
  current.value = t
  handleForm.result = 'SUCCESS'
  handleForm.resultNote = ''
  handleVisible.value = true
}

async function submitHandle() {
  submitting.value = true
  try {
    await handleDisputeApi(current.value.id, {
      result: handleForm.result,
      resultNote: handleForm.resultNote
    })
    ElMessage.success('裁定完成')
    handleVisible.value = false
    load()
  } catch {
  } finally {
    submitting.value = false
  }
}

async function close(t) {
  try {
    await ElMessageBox.confirm('确认关闭该工单吗？', '确认', { type: 'warning' })
  } catch {
    return
  }
  try {
    await closeDisputeApi(t.id)
    ElMessage.success('已关闭')
    load()
  } catch {}
}

onMounted(load)
</script>

<style scoped>
.admin-disputes-page { max-width: 960px; margin: 0 auto; padding: 32px 24px 48px; }
.page-header { display: flex; justify-content: space-between; align-items: flex-end; gap: 16px; margin-bottom: 24px; }
.page-header h1 { margin: 0 0 8px; color: var(--ink); font-size: 30px; }
.page-header p { margin: 0; color: var(--ink-3); }
.header-actions { display: flex; gap: 10px; }
.filters { display: flex; flex-wrap: wrap; gap: 10px; margin-bottom: 18px; }
.ticket-list { display: grid; gap: 18px; }
.ticket-card { border: 1px solid var(--line); border-radius: var(--radius-card); }
.title-tags { display: flex; gap: 8px; margin-bottom: 10px; }
.card-title { margin: 0 0 10px; color: var(--ink); font-family: var(--font-display); font-size: 20px; }
.card-meta { display: flex; flex-wrap: wrap; gap: 16px; color: var(--ink-4); font-size: 13px; }
.card-footer { display: flex; justify-content: flex-end; gap: 10px; margin-top: 16px; }
.dialog-contract { padding: 12px 14px; margin-bottom: 16px; background: var(--panel); border-radius: 3px; }
.dialog-contract p { margin: 6px 0 0; color: var(--ink-3); font-size: 13px; }
.muted { color: var(--ink-4); }
.verdict-group { display: flex; gap: 12px; }
.pagination { display: flex; justify-content: center; margin-top: 24px; }
</style>
