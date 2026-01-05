<template>
  <div class="home-page">
    <TopBar title="记账" :show-user="true" />
    
    <div class="home-content">
      <!-- 月份和筛选 -->
      <div class="header-section">
        <div class="month-selector">
          <button @click="previousMonth" class="month-btn">‹</button>
          <span class="current-month">{{ currentMonth }}</span>
          <button @click="nextMonth" class="month-btn">›</button>
        </div>
        <div class="filter-tabs">
          <button 
            v-for="tab in filterTabs" 
            :key="tab.value"
            :class="['filter-tab', { active: filterType === tab.value }]"
            @click="filterType = tab.value; loadTransactions()"
          >
            {{ tab.label }}
          </button>
        </div>
      </div>

      <!-- 统计卡片 -->
      <div class="summary-card">
        <!-- 全部：显示收入、支出、结余 -->
        <template v-if="filterType === ''">
          <div class="summary-top">
            <div class="summary-item">
              <div class="label">收入</div>
              <div class="amount">¥{{ totalIncome }}</div>
            </div>
            <div class="summary-item">
              <div class="label">支出</div>
              <div class="amount">¥{{ totalExpense }}</div>
            </div>
          </div>
          <div class="summary-bottom">
            <div class="label">结余</div>
            <div class="balance-amount">¥{{ balance }}</div>
          </div>
        </template>

        <!-- 收入：仅显示总收入 -->
        <template v-else-if="filterType === 'income'">
          <div class="summary-single">
            <div class="label">总收入</div>
            <div class="balance-amount">¥{{ totalIncome }}</div>
          </div>
        </template>

        <!-- 支出：仅显示总支出 -->
        <template v-else-if="filterType === 'expense'">
          <div class="summary-single">
            <div class="label">总支出</div>
            <div class="balance-amount">¥{{ totalExpense }}</div>
          </div>
        </template>
      </div>

      <!-- 交易列表 -->
      <div class="transaction-list">
        <div v-if="transactionStore.loading" class="loading">加载中...</div>
        <div v-else-if="groupedTransactions.length === 0" class="empty">
          暂无记录
        </div>
        <div v-else>
          <div v-for="group in groupedTransactions" :key="group.date" class="date-group">
            <div class="date-header">
              <span>{{ formatDate(group.date) }}</span>
              <span class="daily-total">
                支出 ¥{{ group.totalExpense }} 收入 ¥{{ group.totalIncome }}
              </span>
            </div>
            <div 
              v-for="transaction in group.transactions" 
              :key="transaction.id"
              class="transaction-item"
              @click="handleEdit(transaction)"
            >
              <div class="transaction-icon" :style="{ background: transaction.categoryColor }">
                {{ transaction.categoryIcon }}
              </div>
              <div class="transaction-info">
                <div class="transaction-category">{{ transaction.categoryName || '转账' }}</div>
                <div class="transaction-detail">
                  {{ transaction.accountName }}
                  <span v-if="transaction.remark"> · {{ transaction.remark }}</span>
                </div>
              </div>
              <div class="transaction-amount" :class="transaction.type">
                {{ transaction.type === 'expense' ? '-' : '+' }}¥{{ transaction.amount.toFixed(2) }}
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 添加记账按钮 -->
      <button class="add-btn" @click="router.push('/transaction/add')">
        <span class="add-icon">+</span>
        <span>记一笔</span>
      </button>
    </div>

    <TabBar />
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useTransactionStore } from '@/stores/transaction'
import { useUserStore } from '@/stores/user'
import TopBar from '@/components/TopBar.vue'
import TabBar from '@/components/TabBar.vue'
import type { Transaction } from '@/api/transaction'

const router = useRouter()
const userStore = useUserStore()
const transactionStore = useTransactionStore()

const currentDate = ref(new Date())
const filterType = ref<string>('') // '', 'income', 'expense'
const selectedCategoryId = ref<number | null>(null)

const filterTabs = [
  { label: '全部', value: '' },
  { label: '收入', value: 'income' },
  { label: '支出', value: 'expense' }
]

const currentMonth = computed(() => {
  const year = currentDate.value.getFullYear()
  const month = currentDate.value.getMonth() + 1
  return `${year}年${month}月`
})

// 计算月初和月末
const monthRange = computed(() => {
  const year = currentDate.value.getFullYear()
  const month = currentDate.value.getMonth()
  const startDate = new Date(year, month, 1)
  const endDate = new Date(year, month + 1, 0)
  return {
    startDate: startDate.toISOString().split('T')[0],
    endDate: endDate.toISOString().split('T')[0]
  }
})

// 按日期分组交易
interface TransactionGroup {
  date: string
  transactions: Transaction[]
  totalIncome: string
  totalExpense: string
}

const groupedTransactions = computed<TransactionGroup[]>(() => {
  const groups: { [key: string]: Transaction[] } = {}
  
  transactionStore.transactions.forEach(t => {
    const date = t.transactionDate
    if (!groups[date]) {
      groups[date] = []
    }
    groups[date].push(t)
  })
  
  return Object.keys(groups).sort((a, b) => b.localeCompare(a)).map(date => {
    const transactions = groups[date]
    const totalIncome = transactions
      .filter(t => t.type === 'income')
      .reduce((sum, t) => sum + t.amount, 0)
      .toFixed(2)
    const totalExpense = transactions
      .filter(t => t.type === 'expense')
      .reduce((sum, t) => sum + t.amount, 0)
      .toFixed(2)
    
    return { date, transactions, totalIncome, totalExpense }
  })
})

