<template>
  <div class="category-page">
    <TopBar title="分类管理" />
    
    <div class="category-content">
      <!-- 类型切换 -->
      <div class="type-tabs">
        <div 
          class="tab" 
          :class="{ active: activeType === 1 }"
          @click="activeType = 1"
        >
          支出
        </div>
        <div 
          class="tab" 
          :class="{ active: activeType === 2 }"
          @click="activeType = 2"
        >
          收入
        </div>
      </div>

      <!-- 分类列表 -->
      <div class="category-list">
        <div 
          v-for="(category, index) in filteredCategories" 
          :key="category.id"
          class="category-item"
          :class="{ dragging: dragIndex === index }"
          @touchstart="handleTouchStart(index, $event)"
          @touchmove.prevent="handleTouchMove($event)"
          @touchend="handleTouchEnd(index)"
          @click="handleItemClick(category, $event)"
        >
          <div class="drag-handle">☰</div>
          <div class="category-icon" :style="{ background: category.color }">
            {{ category.icon }}
          </div>
          <div class="category-info">
            <div class="category-name">{{ category.name }}</div>
            <div class="category-meta">
              {{ category.isPreset ? '预设' : '自定义' }}
              <span v-if="category.usageCount">· {{ category.usageCount }}笔</span>
            </div>
          </div>
        </div>
      </div>

      <!-- 添加按钮 -->
      <button class="add-btn" @click="handleAdd">
        <span>+</span>
        <span>添加分类</span>
      </button>
    </div>

    <TabBar />

    <!-- 分类表单弹窗 -->
    <div v-if="showForm" class="modal-overlay" @click="closeForm">
      <div class="modal-content" @click.stop>
        <h3>{{ editingCategory ? '编辑分类' : '添加分类' }}</h3>
        
        <div class="form-group">
          <label>分类名称</label>
          <input 
            v-model="formData.name" 
            placeholder="请输入分类名称"
            :disabled="editingCategory?.isPreset === 1"
          />
        </div>

        <div class="form-group">
          <label>选择图标</label>
          <div class="icon-grid">
            <div 
              v-for="icon in availableIcons" 
              :key="icon"
              class="icon-item"
              :class="{ selected: formData.icon === icon }"
              @click="formData.icon = icon"
            >
              {{ icon }}
            </div>
          </div>
        </div>

        <div class="form-group">
          <label>选择颜色</label>
          <div class="color-grid">
            <div 
              v-for="color in availableColors" 
              :key="color"
              class="color-item"
              :class="{ selected: formData.color === color }"
              :style="{ background: color }"
              @click="formData.color = color"
            />
          </div>
        </div>

        <div class="modal-actions">
          <button class="btn-cancel" @click="closeForm">取消</button>
          <button 
            v-if="editingCategory && editingCategory.isPreset === 0"
            class="btn-delete" 
            @click="handleDelete"
          >
            删除
          </button>
          <button class="btn-save" @click="handleSave">保存</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useCategoryStore } from '@/stores/category'
import TopBar from '@/components/TopBar.vue'
import TabBar from '@/components/TabBar.vue'
import { toast } from '@/components/useToast'
import type { Category } from '@/types'

const categoryStore = useCategoryStore()
const activeType = ref(1) // 1-支出, 2-收入
const showForm = ref(false)
const editingCategory = ref<Category | null>(null)

// 拖拽相关状态
const dragIndex = ref<number | null>(null)
const dragOverIndex = ref<number | null>(null)
const touchStartY = ref<number>(0)
const touchStartTime = ref<number>(0)
const isDragging = ref(false)

const formData = ref({
  name: '',
  type: 1,
  icon: '📝',
  color: '#FF6B6B'
})

const availableIcons = [
  '🍴', '🚗', '🛍️', '🎮', '🏥', '📚', '🏠', '📝',
  '✈️', '🎬', '⚽', '🎵', '📱', '💻', '🎨', '🏋️',
  '☕', '🍺', '🎂', '🎁', '💰', '📈', '💼', '🎓'
]

