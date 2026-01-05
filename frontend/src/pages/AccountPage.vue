<template>
  <div class="account-page">
    <TopBar title="账户管理" />
    
    <div class="account-content">
      <!-- 总资产 -->
      <div class="total-assets">
        <div class="label">总资产</div>
        <div class="amount">¥{{ totalBalance }}</div>
      </div>

      <!-- 账户列表 -->
      <div class="account-list">
        <div 
          v-for="account in accountStore.accounts" 
          :key="account.id"
          class="account-item"
          @click="handleEdit(account)"
        >
          <div class="account-icon" :style="{ background: getAccountColor(account.type) }">
            {{ getAccountIcon(account.type) }}
          </div>
          <div class="account-info">
            <div class="account-name">
              {{ account.name }}
              <span v-if="account.isDefault === 1" class="default-badge">默认</span>
            </div>
            <div class="account-type">{{ getAccountTypeName(account.type) }}</div>
          </div>
          <div class="account-balance">¥{{ account.balance.toFixed(2) }}</div>
        </div>
      </div>

      <!-- 添加按钮 -->
      <button 
        v-if="accountStore.accounts.length < 10"
        class="add-btn" 
        @click="handleAdd"
      >
        <span>+</span>
        <span>添加账户</span>
      </button>
      <div v-else class="limit-tip">
        账户数量已达上限(10个)
      </div>
    </div>

    <TabBar />

    <!-- 账户表单弹窗 -->
    <div v-if="showForm" class="modal-overlay" @click="closeForm">
      <div class="modal-content" @click.stop>
        <h3>{{ editingAccount ? '编辑账户' : '添加账户' }}</h3>
        
        <div class="form-group">
          <label>账户名称</label>
          <input 
            v-model="formData.name"
            type="text"
            placeholder="请输入账户名称"
            maxlength="20"
          />
        </div>

        <div class="form-group">
          <label>账户类型</label>
          <div class="type-grid">
            <div 
              v-for="type in accountTypes" 
              :key="type.value"
              class="type-item"
              :class="{ selected: formData.type === type.value }"
              @click="formData.type = type.value"
            >
              <div class="type-icon" :style="{ background: type.color }">
                {{ type.icon }}
              </div>
              <div class="type-name">{{ type.label }}</div>
            </div>
          </div>
        </div>

        <div class="form-group">
          <label>{{ editingAccount ? '账户余额（¥）' : '初始余额（¥）' }}</label>
          <input 
            v-model.number="formData.balance" 
            type="number"
            step="0.01"
            placeholder="0.00"
          />
        </div>

        <div class="form-group">
          <label class="switch-label">
            <span>设为默认账户</span>
            <input 
              v-model="formData.isDefault" 
              type="checkbox"
              class="switch"
            />
          </label>
        </div>

        <div class="modal-actions">
          <button class="btn-cancel" @click="closeForm">取消</button>
          <button 
            v-if="editingAccount"
            class="btn-delete" 
            @click="handleDelete"
          >
            删除
          </button>
          <button class="btn-save" @click="handleSave">保存</button>
        </div>
      </div>
    </div>

    <!-- 删除确认弹窗 -->
    <div v-if="showDeleteConfirm" class="modal-overlay" @click="cancelDelete">
      <div class="confirm-modal" @click.stop>
        <div class="confirm-icon">⚠️</div>
        <h3>确认删除</h3>
        <p>确定要删除账户"{{ editingAccount?.name }}"吗？</p>
        <p class="confirm-tip">删除后将无法恢复</p>
        <div class="confirm-actions">
          <button class="btn-cancel" @click="cancelDelete">取消</button>
          <button class="btn-confirm-delete" @click="confirmDelete">确认删除</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useAccountStore } from '@/stores/account'
import TopBar from '@/components/TopBar.vue'
import TabBar from '@/components/TabBar.vue'
import { toast } from '@/components/useToast'
import type { Account } from '@/api/account'

const accountStore = useAccountStore()
const showForm = ref(false)
const showDeleteConfirm = ref(false)
const editingAccount = ref<Account | null>(null)

const formData = ref({
  name: '',
  type: 'cash',
  balance: 0,
  isDefault: false
})