// 统计
const totalIncome = computed(() => {
  return transactionStore.transactions
    .filter(t => t.type === 'income')
    .reduce((sum, t) => sum + t.amount, 0)
    .toFixed(2)
})

const totalExpense = computed(() => {
  return transactionStore.transactions
    .filter(t => t.type === 'expense')
    .reduce((sum, t) => sum + t.amount, 0)
    .toFixed(2)
})

const balance = computed(() => {
  return (parseFloat(totalIncome.value) - parseFloat(totalExpense.value)).toFixed(2)
})

const previousMonth = () => {
  currentDate.value = new Date(currentDate.value.getFullYear(), currentDate.value.getMonth() - 1)
  loadTransactions()
}

const nextMonth = () => {
  const now = new Date()
  const next = new Date(currentDate.value.getFullYear(), currentDate.value.getMonth() + 1)
  if (next <= now) {
    currentDate.value = next
    loadTransactions()
  }
}

const loadTransactions = async () => {
  const params: any = {
    startDate: monthRange.value.startDate,
    endDate: monthRange.value.endDate
  }
  
  // 只有选择了收入或支出时才传递type参数
  if (filterType.value) {
    params.type = filterType.value
  }
  
  // 如果有分类筛选，添加categoryId参数
  if (selectedCategoryId.value) {
    params.categoryId = selectedCategoryId.value
  }
  
  await transactionStore.fetchTransactions(params)
}

const formatDate = (dateStr: string) => {
  const date = new Date(dateStr)
  const month = date.getMonth() + 1
  const day = date.getDate()
  const weekDays = ['日', '一', '二', '三', '四', '五', '六']
  const weekDay = weekDays[date.getDay()]
  return `${month}月${day}日 周${weekDay}`
}

const handleEdit = (transaction: Transaction) => {
  router.push(`/transaction/edit/${transaction.id}`)
}

const initFiltersFromRoute = () => {
  const route = router.currentRoute.value
  if (route.query.categoryId) {
    selectedCategoryId.value = parseInt(route.query.categoryId as string)
  }
  if (route.query.type) {
    filterType.value = route.query.type as string
  }
}

onMounted(() => {
  userStore.initFromStorage()
  initFiltersFromRoute()
  loadTransactions()
})
</script>

<style lang="scss" scoped>
.home-page {
  min-height: 100vh;
  background: #f5f7fa;
  padding-bottom: 70px;
}

.home-content {
  padding: 16px;
}

.header-section {
  background: white;
  border-radius: 12px;
  padding: 16px;
  margin-bottom: 16px;
}

.month-selector {
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 16px;
}

.month-btn {
  width: 32px;
  height: 32px;
  border: none;
  background: transparent;
  font-size: 20px;
  cursor: pointer;
  color: #666;
  transition: color 0.2s;
}

.month-btn:hover {
  color: #3B82F6;
}

.current-month {
  margin: 0 10px;
  font-size: 16px;
  font-weight: 500;
}

.filter-tabs {
  display: flex;
  gap: 8px;
}

.filter-tab {
  flex: 1;
  padding: 8px;
  border: 1px solid #e0e0e0;
  background: white;
  border-radius: 8px;
  font-size: 14px;
  cursor: pointer;
}

.filter-tab.active {
  background: #667eea;
  color: white;
  border-color: #667eea;
}

.summary-card {
  background: linear-gradient(135deg, #3B82F6 0%, #2563EB 100%);
  border-radius: 12px;
  padding: 30px 20px;
  margin-bottom: 16px;
  color: white;
}

.summary-top {
  display: flex;
  justify-content: space-between;
  margin-bottom: 20px;
}

.summary-item {
  text-align: center;
  flex: 1;
}

.summary-item .label {
  font-size: 12px;
  opacity: 0.8;
  margin-bottom: 5px;
}

.summary-item .amount {
  font-size: 20px;
  font-weight: bold;
}

.summary-bottom {
  text-align: center;
  margin-top: 10px;
}

.summary-bottom .label {
  font-size: 12px;
  opacity: 0.8;
  margin-bottom: 5px;
}

.balance-amount {
  font-size: 32px;
  font-weight: bold;
}

.summary-single {
  text-align: center;
  padding: 20px 0;
}

.summary-single .label {
  font-size: 12px;
  opacity: 0.8;
  margin-bottom: 10px;
}

.summary-single .balance-amount {
  font-size: 40px;
  font-weight: bold;
}

.transaction-list {
  margin-bottom: 80px;
}

.loading,
.empty {
  text-align: center;
  padding: 40px;
  color: #999;
}

.date-group {
  margin-bottom: 16px;
}

.date-header {
  display: flex;
  justify-content: space-between;
  padding: 8px 0;
  font-size: 14px;
  color: #666;
}

.daily-total {
  font-size: 12px;
}

.transaction-item {
  background: white;
  border-radius: 12px;
  padding: 16px;
  margin-bottom: 8px;
  display: flex;
  align-items: center;
  cursor: pointer;
}

.transaction-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  margin-right: 12px;
}

.transaction-info {
  flex: 1;
}

.transaction-category {
  font-size: 16px;
  font-weight: 500;
  margin-bottom: 4px;
}

.transaction-detail {
  font-size: 14px;
  color: #999;
}

.transaction-amount {
  font-size: 18px;
  font-weight: 600;
}

.transaction-amount.income {
  color: #FA5151;
}

.transaction-amount.expense {
  color: #333;
}

.add-btn {
  position: fixed;
  bottom: 90px;
  right: 20px;
  width: 64px;
  height: 64px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  border-radius: 50%;
  color: white;
  font-size: 14px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.4);
}

.add-icon {
  font-size: 24px;
  margin-bottom: 2px;
}
</style>
