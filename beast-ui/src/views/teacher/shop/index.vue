<template>
  <div class="shop-page">
    <el-card>
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center">
          <span>小卖部管理</span>
          <el-button type="primary" @click="showCreateDialog = true">添加商品</el-button>
        </div>
      </template>
      <el-row :gutter="16">
        <el-col :span="6" v-for="item in items" :key="item.id">
          <el-card shadow="hover" class="item-card">
            <div class="item-emoji">{{ item.icon || '🎁' }}</div>
            <h4>{{ item.name }}</h4>
            <p class="item-desc">{{ item.description }}</p>
            <div class="item-footer">
              <span class="price">🪙 {{ item.price }} 班币</span>
              <span class="stock">库存: {{ item.stock }}</span>
            </div>
            <div class="item-actions">
              <el-button size="small" @click="editItem(item)">编辑</el-button>
              <el-button size="small" type="danger" @click="deleteItem(item.id)">删除</el-button>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </el-card>

    <el-dialog v-model="showCreateDialog" :title="editingItem ? '编辑商品' : '添加商品'" width="450px">
      <el-form :model="form">
        <el-form-item label="名称"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="图标"><el-input v-model="form.icon" placeholder="emoji" /></el-form-item>
        <el-form-item label="价格"><el-input-number v-model="form.price" :min="1" /></el-form-item>
        <el-form-item label="库存"><el-input-number v-model="form.stock" :min="0" /></el-form-item>
        <el-form-item label="类型">
          <el-select v-model="form.type">
            <el-option label="虚拟商品" value="VIRTUAL" />
            <el-option label="实物商品" value="PHYSICAL" />
          </el-select>
        </el-form-item>
        <el-form-item label="描述"><el-input v-model="form.description" type="textarea" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showCreateDialog = false">取消</el-button>
        <el-button type="primary" @click="saveItem">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { shopApi } from '../../../api'
import { ElMessage, ElMessageBox } from 'element-plus'

const items = ref<any[]>([])
const showCreateDialog = ref(false)
const editingItem = ref<any>(null)
const form = reactive({ name: '', icon: '🎁', price: 10, stock: 100, type: 'VIRTUAL', description: '' })

async function loadItems() {
  try {
    const res: any = await shopApi.items(1)
    items.value = res.data || []
  } catch {}
}

function editItem(item: any) {
  editingItem.value = item
  Object.assign(form, item)
  showCreateDialog.value = true
}

async function saveItem() {
  try {
    if (editingItem.value) {
      await shopApi.updateItem(editingItem.value.id, { ...form, classId: 1 })
    } else {
      await shopApi.createItem({ ...form, classId: 1 })
    }
    ElMessage.success('保存成功')
    showCreateDialog.value = false
    editingItem.value = null
    loadItems()
  } catch {}
}

async function deleteItem(id: number) {
  await ElMessageBox.confirm('确定删除该商品？')
  try {
    await shopApi.deleteItem(id)
    ElMessage.success('已删除')
    loadItems()
  } catch {}
}

onMounted(loadItems)
</script>

<style scoped>
.item-card { margin-bottom: 16px; text-align: center; }
.item-emoji { font-size: 48px; margin: 12px 0; }
.item-desc { color: #999; font-size: 13px; margin: 8px 0; }
.item-footer { display: flex; justify-content: space-between; margin: 12px 0; font-size: 14px; }
.price { color: #fa8c16; font-weight: bold; }
.item-actions { display: flex; gap: 8px; justify-content: center; }
</style>
