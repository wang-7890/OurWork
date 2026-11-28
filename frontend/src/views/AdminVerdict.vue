<template>
  <div v-loading="loading" class="admin-verdict-page">
    <header class="page-header">
      <div>
        <h1>兜底裁决</h1>
        <p>以下是无见证人的待裁决合约，需要管理员单独审核并兜底裁决</p>
      </div>
      <el-button text :loading="loading" @click="load">
        <el-icon><Refresh /></el-icon>
        刷新
      </el-button>
    </header>

    <el-result
      v-if="!loading && loadError"
      class="error-state"
      icon="error"
      title="兜底裁决列表加载失败"
      sub-title="请确认当前账号具备管理员权限"
    >
      <template #extra>
        <el-button type="primary" @click="load">重新加载</el-button>
      </template>
    </el-result>

    <el-empty
      v-else-if="!loading && !records.length"
      class="empty-state"
      description="暂无需要兜底裁决的无见证人合约"
    />

    <div v-else class="contract-list">
      <el-card
        v-for="contract in records"
        :key="contract.contractId"
        class="verdict-card"
        shadow="never"
      >
        <div class="card-head">
          <div class="title-tags">
            <el-tag size="small" effect="plain" round>
              {{ getCategoryText(contract.category) }}
            </el-tag>
            <ContractStatusTag :status="contract.status" />
            <el-tag size="small" type="info" effect="plain" round>无见证人</el-tag>
          </div>
          <h2 class="card-title">{{ contract.title }}</h2>
          <div class="card-meta">
            <span>创建者：{{ contract.owner?.nickname || '用户' }}</span>
            <span>押金：{{ formatMoney(contract.deposit) }}</span>
            <span>截止时间：{{ formatDateTime(contract.deadline) }}</span>
          </div>
        </div>

        <div class="proof-block">
          <div class="block-title">履约凭证</div>
          <template v-if="contract.proofSubmitted">
            <p class="proof-text">{{ contract.proofText }}</p>
            <div class="proof-time">
              提交时间：{{ formatDateTime(contract.submittedAt) }}
            </div>
          </template>
          <el-alert
            v-else
            type="warning"
            :closable="false"
            show-icon
            title="创建者尚未提交履约凭证"
          />
        </div>

        <div class="card-footer">
          <el-button @click="router.push(`/contract/${contract.contractId}`)">
            查看详情
          </el-button>
          <el-button type="primary" @click="openVerdictDialog(contract)">
            兜底裁决
          </el-button>
        </div>
      </el-card>
    </div>

    <!-- 兜底裁决弹窗 -->
    <el-dialog v-model="dialogVisible" title="管理员兜底裁决" width="560px">
      <template v-if="currentContract">
        <div class="dialog-contract">
          <el-tag size="small" effect="plain" round>
            {{ getCategoryText(currentContract.category) }}
          </el-tag>
          <strong>{{ currentContract.title }}</strong>
        </div>

        <el-form
          ref="verdictFormRef"
          :model="verdictForm"
          :rules="verdictRules"
          label-position="top"
        >
          <el-form-item label="裁决结果" prop="verdict">
            <el-radio-group v-model="verdictForm.verdict" class="verdict-group">
              <el-radio value="SUCCESS" border>
                <span class="verdict-success">履约成功</span>
              </el-radio>
              <el-radio value="FAIL" border>
                <span class="verdict-fail">履约失败</span>
              </el-radio>
            </el-radio-group>
          </el-form-item>

          <el-form-item label="裁决说明" prop="comment">
            <el-input
              v-model.trim="verdictForm.comment"
              type="textarea"
              :rows="4"
              maxlength="200"
              show-word-limit
              placeholder="请说明兜底裁决的理由"
            />
          </el-form-item>
        </el-form>
      </template>

      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">
          确认裁决并结算
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Refresh } from '@element-plus/icons-vue'
import ContractStatusTag from '../components/ContractStatusTag.vue'
import { getAdminPendingVerdictsApi, adminVerdictApi } from '../api/contract'
import {
  formatDateTime,
  formatMoney,
  getCategoryText
} from '../utils/contract'

