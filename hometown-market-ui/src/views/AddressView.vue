<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { addressApi } from '../api'

const rows = ref([])
const dialog = ref(false)
const editingId = ref(null)
const formRef = ref()
const form = reactive({ receiverName: '', phone: '', province: '', city: '', district: '', detail: '', defaultFlag: false })
const rules = {
  receiverName: [{ required: true, message: '请输入收货人', trigger: 'blur' }],
  phone: [{ required: true, message: '请输入手机号', trigger: 'blur' }, { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }],
  province: [{ required: true, message: '请输入省份', trigger: 'blur' }],
  city: [{ required: true, message: '请输入城市', trigger: 'blur' }],
  district: [{ required: true, message: '请输入区县', trigger: 'blur' }],
  detail: [{ required: true, message: '请输入详细地址', trigger: 'blur' }],
}
async function load() { rows.value = await addressApi.list() }
function open(row) {
  editingId.value = row?.id || null
  Object.assign(form, row ? { receiverName: row.receiverName, phone: row.phone, province: row.province, city: row.city, district: row.district, detail: row.detail, defaultFlag: row.defaultFlag } : { receiverName: '', phone: '', province: '', city: '', district: '', detail: '', defaultFlag: false })
  dialog.value = true
}
async function save() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  if (editingId.value) await addressApi.update(editingId.value, { ...form })
  else await addressApi.create({ ...form })
  ElMessage.success('收货地址已保存'); dialog.value = false; load()
}
async function remove(row) { await ElMessageBox.confirm('确定删除该收货地址？', '删除地址'); await addressApi.remove(row.id); load() }
onMounted(load)
</script>

<template>
  <div>
    <div class="page-heading"><div><h1>收货地址</h1><p>管理订单配送信息，可设置默认地址。</p></div><el-button type="primary" :icon="Plus" @click="open()">新增地址</el-button></div>
    <div class="address-grid"><article v-for="row in rows" :key="row.id" class="panel"><div class="head"><strong>{{ row.receiverName }}</strong><el-tag v-if="row.defaultFlag" size="small">默认</el-tag></div><p>{{ row.phone }}</p><div>{{ row.fullAddress }}</div><footer><el-button link @click="open(row)">编辑</el-button><el-button link type="danger" @click="remove(row)">删除</el-button></footer></article><el-empty v-if="!rows.length" description="还没有收货地址" /></div>
    <el-dialog v-model="dialog" :title="editingId ? '编辑地址' : '新增地址'" width="560px"><el-form ref="formRef" :model="form" :rules="rules" label-position="top"><div class="form-grid"><el-form-item label="收货人" prop="receiverName"><el-input v-model="form.receiverName" /></el-form-item><el-form-item label="手机号" prop="phone"><el-input v-model="form.phone" /></el-form-item><el-form-item label="省份" prop="province"><el-input v-model="form.province" /></el-form-item><el-form-item label="城市" prop="city"><el-input v-model="form.city" /></el-form-item><el-form-item label="区县" prop="district"><el-input v-model="form.district" /></el-form-item></div><el-form-item label="详细地址" prop="detail"><el-input v-model="form.detail" /></el-form-item><el-checkbox v-model="form.defaultFlag">设为默认地址</el-checkbox></el-form><template #footer><el-button @click="dialog=false">取消</el-button><el-button type="primary" @click="save">保存</el-button></template></el-dialog>
  </div>
</template>

<style scoped>
.address-grid{display:grid;grid-template-columns:repeat(3,1fr);gap:14px}.address-grid article{padding:20px}.head{display:flex;align-items:center;justify-content:space-between}.head strong{font-size:14px}.address-grid p{color:var(--muted);font-size:10px}.address-grid article>div:not(.head){color:#566052;font-size:11px;line-height:1.8}.address-grid footer{display:flex;justify-content:flex-end;margin-top:16px;padding-top:11px;border-top:1px solid var(--line)}.form-grid{display:grid;grid-template-columns:1fr 1fr;gap:0 14px}@media(max-width:760px){.address-grid{grid-template-columns:1fr}.form-grid{grid-template-columns:1fr}}
</style>
