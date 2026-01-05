<template>
  <div class="statistics-page">
    <TopBar title="统计分析" />
    
    <div class="statistics-content">
      <!-- 周期选择器 -->
      <div class="period-selector">
        <button 
          v-for="period in periods" 
          :key="period.value"
          :class="['period-btn', { active: selectedPeriod === period.value }]"
          @click="selectPeriod(period.value)"
        >
          {{ period.label }}
        </button>
      </div>

      <!-- 自定义日期选择 -->
      <div v-if="selectedPeriod === 'custom'" class="date-picker-section">
        <div class="date-picker-row">
          <label>开始日期：</label>
          <input 
            v-model="customStartDate" 
            type="date" 
            class="date-input"
            @change="loadData"
          />
        </div>
        <div class="date-picker-row">
          <label>结束日期：</label>
          <input 
            v-model="customEndDate" 
            type="date" 
            class="date-input"
            @change="loadData"
          />
        </div>
      </div>

      <!-- 统计概览卡片 -->
      <div class="summary-card">
        <div class="summary-top">
          <div class="summary-item">
            <div class="label">总支出</div>
            <div class="amount">¥{{ overview.totalExpense.toFixed(2) }}</div>
          </div>
          <div class="summary-item">
            <div class="label">总收入</div>
            <div class="amount">¥{{ overview.totalIncome.toFixed(2) }}</div>
          </div>
        </div>
        <div class="summary-bottom">
          <div class="label">结余</div>
          <div class="balance-amount">¥{{ overview.balance.toFixed(2) }}</div>
        </div>
      </div>

      <!-- 趋势图表 -->
      <div class="chart-card">
        <div class="card-title">收支趋势</div>
        <div class="trend-chart">
          <div v-if="trendData.length === 0" class="empty-chart">暂无数据</div>
          <div v-else class="bar-chart">
            <div v-for="(item, index) in displayTrendData" :key="index" class="bar-group">
              <div class="bars">
                <div 
                  class="bar income-bar" 
                  :style="{ height: getBarHeight(item.income) + 'px' }"
                  :title="`收入: ¥${item.income.toFixed(2)}`"
                ></div>
                <div 
                  class="bar expense-bar" 
                  :style="{ height: getBarHeight(item.expense) + 'px' }"
                  :title="`支出: ¥${item.expense.toFixed(2)}`"
                ></div>
              </div>
              <div class="bar-label">{{ formatDateLabel(item.date) }}</div>
            </div>
          </div>
        </div>
        <div class="legend">
          <span class="legend-item"><span class="dot income-dot"></span>收入</span>
          <span class="legend-item"><span class="dot expense-dot"></span>支出</span>
        </div>
      </div>

      <!-- 分类排行 -->
      <div class="ranking-card">
        <div class="ranking-header">
          <div class="card-title">分类排行 TOP 10</div>
          <div class="ranking-type-selector">
            <button 
              :class="['type-btn', { active: rankingType === 'income' }]"
              @click="switchRankingType('income')"
            >
              收入
            </button>
            <button 
              :class="['type-btn', { active: rankingType === 'expense' }]"
              @click="switchRankingType('expense')"
            >
              支出
            </button>
          </div>
        </div>
        <div v-if="categoryStats.length === 0" class="empty">暂无数据</div>
        <div v-else class="ranking-list">
          <div 
            v-for="(item, index) in categoryStats" 
            :key="item.categoryId" 
            class="ranking-item"
            @click="handleCategoryClick(item.categoryId)"
          >
            <div class="ranking-index" :class="'rank-' + (index + 1)">{{ index + 1 }}</div>
            <div class="ranking-icon" :style="{ background: item.categoryColor }">
              {{ item.categoryIcon }}
            </div>
            <div class="ranking-info">
              <div class="ranking-name">{{ item.categoryName }}</div>
              <div class="ranking-count">{{ item.count }}笔</div>
            </div>
            <div class="ranking-right">
              <div class="ranking-amount">¥{{ item.amount.toFixed(2) }}</div>
              <div class="ranking-percent">{{ item.percentage.toFixed(1) }}%</div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <TabBar />
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import TopBar from '@/components/TopBar.vue'
import TabBar from '@/components/TabBar.vue'
import * as statisticsApi from '@/api/statistics'
import type { StatisticsOverview, CategoryStatistics, TrendData } from '@/api/statistics'
import { useRouter } from 'vue-router'

const router = useRouter()

