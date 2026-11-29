<template>
  <div v-loading="loading" class="admin-content-audit-page">
    <header class="page-header">
      <div>
        <h1>内容审核</h1>
        <p>审核广场合约内容，处理违规信息</p>
      </div>
      <el-button text :loading="loading" @click="load">
        <el-icon><Refresh /></el-icon>
        刷新
      </el-button>
    </header>

    <div class="filters">
      <el-input
        v-model="keyword"
        placeholder="搜索标题"
        clearable
        style="width: 220px"
        @keyup.enter="load"
        @clear="load"
      />
      <el-select v-model="auditStatusFilter" placeholder="审核状态" clearable style="width: 140px" @change="load">
        <el-option label="正常" value="NORMAL" />
        <el-option label="已下架" value="TAKEN_DOWN" />
      </el-select>
      <el-button type="primary" @click="load">查询</el-button>
    </div>

    <div v-if="records.length" class="contract-list">
      <el-card v-for="c in records" :key="c.contractId" class="audit-card" shadow="never">
        <div class="card-head">
          <div class="title-tags">
            <el-tag size="small" effect="plain" round>{{ getCategoryText(c.category) }}</el-tag>
            <el-tag
              :type="c.auditStatus === 'TAKEN_DOWN' ? 'danger' : 'success'"
              size="small"
              effect="light"
            >{{ c.auditStatus === 'TAKEN_DOWN' ? '已下架' : '正常' }}</el-tag>
          </div>
          <h2 class="card-title">{{ c.title }}</h2>
          <div class="card-meta">
            <span>创建者：{{ c.nickname || '用户' }}</span>
            <span>状态：{{ getContractStatusText(c.status) }}</span>
            <span v-if="c.auditReason">下架原因：{{ c.auditReason }}</span>
          </div>
        </div>
        <p class="card-desc">{{ c.description || '无描述' }}</p>
        <div class="card-footer">
          <el-button
            v-if="c.auditStatus === 'TAKEN_DOWN'"
            size="small"
            type="success"
            plain
            @click="openAudit(c, 'PASS')"
          >恢复正常</el-button>
          <el-button size="small" plain @click="openAudit(c, 'FLAG')">标记违规</el-button>
          <el-button size="small" type="danger" plain @click="openAudit(c, 'TAKEDOWN')">下架</el-button>
        </div>
      </el-card>
    </div>
    <el-empty v-else-if="!loading" description="暂无待审核合约" />

    <div v-if="total > size" class="pagination">
      <el-pagination
        v-model:current-page="page"
        :page-size="size"
        :total="total"
        layout="prev, pager, next"
        @current-change="load"
      />
    </div>

    <!-- 审核弹窗 -->
    <el-dialog v-model="dialogVisible" title="内容审核" width="560px">
      <template v-if="current">
        <div class="dialog-contract">
          <strong>{{ current.title }}</strong>
        </div>
        <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
          <el-form-item v-if="form.action !== 'PASS'" label="违规类型" prop="violationType">
            <el-select v-model="form.violationType" placeholder="请选择违规类型" style="width: 100%">
              <el-option label="违法违规信息" value="CONTENT_ILLEGAL" />
              <el-option label="垃圾/广告" value="CONTENT_SPAM" />
              <el-option label="辱骂/攻击性内容" value="CONTENT_ABUSE" />
              <el-option label="其他内容违规" value="CONTENT_OTHER" />
            </el-select>
          </el-form-item>
          <el-form-item label="审核说明" prop="reason">
            <el-input v-model.trim="form.reason" type="textarea" :rows="4" maxlength="500" show-word-limit />
          </el-form-item>
        </el-form>
      </template>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submit">确认</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Refresh } from '@element-plus/icons-vue'
import { getAuditCandidatesApi, auditContractApi } from '../api/admin'
import { getCategoryText, getContractStatusText } from '../utils/contract'

const loading = ref(false)
const submitting = ref(false)
const records = ref([])
const page = ref(1)
const size = 10
const total = ref(0)
const keyword = ref('')
const auditStatusFilter = ref('')

const dialogVisible = ref(false)
const current = ref(null)
const formRef = ref()
const form = reactive({ action: 'FLAG', violationType: '', reason: '' })
const rules = {
  violationType: [{ required: true, message: '请选择违规类型', trigger: 'change' }],
  reason: [{ required: true, message: '请填写审核说明', trigger: 'blur' }]
}

async function load() {
  loading.value = true
  try {
    const data = await getAuditCandidatesApi({
      page: page.value,
      size,
      keyword: keyword.value || undefined,
      auditStatus: auditStatusFilter.value || undefined
    })
    records.value = data?.records || []
    total.value = Number(data?.total || 0)
  } catch {
    records.value = []
  } finally {
    loading.value = false
  }
}

function openAudit(c, action) {
  current.value = c
  form.action = action
  form.violationType = ''
  form.reason = ''
  dialogVisible.value = true
}

async function submit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  try {
    await auditContractApi(current.value.contractId, {
      action: form.action,
      violationType: form.action === 'PASS' ? null : form.violationType,
      reason: form.reason
    })
    ElMessage.success('审核完成')
    dialogVisible.value = false
    load()
  } catch {
  } finally {
    submitting.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.admin-content-audit-page { max-width: 960px; margin: 0 auto; padding: 32px 24px 48px; }
.page-header { display: flex; justify-content: space-between; align-items: flex-end; gap: 16px; margin-bottom: 24px; }
.page-header h1 { margin: 0 0 8px; color: var(--ink); font-size: 30px; }
.page-header p { margin: 0; color: var(--ink-3); }
.filters { display: flex; flex-wrap: wrap; gap: 10px; margin-bottom: 18px; }
.contract-list { display: grid; gap: 18px; }
.audit-card { border: 1px solid var(--line); border-radius: var(--radius-card); }
.title-tags { display: flex; gap: 8px; margin-bottom: 10px; }
.card-title { margin: 0 0 10px; color: var(--ink); font-family: var(--font-display); font-size: 20px; }
.card-meta { display: flex; flex-wrap: wrap; gap: 16px; color: var(--ink-4); font-size: 13px; }
.card-desc { margin: 12px 0 0; color: var(--ink-2); font-size: 14px; line-height: 1.8; }
.card-footer { display: flex; justify-content: flex-end; gap: 10px; margin-top: 16px; }
.dialog-contract { padding: 12px 14px; margin-bottom: 16px; background: var(--panel); border-radius: 3px; }
.pagination { display: flex; justify-content: center; margin-top: 24px; }
</style>