const availableColors = [
  '#FF6B6B', '#4ECDC4', '#45B7D1', '#FFA07A',
  '#98D8C8', '#F7DC6F', '#BB8FCE', '#95A5A6',
  '#2ECC71', '#27AE60', '#3498DB', '#9B59B6',
  '#E74C3C', '#E67E22', '#F39C12', '#16A085'
]

const filteredCategories = computed(() => {
  return categoryStore.getCategoriesByType(activeType.value)
})

onMounted(async () => {
  await categoryStore.fetchCategories()
  
  // 如果没有分类，初始化预设分类
  if (categoryStore.categories.length === 0) {
    await categoryStore.initPresetCategories()
  }
})

const handleAdd = () => {
  editingCategory.value = null
  formData.value = {
    name: '',
    type: activeType.value,
    icon: '📝',
    color: '#FF6B6B'
  }
  showForm.value = true
}

const handleEdit = (category: Category) => {
  editingCategory.value = category
  formData.value = {
    name: category.name,
    type: category.type,
    icon: category.icon,
    color: category.color
  }
  showForm.value = true
}

const closeForm = () => {
  showForm.value = false
  editingCategory.value = null
}

const handleSave = async () => {
  if (!formData.value.name.trim()) {
    toast.warning('请输入分类名称')
    return
  }

  try {
    if (editingCategory.value) {
      await categoryStore.updateCategory(editingCategory.value.id, {
        name: formData.value.name,
        icon: formData.value.icon,
        color: formData.value.color
      })
      toast.success('分类更新成功')
    } else {
      await categoryStore.createCategory(formData.value)
      toast.success('分类创建成功')
    }
    closeForm()
  } catch (error) {
    // 错误已由 request 层处理
  }
}

const handleDelete = async () => {
  if (!editingCategory.value) return

  if (confirm('确定要删除这个分类吗？')) {
    try {
      await categoryStore.deleteCategory(editingCategory.value.id)
      toast.success('分类删除成功')
      closeForm()
    } catch (error) {
      // 错误已由 request 层处理
    }
  }
}

// 移动端触摸拖拽排序
const handleTouchStart = (index: number, event: TouchEvent) => {
  touchStartY.value = event.touches[0].clientY
  touchStartTime.value = Date.now()
  dragIndex.value = index
  isDragging.value = false
}

const handleTouchMove = (event: TouchEvent) => {
  if (dragIndex.value === null) return
  
  const touchY = event.touches[0].clientY
  const deltaY = Math.abs(touchY - touchStartY.value)
  const deltaTime = Date.now() - touchStartTime.value
  
  // 判断是拖拽还是点击（移动超过10px或持续超过200ms视为拖拽）
  if (deltaY > 10 || deltaTime > 200) {
    isDragging.value = true
    
    // 计算当前悬停在哪个项目上
    const items = document.querySelectorAll('.category-item')
    let targetIndex = dragIndex.value
    
    items.forEach((item, index) => {
      const rect = item.getBoundingClientRect()
      if (touchY >= rect.top && touchY <= rect.bottom) {
        targetIndex = index
      }
    })
    
    dragOverIndex.value = targetIndex
  }
}

const handleTouchEnd = async (dropIndex: number) => {
  if (!isDragging.value || dragIndex.value === null || dragIndex.value === dropIndex) {
    // 如果不是拖拽，清理状态
    dragIndex.value = null
    dragOverIndex.value = null
    isDragging.value = false
    return
  }
  
  // 使用dragOverIndex作为目标位置
  const targetIndex = dragOverIndex.value !== null ? dragOverIndex.value : dropIndex
  
  if (dragIndex.value === targetIndex) {
    dragIndex.value = null
    dragOverIndex.value = null
    isDragging.value = false
    return
  }
  
  const items = [...filteredCategories.value]
  const dragItem = items[dragIndex.value]
  
  // 移除拖拽项
  items.splice(dragIndex.value, 1)
  // 插入到新位置
  items.splice(targetIndex, 0, dragItem)
  
  // 更新排序
  const categoryIds = items.map(item => item.id)
  
  try {
    await categoryStore.updateSortOrder(categoryIds)
    toast.success('排序已更新')
  } catch (error) {
    toast.error('排序更新失败')
  } finally {
    dragIndex.value = null
    dragOverIndex.value = null
    isDragging.value = false
  }
}