const periods = [
  { label: '周', value: 'week' },
  { label: '月', value: 'month' },
  { label: '年', value: 'year' },
  { label: '自定义', value: 'custom' }
]

const selectedPeriod = ref('month')
const customStartDate = ref('')
const customEndDate = ref('')
const rankingType = ref<'income' | 'expense'>('expense')

const overview = ref<StatisticsOverview>({
  totalIncome: 0,
  totalExpense: 0,
  balance: 0,
  transactionCount: 0
})

const trendData = ref<TrendData[]>([])
const categoryStats = ref<CategoryStatistics[]>([])

// 计算日期范围
const dateRange = computed(() => {
  // 如果是自定义模式，使用用户选择的日期
  if (selectedPeriod.value === 'custom') {
    if (customStartDate.value && customEndDate.value) {
      return {
        startDate: customStartDate.value,
        endDate: customEndDate.value
      }
    }
    // 如果还没选择日期，默认返回本月
    const now = new Date()
    const startDate = new Date(now.getFullYear(), now.getMonth(), 1)
    return {
      startDate: startDate.toISOString().split('T')[0],
      endDate: now.toISOString().split('T')[0]
    }
  }
  
  const now = new Date()
  let startDate: Date
  // endDate设置为今天
  const endDate = now.toISOString().split('T')[0]
  
  if (selectedPeriod.value === 'week') {
    // 本周：从本周一到今天
    const dayOfWeek = now.getDay() // 0是周日，1是周一
    const daysFromMonday = dayOfWeek === 0 ? 6 : dayOfWeek - 1 // 周日算作距离周一6天
    startDate = new Date(now.getTime() - daysFromMonday * 24 * 60 * 60 * 1000)
  } else if (selectedPeriod.value === 'month') {
    // 本月：从本月1号到今天
    startDate = new Date(now.getFullYear(), now.getMonth(), 1)
  } else {
    // 本年：从本年1月1号到今天
    startDate = new Date(now.getFullYear(), 0, 1)
  }
  
  return {
    startDate: startDate.toISOString().split('T')[0],
    endDate: endDate
  }
})

// 显示的趋势数据（最多显示10个数据点）
const displayTrendData = computed(() => {
  if (trendData.value.length <= 10) {
    return trendData.value
  }
  
  // 如果数据太多，取样显示
  const step = Math.ceil(trendData.value.length / 10)
  return trendData.value.filter((_, index) => index % step === 0).slice(0, 10)
})

// 计算柱状图高度
const getBarHeight = (amount: number) => {
  const maxAmount = Math.max(
    ...trendData.value.map(d => Math.max(d.income, d.expense)),
    1
  )
  return (amount / maxAmount) * 120
}

// 格式化日期标签
const formatDateLabel = (dateStr: string) => {
  if (dateStr.includes('W')) {
    return dateStr.split('-')[1] // 周
  }
  const parts = dateStr.split('-')
  if (parts.length === 2) {
    return parts[1] + '月' // 月
  }
  return parts[2] // 日
}

const selectPeriod = (period: string) => {
  selectedPeriod.value = period
  
  // 如果选择自定义，初始化为当月日期范围
  if (period === 'custom') {
    const now = new Date()
    const startDate = new Date(now.getFullYear(), now.getMonth(), 1)
    const endDate = new Date(now.getFullYear(), now.getMonth(), now.getDate())
    customStartDate.value = startDate.toISOString().split('T')[0]
    customEndDate.value = endDate.toISOString().split('T')[0]
  }
  
  loadData()
}

const switchRankingType = (type: 'income' | 'expense') => {
  rankingType.value = type
  loadData()
}

const handleCategoryClick = (categoryId: number) => {
  // 跳转到交易列表页面，并筛选该分类
  router.push({
    path: '/',
    query: {
      categoryId: categoryId.toString(),
      type: rankingType.value
    }
  })
}

const loadData = async () => {
  const { startDate, endDate } = dateRange.value
  
  try {
    // 加载概览数据
    const overviewRes = await statisticsApi.getStatisticsOverview({
      startDate,
      endDate
    })
    overview.value = overviewRes.data
    
    // 加载趋势数据
    const trendRes = await statisticsApi.getTrendData({
      startDate,
      endDate,
      periodType: selectedPeriod.value === 'year' ? 'month' : 'day'
    })
    trendData.value = trendRes.data
    
    // 加载分类统计
    const categoryRes = await statisticsApi.getCategoryStatistics({
      startDate,
      endDate,
      type: rankingType.value,
      limit: 10
    })
    categoryStats.value = categoryRes.data
  } catch (error) {
    console.error('加载统计数据失败:', error)
  }
}

