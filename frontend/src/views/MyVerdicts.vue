<template>
  <div v-loading="loading" class="my-verdicts-page">
    <header class="page-header">
      <div>
        <h1>我的裁决记录</h1>
        <p>这里只显示你以见证人身份提交过裁决的合约</p>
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
      title="裁决记录加载失败"
      sub-title="当前网络异常或服务不可用，请稍后重试"
    >
      <template #extra>
        <el-button type="primary" @click="load">重新加载</el-button>
      </template>
    </el-result>

    <el-empty
      v-else-if="!loading && !records.length"
      class="empty-state"
      description="你还没有提交过任何裁决"
    >
      <div class="empty-actions">
        <el-button type="primary" @click="router.push('/voting')">
          去待裁决列表投票
        </el-button>
      </div>
    </el-empty>

    <div v-else class="record-list">
      <el-card
        v-for="record in records"
        :key="record.contractId"
        class="record-card"
        shadow="never"
      >
        <div class="card-head">
          <div class="title-tags">
            <el-tag size="small" effect="plain" round>
              {{ getCategoryText(record.category) }}
            </el-tag>
            <ContractStatusTag :status="record.status" />
          </div>
          <h2 class="card-title">{{ record.title }}</h2>
          <div class="card-meta">
            <span>创建者：{{ record.ownerNickname || '用户' }}</span>
            <span>押金：{{ formatMoney(record.deposit) }}</span>
            <span>截止时间：{{ formatDateTime(record.deadline) }}</span>
          </div>
        </div>

        <div class="my-vote-block">
          <div class="block-title">我的裁决</div>
          <div class="my-vote-row">
            <el-tag
              :type="record.myVote?.verdict === 'SUCCESS' ? 'success' : 'danger'"
              effect="light"
            >
              {{ verdictText(record.myVote?.verdict) }}
            </el-tag>
            <span class="vote-time">
              裁决时间：{{ formatDateTime(record.myVote?.votedAt) }}
            </span>
          </div>
          <p v-if="record.myVote?.comment" class="vote-comment">
            {{ record.myVote.comment }}
          </p>
        </div>

        <div class="card-footer">
          <el-button @click="router.push(`/contract/${record.contractId}`)">
            查看合约详情
          </el-button>
        </div>
      </el-card>
    </div>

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
import { useRouter } from 'vue-router'
import { Refresh } from '@element-plus/icons-vue'
import ContractStatusTag from '../components/ContractStatusTag.vue'
import { getMyVerdictsApi } from '../api/contract'
import {
  formatDateTime,
  formatMoney,
  getCategoryText,
  VERDICT_TEXT
} from '../utils/contract'

const router = useRouter()

const loading = ref(false)
const loadError = ref(false)
const records = ref([])
const page = ref(1)
const size = 10
const total = ref(0)

function verdictText(value) {
  return VERDICT_TEXT[value] || '未知'
}

async function load() {
  loading.value = true
  loadError.value = false

  try {
    const pageData = await getMyVerdictsApi({ page: page.value, size })
    records.value = pageData?.records || []
    total.value = Number(pageData?.total || 0)
  } catch {
    records.value = []
    loadError.value = true
  } finally {
    loading.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.my-verdicts-page { max-width: 960px; margin: 0 auto; padding: 32px 24px 48px; }
.page-header { display: flex; justify-content: space-between; align-items: flex-end; gap: 16px; margin-bottom: 24px; }
.page-header h1 { margin: 0 0 8px; color: var(--ink); font-size: 30px; }
.page-header p { margin: 0; color: var(--ink-3); }
.empty-state, .error-state { padding: 44px 24px; background: var(--surface); border: 1px solid var(--line); border-radius: var(--radius-card); }
.empty-actions { display: flex; justify-content: center; gap: 12px; }
.record-list { display: grid; gap: 18px; }
.record-card { border: 1px solid var(--line); border-radius: var(--radius-card); }
.title-tags { display: flex; gap: 8px; margin-bottom: 10px; }
.card-title { margin: 0 0 10px; color: var(--ink); font-family: var(--font-display); font-size: 20px; letter-spacing: .03em; }
.card-meta { display: flex; flex-wrap: wrap; gap: 18px; color: var(--ink-4); font-size: 13px; }
.my-vote-block { margin-top: 16px; padding: 14px 16px; border-left: 1px solid var(--brand-border); background: var(--panel); }
.block-title { margin-bottom: 8px; color: var(--ink-2); font-size: 13px; font-weight: 600; }
.my-vote-row { display: flex; align-items: center; gap: 12px; }
.vote-time { color: var(--ink-4); font-size: 12px; }
.vote-comment { margin: 10px 0 0; color: var(--ink-2); font-size: 14px; line-height: 1.8; }
.card-footer { display: flex; justify-content: flex-end; margin-top: 16px; }
.pagination { display: flex; justify-content: center; margin-top: 24px; }
@media (max-width: 720px) {
  .page-header { align-items: flex-start; flex-direction: column; }
}
</style>
