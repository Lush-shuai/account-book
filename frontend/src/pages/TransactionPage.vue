<template>
  <div class="transaction-page">
    <TopBar :title="isEdit ? '编辑记账' : '记一笔'" />
    
    <div class="transaction-content">
      <!-- 类型切换 -->
      <div class="type-tabs">
        <button 
          v-for="type in types" 
          :key="type.value"
          :class="['type-tab', { active: formData.type === type.value }]"
          @click="formData.type = type.value"
        >
          {{ type.label }}
        </button>
      </div>

      <!-- 金额输入 -->
      <div class="amount-section">
        <div class="amount-label">金额（¥）</div>
        <input 
          v-model.number="formData.amount"
          type="number"
          step="0.01"
          placeholder="0.00"
          class="amount-input"
        />
      </div>

      <!-- 分类选择 -->
      <div v-if="formData.type !== 'transfer'" class="form-section">
        <div class="section-label">选择分类</div>
        <div class="category-grid">
          <div 
            v-for="category in filteredCategories" 
            :key="category.id"
            :class="['category-item', { selected: formData.categoryId === category.id }]"
            @click="formData.categoryId = category.id"
          >
            <div class="category-icon" :style="{ background: category.color }">
              {{ category.icon }}
            </div>
            <div class="category-name">{{ category.name }}</div>
          </div>
        </div>
      </div>

      <!-- 账户选择 -->
      <div class="form-section">
        <div class="section-label">{{ formData.type === 'transfer' ? '转出账户' : '选择账户' }}</div>
        <select v-model="formData.accountId" class="account-select">
          <option :value="null">请选择账户</option>
          <option v-for="account in accountStore.accounts" :key="account.id" :value="account.id">
            {{ account.name }} (¥{{ account.balance.toFixed(2) }})
          </option>
        </select>
      </div>

      <!-- 转入账户 -->
      <div v-if="formData.type === 'transfer'" class="form-section">
        <div class="section-label">转入账户</div>
        <select v-model="formData.toAccountId" class="account-select">
          <option :value="null">请选择账户</option>
          <option 
            v-for="account in accountStore.accounts" 
            :key="account.id" 
            :value="account.id"
            :disabled="account.id === formData.accountId"
          >
            {{ account.name }} (¥{{ account.balance.toFixed(2) }})
          </option>
        </select>
      </div>

      <!-- 日期选择 -->
      <div class="form-section">
        <div class="section-label">交易日期</div>
        <input 
          v-model="formData.transactionDate"
          type="date"
          class="date-input"
        />
      </div>

      <!-- 备注 -->
      <div class="form-section">
        <div class="section-label">备注（选填）</div>
        <input 
          v-model="formData.remark"
          type="text"
          placeholder="添加备注"
          class="remark-input"
        />
      </div>

      <!-- 操作按钮 -->
      <div class="actions">
        <button class="btn-cancel" @click="router.back()">取消</button>
        <button v-if="isEdit" class="btn-delete" @click="handleDelete">删除</button>
        <button class="btn-save" @click="handleSave">保存</button>
      </div>
    </div>

    <!-- 删除确认弹窗 -->
    <div v-if="showDeleteConfirm" class="modal-overlay" @click="showDeleteConfirm = false">
      <div class="confirm-modal" @click.stop>
        <div class="confirm-icon">⚠️</div>
        <h3>确认删除</h3>
        <p>确定要删除这条交易记录吗?</p>
        <p class="confirm-tip">删除后将无法恢复</p>
        <div class="confirm-actions">
          <button class="btn-cancel" @click="showDeleteConfirm = false">取消</button>
          <button class="btn-confirm-delete" @click="confirmDelete">确认删除</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useTransactionStore } from '@/stores/transaction'
import { useCategoryStore } from '@/stores/category'
import { useAccountStore } from '@/stores/account'
import TopBar from '@/components/TopBar.vue'
import { toast } from '@/components/useToast'

const router = useRouter()
const route = useRoute()
const transactionStore = useTransactionStore()
const categoryStore = useCategoryStore()
const accountStore = useAccountStore()

const isEdit = computed(() => !!route.params.id)
const showDeleteConfirm = ref(false)

const types = [
  { label: '支出', value: 'expense' },
  { label: '收入', value: 'income' },
  { label: '转账', value: 'transfer' }
]

const formData = ref({
  type: 'expense',
  categoryId: null as number | null,
  accountId: null as number | null,
  toAccountId: null as number | null,
  amount: 0,
  remark: '',
  transactionDate: new Date().toISOString().split('T')[0]
})

const filteredCategories = computed(() => {
  const type = formData.value.type === 'expense' ? 1 : 2
  return categoryStore.getCategoriesByType(type)
})

onMounted(async () => {
  await Promise.all([
    categoryStore.fetchCategories(),
    accountStore.fetchAccounts()
  ])

  if (isEdit.value) {
    const id = parseInt(route.params.id as string)
    try {
      const transaction = await transactionStore.fetchTransactions()
      const found = transactionStore.transactions.find(t => t.id === id)
      if (found) {
        formData.value = {
          type: found.type,
          categoryId: found.categoryId || null,
          accountId: found.accountId,
          toAccountId: found.toAccountId || null,
          amount: found.amount,
          remark: found.remark || '',
          transactionDate: found.transactionDate
        }
      }
    } catch (error) {
      toast.error('加载失败')
    }
  }
})