const router = useRouter()

const loading = ref(false)
const submitting = ref(false)
const loadError = ref(false)
const records = ref([])

const dialogVisible = ref(false)
const currentContract = ref(null)
const verdictFormRef = ref()

const verdictForm = reactive({
  verdict: '',
  comment: ''
})

const verdictRules = {
  verdict: [{ required: true, message: '请选择裁决结果', trigger: 'change' }],
  comment: [
    { required: true, message: '请填写裁决说明', trigger: 'blur' },
    { max: 200, message: '裁决说明不能超过 200 字', trigger: 'blur' }
  ]
}

async function load() {
  loading.value = true
  loadError.value = false

  try {
    const pageData = await getAdminPendingVerdictsApi({ page: 1, size: 50 })
    records.value = pageData?.records || []
  } catch {
    records.value = []
    loadError.value = true
  } finally {
    loading.value = false
  }
}

function openVerdictDialog(contract) {
  currentContract.value = contract
  verdictForm.verdict = ''
  verdictForm.comment = ''
  dialogVisible.value = true
}

async function handleSubmit() {
  const valid = await verdictFormRef.value.validate().catch(() => false)

  if (!valid) {
    return
  }

  submitting.value = true

  try {
    await adminVerdictApi(currentContract.value.contractId, {
      verdict: verdictForm.verdict,
      comment: verdictForm.comment
    })

    // 移除已裁决的合约
    records.value = records.value.filter(
      (item) => item.contractId !== currentContract.value.contractId
    )

    dialogVisible.value = false
    ElMessage.success('兜底裁决完成，合约已结算')
  } catch {
    // request.js 已统一展示错误
  } finally {
    submitting.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.admin-verdict-page { max-width: 960px; margin: 0 auto; padding: 32px 24px 48px; }
.page-header { display: flex; justify-content: space-between; align-items: flex-end; gap: 16px; margin-bottom: 24px; }
.page-header h1 { margin: 0 0 8px; color: var(--ink); font-size: 30px; }
.page-header p { margin: 0; color: var(--ink-3); }
.empty-state, .error-state { padding: 44px 24px; background: var(--surface); border: 1px solid var(--line); border-radius: var(--radius-card); }
.contract-list { display: grid; gap: 18px; }
.verdict-card { border: 1px solid var(--line); border-radius: var(--radius-card); }
.title-tags { display: flex; gap: 8px; margin-bottom: 10px; }
.card-title { margin: 0 0 10px; color: var(--ink); font-family: var(--font-display); font-size: 20px; letter-spacing: .03em; }
.card-meta { display: flex; flex-wrap: wrap; gap: 18px; color: var(--ink-4); font-size: 13px; }
.proof-block { margin-top: 16px; padding: 14px 16px; border-left: 1px solid var(--brand-border); background: var(--panel); }
.block-title { margin-bottom: 8px; color: var(--ink-2); font-size: 13px; font-weight: 600; }
.proof-text { margin: 0; color: var(--ink-2); font-size: 14px; line-height: 1.8; }
.proof-time { margin-top: 8px; color: var(--ink-4); font-size: 12px; }
.card-footer { display: flex; justify-content: flex-end; gap: 10px; margin-top: 16px; }
.dialog-contract { display: flex; align-items: center; gap: 10px; margin-bottom: 20px; padding: 12px 14px; border-radius: 3px; background: var(--panel); }
.verdict-group { display: flex; gap: 12px; }
.verdict-success { color: var(--success); font-weight: 600; }
.verdict-fail { color: var(--danger); font-weight: 600; }
@media (max-width: 720px) {
  .page-header { align-items: flex-start; flex-direction: column; }
}
</style>
