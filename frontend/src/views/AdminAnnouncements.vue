<template>
  <div v-loading="loading" class="admin-announcements-page">
    <header class="page-header">
      <div>
        <h1>平台公告</h1>
        <p>发布、编辑、下架平台公告</p>
      </div>
      <div class="header-actions">
        <el-button text :loading="loading" @click="load">
          <el-icon><Refresh /></el-icon>
          刷新
        </el-button>
        <el-button type="primary" @click="openCreate">新建公告</el-button>
      </div>
    </header>

    <el-table :data="records" stripe class="ann-table">
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column prop="title" label="标题" min-width="240" />
      <el-table-column label="状态" width="110">
        <template #default="{ row }">
          <el-tag :type="statusTagType(row.status)" effect="light">
            {{ statusText(row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="发布人" width="120">
        <template #default="{ row }">{{ row.publisherNickname || '—' }}</template>
      </el-table-column>
      <el-table-column label="发布时间" width="180">
        <template #default="{ row }">{{ formatDateTime(row.publishedAt) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="300" fixed="right">
        <template #default="{ row }">
          <el-button
            v-if="row.status !== 'PUBLISHED'"
            size="small"
            type="primary"
            plain
            @click="publish(row)"
          >发布</el-button>
          <el-button
            v-if="row.status === 'PUBLISHED'"
            size="small"
            type="warning"
            plain
            @click="offline(row)"
          >下线</el-button>
          <el-button
            v-if="row.status !== 'PUBLISHED'"
            size="small"
            plain
            @click="openEdit(row)"
          >编辑</el-button>
          <el-button size="small" type="danger" plain @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
      <template #empty>
        <el-empty description="暂无公告" />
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

    <!-- 新建/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="editingId ? '编辑公告' : '新建公告'" width="640px">
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
        <el-form-item label="标题" prop="title">
          <el-input v-model.trim="form.title" maxlength="100" show-word-limit />
        </el-form-item>
        <el-form-item label="正文" prop="content">
          <el-input v-model="form.content" type="textarea" :rows="8" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Refresh } from '@element-plus/icons-vue'
import {
  getAdminAnnouncementsApi,
  createAnnouncementApi,
  updateAnnouncementApi,
  publishAnnouncementApi,
  offlineAnnouncementApi,
  deleteAnnouncementApi
} from '../api/admin'
import { formatDateTime } from '../utils/contract'

const loading = ref(false)
const submitting = ref(false)
const records = ref([])
const page = ref(1)
const size = 10
const total = ref(0)

const dialogVisible = ref(false)
const editingId = ref(null)
const formRef = ref()
const form = reactive({ title: '', content: '' })
const rules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  content: [{ required: true, message: '请输入正文', trigger: 'blur' }]
}

function statusText(status) {
  return { DRAFT: '草稿', PUBLISHED: '已发布', OFFLINE: '已下线' }[status] || status
}
function statusTagType(status) {
  return { DRAFT: 'info', PUBLISHED: 'success', OFFLINE: 'warning' }[status] || 'info'
}

async function load() {
  loading.value = true
  try {
    const data = await getAdminAnnouncementsApi({ page: page.value, size })
    records.value = data?.records || []
    total.value = Number(data?.total || 0)
  } catch {
    records.value = []
  } finally {
    loading.value = false
  }
}

function openCreate() {
  editingId.value = null
  form.title = ''
  form.content = ''
  dialogVisible.value = true
}

function openEdit(row) {
  editingId.value = row.id
  form.title = row.title
  form.content = row.content || ''
  dialogVisible.value = true
}

async function submit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  try {
    if (editingId.value) {
      await updateAnnouncementApi(editingId.value, { title: form.title, content: form.content })
      ElMessage.success('已更新')
    } else {
      await createAnnouncementApi({ title: form.title, content: form.content })
      ElMessage.success('已创建草稿')
    }
    dialogVisible.value = false
    load()
  } catch {
  } finally {
    submitting.value = false
  }
}

async function publish(row) {
  try {
    await publishAnnouncementApi(row.id)
    ElMessage.success('已发布')
    load()
  } catch {}
}

async function offline(row) {
  try {
    await ElMessageBox.confirm('确认下线该公告吗？', '确认', { type: 'warning' })
  } catch {
    return
  }
  try {
    await offlineAnnouncementApi(row.id)
    ElMessage.success('已下线')
    load()
  } catch {}
}

async function remove(row) {
  try {
    await ElMessageBox.confirm('确认删除该公告吗？', '确认', { type: 'warning' })
  } catch {
    return
  }
  try {
    await deleteAnnouncementApi(row.id)
    ElMessage.success('已删除')
    load()
  } catch {}
}

onMounted(load)
</script>

<style scoped>
.admin-announcements-page { max-width: 1200px; margin: 0 auto; padding: 32px 24px 48px; }
.page-header { display: flex; justify-content: space-between; align-items: flex-end; gap: 16px; margin-bottom: 24px; }
.page-header h1 { margin: 0 0 8px; color: var(--ink); font-size: 30px; }
.page-header p { margin: 0; color: var(--ink-3); }
.header-actions { display: flex; gap: 10px; }
.ann-table { width: 100%; }
.pagination { display: flex; justify-content: center; margin-top: 24px; }
</style>