const handleSave = async () => {
  if (!formData.value.amount || formData.value.amount <= 0) {
    toast.warning('请输入有效金额')
    return
  }

  if (!formData.value.accountId) {
    toast.warning('请选择账户')
    return
  }

  if (formData.value.type !== 'transfer' && !formData.value.categoryId) {
    toast.warning('请选择分类')
    return
  }

  if (formData.value.type === 'transfer' && !formData.value.toAccountId) {
    toast.warning('请选择转入账户')
    return
  }

  try {
    if (isEdit.value) {
      await transactionStore.updateTransaction(parseInt(route.params.id as string), {
        id: parseInt(route.params.id as string),
        ...formData.value,
        categoryId: formData.value.categoryId || undefined,
        toAccountId: formData.value.toAccountId || undefined
      })
      toast.success('更新成功')
    } else {
      await transactionStore.createTransaction({
        ...formData.value,
        categoryId: formData.value.categoryId || undefined,
        toAccountId: formData.value.toAccountId || undefined
      })
      toast.success('记账成功')
    }
    router.back()
  } catch (error: any) {
    toast.error(error.message || '操作失败')
  }
}

const handleDelete = () => {
  showDeleteConfirm.value = true
}

const confirmDelete = async () => {
  try {
    await transactionStore.deleteTransaction(parseInt(route.params.id as string))
    toast.success('删除成功')
    showDeleteConfirm.value = false
    router.back()
  } catch (error: any) {
    toast.error(error.message || '删除失败')
  }
}
</script>

<style scoped>
.transaction-page {
  min-height: 100vh;
  background: #f5f7fa;
}

.transaction-content {
  padding: 16px;
}

.type-tabs {
  display: flex;
  gap: 12px;
  margin-bottom: 24px;
}

.type-tab {
  flex: 1;
  padding: 12px;
  border: 2px solid #e0e0e0;
  background: white;
  border-radius: 12px;
  font-size: 16px;
  cursor: pointer;
  transition: all 0.2s;
}

.type-tab.active {
  background: #667eea;
  color: white;
  border-color: #667eea;
}

.amount-section {
  background: white;
  border-radius: 12px;
  padding: 24px;
  margin-bottom: 16px;
  text-align: center;
}

.amount-label {
  font-size: 14px;
  color: #666;
  margin-bottom: 12px;
}

.amount-input {
  width: 100%;
  font-size: 48px;
  font-weight: 600;
  border: none;
  text-align: center;
  color: #333;
}

.amount-input:focus {
  outline: none;
}

.form-section {
  background: white;
  border-radius: 12px;
  padding: 16px;
  margin-bottom: 16px;
}

.section-label {
  font-size: 14px;
  color: #666;
  margin-bottom: 12px;
  font-weight: 500;
}

.category-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 12px;
}

.category-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 12px 8px;
  border: 2px solid #f0f0f0;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.2s;
}

.category-item.selected {
  border-color: #667eea;
  background: #f0f4ff;
}

.category-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  margin-bottom: 8px;
}

.category-name {
  font-size: 12px;
  text-align: center;
}

.account-select,
.date-input,
.remark-input {
  width: 100%;
  padding: 14px 16px;
  border: 2px solid #e8e8e8;
  border-radius: 12px;
  font-size: 16px;
  box-sizing: border-box;
  transition: all 0.3s ease;
  background: #fafafa;
}

.account-select:focus,
.date-input:focus,
.remark-input:focus {
  outline: none;
  border-color: #667eea;
  background: white;
  box-shadow: 0 0 0 4px rgba(102, 126, 234, 0.1);
}

.actions {
  display: flex;
  gap: 12px;
  margin-top: 24px;
}

.actions button {
  flex: 1;
  padding: 14px;
  border: none;
  border-radius: 12px;
  font-size: 16px;
  cursor: pointer;
  transition: opacity 0.2s;
}

.btn-cancel {
  background: #f0f0f0;
  color: #333;
}

.btn-delete {
  background: #ff4d4f;
  color: white;
}

.btn-save {
  background: #667eea;
  color: white;
}

.actions button:active {
  opacity: 0.8;
}

.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
  padding: 20px;
}

.confirm-modal {
  background: white;
  border-radius: 16px;
  padding: 32px 24px 24px;
  width: 100%;
  max-width: 360px;
  text-align: center;
}

.confirm-icon {
  font-size: 48px;
  margin-bottom: 16px;
}

.confirm-modal h3 {
  margin: 0 0 12px 0;
  font-size: 20px;
}

.confirm-modal p {
  margin: 0 0 8px 0;
  font-size: 15px;
  color: #666;
}

.confirm-tip {
  font-size: 13px;
  color: #999;
}

.confirm-actions {
  display: flex;
  gap: 12px;
  margin-top: 24px;
}

.confirm-actions button {
  flex: 1;
  padding: 12px;
  border: none;
  border-radius: 8px;
  font-size: 16px;
  cursor: pointer;
}

.btn-confirm-delete {
  background: #ff4d4f;
  color: white;
}
</style>