const accountTypes = [
  { value: 'cash', label: '现金', icon: '💵', color: '#4ECDC4' },
  { value: 'bank', label: '银行卡', icon: '🏦', color: '#FF6B6B' },
  { value: 'alipay', label: '支付宝', icon: '💰', color: '#1890FF' },
  { value: 'wechat', label: '微信', icon: '💬', color: '#07C160' },
  { value: 'credit', label: '信用卡', icon: '💳', color: '#FFA07A' },
  { value: 'other', label: '其他', icon: '📝', color: '#95A5A6' }
]

const totalBalance = computed(() => {
  return accountStore.accounts
    .reduce((sum, acc) => sum + acc.balance, 0)
    .toFixed(2)
})

const getAccountIcon = (type: string) => {
  return accountTypes.find(t => t.value === type)?.icon || '📝'
}

const getAccountColor = (type: string) => {
  return accountTypes.find(t => t.value === type)?.color || '#95A5A6'
}

const getAccountTypeName = (type: string) => {
  return accountTypes.find(t => t.value === type)?.label || '其他'
}

onMounted(async () => {
  await accountStore.fetchAccounts()
})

const handleAdd = () => {
  editingAccount.value = null
  formData.value = {
    name: '',
    type: 'cash',
    balance: 0,
    isDefault: false
  }
  showForm.value = true
}

const handleEdit = (account: Account) => {
  editingAccount.value = account
  formData.value = {
    name: account.name,
    type: account.type,
    balance: account.balance,
    isDefault: account.isDefault === 1
  }
  showForm.value = true
}

const closeForm = () => {
  showForm.value = false
  editingAccount.value = null
}

const handleSave = async () => {
  if (!formData.value.name.trim()) {
    toast.warning('请输入账户名称')
    return
  }

  if (formData.value.balance < 0) {
    toast.warning('余额不能为负数')
    return
  }

  try {
    const data = {
      ...formData.value,
      isDefault: formData.value.isDefault ? 1 : 0
    }

    if (editingAccount.value) {
      await accountStore.updateAccount(editingAccount.value.id, {
        id: editingAccount.value.id,
        ...data
      })
      toast.success('更新成功')
    } else {
      await accountStore.createAccount(data)
      toast.success('创建成功')
    }
    closeForm()
  } catch (error: any) {
    toast.error(error.message || '操作失败')
  }
}

const handleDelete = () => {
  if (!editingAccount.value) return

  if (editingAccount.value.balance !== 0) {
    toast.warning('账户余额不为0，无法删除')
    return
  }

  showDeleteConfirm.value = true
}

const confirmDelete = async () => {
  if (!editingAccount.value) return
  
  try {
    await accountStore.deleteAccount(editingAccount.value.id)
    toast.success('删除成功')
    showDeleteConfirm.value = false
    closeForm()
  } catch (error: any) {
    toast.error(error.message || '删除失败')
  }
}

const cancelDelete = () => {
  showDeleteConfirm.value = false
}
</script>

<style scoped>
.account-page {
  min-height: 100vh;
  background: #f5f7fa;
  padding-bottom: 70px;
}

.account-content {
  padding: 20px 16px;
}

.total-assets {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 16px;
  padding: 24px;
  margin-bottom: 20px;
  color: white;
  text-align: center;
}

.total-assets .label {
  font-size: 14px;
  opacity: 0.9;
  margin-bottom: 8px;
}

.total-assets .amount {
  font-size: 36px;
  font-weight: bold;
}

.account-list {
  background: white;
  border-radius: 12px;
  overflow: hidden;
  margin-bottom: 20px;
}

.account-item {
  display: flex;
  align-items: center;
  padding: 16px;
  border-bottom: 1px solid #f0f0f0;
  cursor: pointer;
  transition: background 0.2s;
}

.account-item:last-child {
  border-bottom: none;
}

.account-item:active {
  background: #f5f5f5;
}

.account-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  margin-right: 12px;
}

.account-info {
  flex: 1;
}

