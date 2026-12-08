<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { categoryApi, sellerApi } from '../../api'
import { formatDate, productStatusLabels } from '../../utils/format'

const rows = ref([])
const total = ref(0)
const categories = ref([])
const loading = ref(false)
const dialog = ref(false)
const editingId = ref(null)
const formRef = ref()
const query = reactive({ page: 1, size: 10, keyword: '', status: '' })
const form = reactive({ categoryId: null, name: '', subtitle: '', description: '', origin: '', price: 0, originalPrice: 0, stock: 0, mainImage: '/demo/tea.svg', status: 'ON_SALE', imageUrls: [] })
const rules = {
  categoryId: [{ required: true, message: '请选择分类', trigger: 'change' }],
  name: [{ required: true, message: '请输入商品名称', trigger: 'blur' }],
  description: [{ required: true, message: '请输入商品介绍', trigger: 'blur' }],
  origin: [{ required: true, message: '请输入产地', trigger: 'blur' }],
  mainImage: [{ required: true, message: '请填写商品主图', trigger: 'blur' }],
}
async function load() { loading.value = true; try { const data = await sellerApi.products(query); rows.value = data.records || []; total.value = data.total || 0 } finally { loading.value = false } }
function open(row) {
  editingId.value = row?.id || null
  Object.assign(form, row ? { categoryId: row.categoryId, name: row.name, subtitle: row.subtitle, description: row.description, origin: row.origin, price: Number(row.price), originalPrice: Number(row.originalPrice || 0), stock: row.stock, mainImage: row.mainImage, status: row.status, imageUrls: row.images?.filter(x => x !== row.mainImage) || [] } : { categoryId: categories.value[0]?.id || null, name: '', subtitle: '', description: '', origin: '', price: 0, originalPrice: 0, stock: 0, mainImage: '/demo/tea.svg', status: 'ON_SALE', imageUrls: [] })
  dialog.value = true
}
async function save() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  if (editingId.value) await sellerApi.updateProduct(editingId.value, { ...form })
  else await sellerApi.createProduct({ ...form })
  ElMessage.success('商品已保存'); dialog.value = false; load()
}
async function toggle(row) { await sellerApi.changeProductStatus(row.id, row.status === 'ON_SALE' ? 'OFF_SALE' : 'ON_SALE'); load() }
onMounted(async () => { categories.value = await categoryApi.list(); load() })
</script>

<template>
  <div>
    <div class="page-heading"><div><h1>商品管理</h1><p>维护家乡特产信息、库存和上下架状态。</p></div><el-button type="primary" :icon="Plus" @click="open()">发布商品</el-button></div>
    <section class="panel"><div class="panel-body"><div class="toolbar"><el-input v-model="query.keyword" clearable placeholder="搜索商品名称" @keyup.enter="load" @clear="load" /><el-select v-model="query.status" clearable style="width:140px" @change="load"><el-option value="ON_SALE" label="在售" /><el-option value="OFF_SALE" label="已下架" /><el-option value="DRAFT" label="草稿" /></el-select><el-button @click="load">查询</el-button></div>
      <el-table v-loading="loading" :data="rows"><el-table-column label="商品" min-width="220"><template #default="{row}"><div class="product"><img :src="row.mainImage"/><div><strong>{{row.name}}</strong><span>{{row.categoryName}} · {{row.origin}}</span></div></div></template></el-table-column><el-table-column prop="price" label="价格" width="90" /><el-table-column prop="stock" label="库存" width="80" /><el-table-column prop="sales" label="销量" width="80" /><el-table-column label="状态" width="90"><template #default="{row}"><el-tag :type="row.status==='ON_SALE'?'success':'info'">{{productStatusLabels[row.status]}}</el-tag></template></el-table-column><el-table-column label="更新时间" width="150"><template #default="{row}">{{formatDate(row.createdAt)}}</template></el-table-column><el-table-column label="操作" width="140" fixed="right"><template #default="{row}"><el-button link @click="open(row)">编辑</el-button><el-button link :type="row.status==='ON_SALE'?'danger':'primary'" @click="toggle(row)">{{row.status==='ON_SALE'?'下架':'上架'}}</el-button></template></el-table-column></el-table>
      <div class="pagination-bar"><el-pagination v-model:current-page="query.page" :page-size="query.size" background layout="total,prev,pager,next" :total="total" @current-change="load" /></div>
    </div></section>
    <el-dialog v-model="dialog" :title="editingId?'编辑商品':'发布商品'" width="680px"><el-form ref="formRef" :model="form" :rules="rules" label-position="top"><div class="grid"><el-form-item label="商品名称" prop="name"><el-input v-model="form.name" /></el-form-item><el-form-item label="商品分类" prop="categoryId"><el-select v-model="form.categoryId" style="width:100%"><el-option v-for="c in categories" :key="c.id" :value="c.id" :label="c.name" /></el-select></el-form-item><el-form-item label="产地" prop="origin"><el-input v-model="form.origin" /></el-form-item><el-form-item label="副标题"><el-input v-model="form.subtitle" /></el-form-item><el-form-item label="售价"><el-input-number v-model="form.price" :min="0.01" :precision="2" style="width:100%" /></el-form-item><el-form-item label="原价"><el-input-number v-model="form.originalPrice" :min="0" :precision="2" style="width:100%" /></el-form-item><el-form-item label="库存"><el-input-number v-model="form.stock" :min="0" style="width:100%" /></el-form-item><el-form-item label="状态"><el-select v-model="form.status" style="width:100%"><el-option value="ON_SALE" label="在售" /><el-option value="OFF_SALE" label="已下架" /><el-option value="DRAFT" label="草稿" /></el-select></el-form-item></div><el-form-item label="主图地址" prop="mainImage"><el-input v-model="form.mainImage" placeholder="/demo/tea.svg" /></el-form-item><el-form-item label="商品介绍" prop="description"><el-input v-model="form.description" type="textarea" :rows="5" maxlength="2000" show-word-limit /></el-form-item></el-form><template #footer><el-button @click="dialog=false">取消</el-button><el-button type="primary" @click="save">保存商品</el-button></template></el-dialog>
  </div>
</template>

<style scoped>
.product{display:flex;align-items:center;gap:10px}.product img{width:44px;height:44px;border-radius:8px;object-fit:cover}.product div{display:flex;flex-direction:column;gap:4px}.product strong{font-size:11px}.product span{color:var(--muted);font-size:8px}.grid{display:grid;grid-template-columns:1fr 1fr;gap:0 15px}@media(max-width:650px){.grid{grid-template-columns:1fr}}
</style>