const handleItemClick = (category: Category, event: Event) => {
  // 如果正在拖拽，阻止点击事件
  if (isDragging.value) {
    event.preventDefault()
    event.stopPropagation()
    return
  }
  handleEdit(category)
}
</script>

<style scoped>
.category-page {
  min-height: 100vh;
  background: #f5f5f5;
  padding-bottom: 60px;
}

.category-content {
  padding: 16px;
}

.type-tabs {
  display: flex;
  background: white;
  border-radius: 12px;
  padding: 4px;
  margin-bottom: 16px;
}

.tab {
  flex: 1;
  text-align: center;
  padding: 12px;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
}

.tab.active {
  background: #667eea;
  color: white;
  font-weight: 600;
}

.category-list {
  background: white;
  border-radius: 12px;
  overflow: hidden;
  margin-bottom: 16px;
}

.category-item {
  display: flex;
  align-items: center;
  padding: 16px;
  border-bottom: 1px solid #f0f0f0;
  cursor: move;
  transition: all 0.2s;
  user-select: none;
  touch-action: none;
  position: relative;
}

.category-item:last-child {
  border-bottom: none;
}

.category-item:active {
  background: #f8f8f8;
}

.category-item.dragging {
  opacity: 0.8;
  background: #e8f0fe;
  transform: scale(1.02);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  z-index: 10;
}

.drag-handle {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 24px;
  height: 24px;
  color: #ccc;
  font-size: 18px;
  margin-right: 12px;
  cursor: grab;
}

.drag-handle:active {
  cursor: grabbing;
}

.category-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  margin-right: 12px;
}

.category-info {
  flex: 1;
}

.category-name {
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 4px;
}

.category-meta {
  font-size: 13px;
  color: #999;
}

.category-actions .arrow {
  font-size: 20px;
  color: #999;
}

.add-btn {
  width: 100%;
  padding: 16px;
  background: white;
  border: 2px dashed #ddd;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  color: #666;
  font-size: 16px;
  cursor: pointer;
  transition: all 0.3s;
}

.add-btn:hover {
  border-color: #667eea;
  color: #667eea;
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
}

.modal-content {
  background: white;
  border-radius: 16px;
  padding: 24px;
  width: 90%;
  max-width: 500px;
  max-height: 80vh;
  overflow-y: auto;
}

.modal-content h3 {
  margin-bottom: 20px;
  text-align: center;
  font-size: 18px;
}

.form-group {
  margin-bottom: 20px;
}

.form-group label {
  display: block;
  margin-bottom: 8px;
  font-weight: 600;
  color: #333;
}

.form-group input {
  width: 100%;
  padding: 12px;
  border: 1px solid #ddd;
  border-radius: 8px;
  font-size: 14px;
}

.form-group input:disabled {
  background: #f5f5f5;
  color: #999;
}

.icon-grid {
  display: grid;
  grid-template-columns: repeat(8, 1fr);
  gap: 8px;
}

.icon-item {
  aspect-ratio: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  border: 2px solid #f0f0f0;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s;
}

.icon-item.selected {
  border-color: #667eea;
  background: #f0f0ff;
}

.color-grid {
  display: grid;
  grid-template-columns: repeat(8, 1fr);
  gap: 8px;
}

.color-item {
  aspect-ratio: 1;
  border-radius: 8px;
  cursor: pointer;
  border: 3px solid transparent;
  transition: all 0.2s;
}

.color-item.selected {
  border-color: #333;
  transform: scale(1.1);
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
  transition: all 0.2s;
}

.btn-cancel {
  background: #f0f0f0;
  color: #666;
}

.btn-delete {
  background: #ff4444;
  color: white;
}

.btn-save {
  background: #667eea;
  color: white;
}

.modal-actions button:active {
  transform: scale(0.98);
}
</style>
