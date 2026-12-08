<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { sellerApi } from '../../api'
import { formatDate, orderStatusLabels, orderStatusTypes } from '../../utils/format'

const router = useRouter()
const rows = ref([])
const total = ref(0)
const loading = ref(false)
const query = reactive({ page: 1, size: 10, status: '' })
const shipDialog = ref(false)
const current = ref(null)
const trackingNo = ref('')
async function load() { loading.value = true; try { const data = await sellerApi.orders(query); rows.value = data.records || []; total.value = data.total || 0 } finally { loading.value = false } }
function openShip(row) { current.value = row; trackingNo.value = ''; shipDialog.value = true }
async function ship() {
  if (!trackingNo.value.trim()) return ElMessage.warning('请输入物流单号')
  await sellerApi.ship(current.value.id, trackingNo.value); ElMessage.success('发货成功'); shipDialog.value = false; load()
}
onMounted(load)
</script>

<template>
  <div>
    <div class="page-heading"><div><h1>订单发货</h1><p>处理本店铺订单，填写物流单号后通知买家。</p></div></div>
    <section class="panel"><div class="panel-body"><div class="toolbar"><el-select v-model="query.status" clearable style="width:150px" placeholder="全部状态" @change="load"><el-option value="PAID" label="待发货"/><el-option value="SHIPPED" label="待收货"/><el-option value="COMPLETED" label="已完成"/><el-option value="CANCELLED" label="已取消"/></el-select><span class="muted">共 {{total}} 单</span></div><el-table v-loading="loading" :data="rows"><el-table-column label="订单" min-width="200"><template #default="{row}"><div class="order"><strong class="clickable" @click="router.push(`/orders/${row.id}`)">{{row.orderNo}}</strong><span>{{formatDate(row.createdAt)}}</span></div></template></el-table-column><el-table-column label="商品" min-width="200"><template #default="{row}">{{row.items.map(i=>i.productName).join('、')}}</template></el-table-column><el-table-column prop="buyerName" label="买家" width="100"/><el-table-column label="金额" width="100"><template #default="{row}"><b>¥{{row.totalAmount}}</b></template></el-table-column><el-table-column label="状态" width="100"><template #default="{row}"><el-tag :type="orderStatusTypes[row.status]">{{orderStatusLabels[row.status]}}</el-tag></template></el-table-column><el-table-column label="操作" width="110"><template #default="{row}"><el-button v-if="row.canShip" link type="primary" @click="openShip(row)">发货</el-button><el-button link @click="router.push(`/orders/${row.id}`)">详情</el-button></template></el-table-column></el-table><div class="pagination-bar"><el-pagination v-model:current-page="query.page" :page-size="query.size" background layout="total,prev,pager,next" :total="total" @current-change="load"/></div></div></section>
    <el-dialog v-model="shipDialog" title="订单发货" width="460px"><div class="ship-summary">{{current?.orderNo}} · {{current?.receiverName}}</div><el-form label-position="top"><el-form-item label="物流单号" required><el-input v-model="trackingNo" placeholder="例如 SF1234567890"/></el-form-item></el-form><template #footer><el-button @click="shipDialog=false">取消</el-button><el-button type="primary" @click="ship">确认发货</el-button></template></el-dialog>
  </div>
</template>
<style scoped>
.order{display:flex;flex-direction:column;gap:4px}.order strong{font-size:10px}.order span{color:var(--muted);font-size:8px}.ship-summary{padding:12px;margin-bottom:15px;border-radius:8px;background:#f5f0e7;font-size:10px}
</style>