.account-name {
  font-size: 16px;
  font-weight: 500;
  margin-bottom: 4px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.default-badge {
  font-size: 12px;
  background: #ffd43b;
  color: #333;
  padding: 2px 8px;
  border-radius: 4px;
  font-weight: normal;
}

.account-type {
  font-size: 14px;
  color: #999;
}

.account-balance {
  font-size: 18px;
  font-weight: 600;
  color: #333;
}

.add-btn {
  width: 100%;
  height: 52px;
  background: white;
  border: 2px dashed #d0d0d0;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  font-size: 16px;
  color: #666;
  cursor: pointer;
  transition: all 0.2s;
}

.add-btn:active {
  transform: scale(0.98);
  background: #f5f5f5;
}

.limit-tip {
  text-align: center;
  color: #999;
  font-size: 14px;
  padding: 16px;
  background: white;
  border-radius: 12px;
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

.modal-content {
  background: white;
  border-radius: 16px;
  padding: 24px;
  width: 100%;
  max-width: 500px;
  max-height: 80vh;
  overflow-y: auto;
}

.modal-content h3 {
  margin: 0 0 20px 0;
  font-size: 20px;
  text-align: center;
}

.form-group {
  margin-bottom: 20px;
}

.form-group label {
  display: block;
  margin-bottom: 8px;
  font-size: 14px;
  color: #666;
  font-weight: 500;
}

.form-group input[type="text"],
.form-group input[type="number"] {
  width: 100%;
  padding: 14px 16px;
  border: 2px solid #e8e8e8;
  border-radius: 12px;
  font-size: 16px;
  box-sizing: border-box;
  transition: all 0.3s ease;
  background: #fafafa;
}

.form-group input[type="text"]:focus,
.form-group input[type="number"]:focus {
  outline: none;
  border-color: #667eea;
  background: white;
  box-shadow: 0 0 0 4px rgba(102, 126, 234, 0.1);
  transform: translateY(-1px);
}

.form-group input[type="text"]::placeholder,
.form-group input[type="number"]::placeholder {
  color: #bbb;
}

.input-with-prefix {
  position: relative;
  display: flex;
  align-items: center;
}

.input-with-prefix .prefix {
  position: absolute;
  left: 16px;
  font-size: 16px;
  color: #666;
  font-weight: 500;
  z-index: 1;
  pointer-events: none;
}

.input-with-prefix .money-input {
  width: 100%;
  padding: 14px 16px 14px 38px;
  border: 2px solid #e8e8e8;
  border-radius: 12px;
  font-size: 16px;
  box-sizing: border-box;
  transition: all 0.3s ease;
  background: #fafafa;
}

.input-with-prefix .money-input:focus {
  outline: none;
  border-color: #667eea;
  background: white;
  box-shadow: 0 0 0 4px rgba(102, 126, 234, 0.1);
  transform: translateY(-1px);
}

.input-with-prefix .money-input::placeholder {
  color: #bbb;
}

.type-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 12px;
}

.type-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  padding: 12px;
  border: 2px solid #e0e0e0;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s;
}

.type-item.selected {
  border-color: #667eea;
  background: #f0f4ff;
}

.type-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
}

.type-name {
  font-size: 14px;
  color: #333;
}

.switch-label {
  display: flex;
  justify-content: space-between;
  align-items: center;
  cursor: pointer;
}

.switch {
  width: 48px;
  height: 28px;
  -webkit-appearance: none;
  appearance: none;
  background: #ccc;
  border-radius: 14px;
  position: relative;
  cursor: pointer;
  transition: background 0.3s;
}

.switch:checked {
  background: #667eea;
}

.switch::before {
  content: '';
  position: absolute;
  width: 24px;
  height: 24px;
  border-radius: 50%;
  background: white;
  top: 2px;
  left: 2px;
  transition: left 0.3s;
}

.switch:checked::before {
  left: 22px;
}

.modal-actions {
  display: flex;
  gap: 12px;
  margin-top: 24px;
}

.modal-actions button {
  flex: 1;
  padding: 12px;
  border: none;
  border-radius: 8px;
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

.modal-actions button:active {
  opacity: 0.8;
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
  color: #333;
}

.confirm-modal p {
  margin: 0 0 8px 0;
  font-size: 15px;
  color: #666;
  line-height: 1.5;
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
  transition: opacity 0.2s;
}

.btn-confirm-delete {
  background: #ff4d4f;
  color: white;
}

.confirm-actions button:active {
  opacity: 0.8;
}
</style>