onMounted(() => {
  loadData()
})
</script>

<style lang="scss" scoped>
.statistics-page {
  min-height: 100vh;
  background: #f5f7fa;
  padding-bottom: 70px;
}

.statistics-content {
  padding: 16px;
}

.period-selector {
  background: white;
  border-radius: 12px;
  padding: 8px;
  margin-bottom: 16px;
  display: flex;
  gap: 8px;
}

.period-btn {
  flex: 1;
  padding: 8px;
  border: none;
  background: transparent;
  border-radius: 8px;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.2s;
}

.period-btn.active {
  background: #3B82F6;
  color: white;
}

.date-picker-section {
  background: white;
  border-radius: 12px;
  padding: 16px;
  margin-bottom: 16px;
}

.date-picker-row {
  display: flex;
  align-items: center;
  margin-bottom: 12px;
}

.date-picker-row:last-child {
  margin-bottom: 0;
}

.date-picker-row label {
  font-size: 14px;
  color: #666;
  min-width: 80px;
}

.date-input {
  flex: 1;
  padding: 10px 12px;
  border: 2px solid #e8e8e8;
  border-radius: 8px;
  font-size: 14px;
  transition: all 0.3s ease;
}

.date-input:focus {
  outline: none;
  border-color: #3B82F6;
  box-shadow: 0 0 0 4px rgba(59, 130, 246, 0.1);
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

.chart-card,
.ranking-card {
  background: white;
  border-radius: 12px;
  padding: 20px;
  margin-bottom: 16px;
}

.card-title {
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 16px;
  color: #333;
}

.trend-chart {
  height: 150px;
  margin-bottom: 12px;
}

.empty-chart,
.empty {
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #999;
}

.bar-chart {
  height: 100%;
  display: flex;
  align-items: flex-end;
  justify-content: space-around;
  gap: 4px;
}

.bar-group {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
}

.bars {
  width: 100%;
  display: flex;
  gap: 2px;
  justify-content: center;
  align-items: flex-end;
  flex: 1;
}

.bar {
  width: 8px;
  border-radius: 4px 4px 0 0;
  transition: all 0.3s;
}

.income-bar {
  background: #FA5151;
}

.expense-bar {
  background: #3B82F6;
}

.bar-label {
  font-size: 10px;
  color: #999;
  margin-top: 8px;
}

.legend {
  display: flex;
  justify-content: center;
  gap: 20px;
  font-size: 12px;
  color: #666;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 6px;
}

.dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
}

.income-dot {
  background: #FA5151;
}

.expense-dot {
  background: #3B82F6;
}

.ranking-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.ranking-type-selector {
  display: flex;
  gap: 8px;
}

.type-btn {
  padding: 6px 16px;
  border: 1px solid #e5e5e5;
  border-radius: 20px;
  background: white;
  color: #666;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.3s;
}

.type-btn.active {
  background: #3B82F6;
  color: white;
  border-color: #3B82F6;
}

.type-btn:hover {
  border-color: #3B82F6;
}

.ranking-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.ranking-item {
  display: flex;
  align-items: center;
  gap: 12px;
  cursor: pointer;
  padding: 8px;
  margin: 0 -8px;
  border-radius: 8px;
  transition: background-color 0.3s;
}

.ranking-item:hover {
  background-color: #f5f7fa;
}

.ranking-index {
  width: 24px;
  height: 24px;
  border-radius: 50%;
  background: #f0f0f0;
  color: #666;
  font-size: 12px;
  font-weight: bold;
  display: flex;
  align-items: center;
  justify-content: center;
}

.ranking-index.rank-1 {
  background: #FFD700;
  color: white;
}

.ranking-index.rank-2 {
  background: #C0C0C0;
  color: white;
}

.ranking-index.rank-3 {
  background: #CD7F32;
  color: white;
}

.ranking-icon {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
}

.ranking-info {
  flex: 1;
}

.ranking-name {
  font-size: 14px;
  color: #333;
  margin-bottom: 2px;
}

.ranking-count {
  font-size: 12px;
  color: #999;
}

.ranking-right {
  text-align: right;
}

.ranking-amount {
  font-size: 16px;
  font-weight: 600;
  color: #333;
  margin-bottom: 2px;
}

.ranking-percent {
  font-size: 12px;
  color: #999;
}
</style>
