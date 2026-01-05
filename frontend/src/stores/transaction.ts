import { ref } from 'vue'
import { defineStore } from 'pinia'
import type { Transaction } from '@/api/transaction'
import * as transactionApi from '@/api/transaction'

export const useTransactionStore = defineStore('transaction', () => {
  const transactions = ref<Transaction[]>([])
  const loading = ref(false)

  // 获取交易列表
  const fetchTransactions = async (params?: {
    type?: string
    startDate?: string
    endDate?: string
    keyword?: string
  }) => {
    loading.value = true
    try {
      const response = await transactionApi.getTransactionList(params)
      transactions.value = response.data
      return response.data
    } finally {
      loading.value = false
    }
  }

  // 创建交易
  const createTransaction = async (data: transactionApi.TransactionCreateRequest) => {
    const response = await transactionApi.createTransaction(data)
    const newTransaction = response.data
    transactions.value.unshift(newTransaction)
    return newTransaction
  }

  // 更新交易
  const updateTransaction = async (id: number, data: transactionApi.TransactionUpdateRequest) => {
    const response = await transactionApi.updateTransaction(id, data)
    const updated = response.data
    const index = transactions.value.findIndex(t => t.id === id)
    if (index !== -1) {
      transactions.value[index] = updated
    }
    return updated
  }

  // 删除交易
  const deleteTransaction = async (id: number) => {
    await transactionApi.deleteTransaction(id)
    const index = transactions.value.findIndex(t => t.id === id)
    if (index !== -1) {
      transactions.value.splice(index, 1)
    }
  }

  return {
    transactions,
    loading,
    fetchTransactions,
    createTransaction,
    updateTransaction,
    deleteTransaction
  }
})
