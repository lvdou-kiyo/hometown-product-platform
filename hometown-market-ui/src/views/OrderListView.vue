<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { orderApi } from '../api'
import { formatDate, orderStatusLabels, orderStatusTypes } from '../utils/format'

const router = useRouter()
const loading = ref(false)
const rows = ref([])
const total = ref(0)
const query = reactive({ page: 1, size: 8, status: '', keyword: '' })
const statuses = [
  { value: '', label: '全部订单' }, { value: 'PENDING_PAYMENT', label: '待付款' },
  { value: 'PAID', label: '待发货' }, { value: 'SHIPPED', label: '待收货' },
  { value: 'COMPLETED', label: '已完成' }, { value: 'CANCELLED', label: '已取消' },
]
async function load() {
  loading.value = true
  try { const data = await orderApi.page(query); rows.value = data.records || []; total.value = data.total || 0 } finally { loading.value = false }
}
async function pay(row) { await orderApi.pay(row.id); ElMessage.success('模拟支付成功'); load() }
async function cancel(row) { await orderApi.cancel(row.id); ElMessage.success('订单已取消'); load() }
async function confirm(row) { await orderApi.confirm(row.id); ElMessage.success('已确认收货'); load() }
function filter() { query.page = 1; load() }
onMounted(load)
</script>

<template>
  <div>
    <div class="page-heading"><div><h1>我的订单</h1><p>查看付款、发货、收货和评价状态。</p></div></div>
    <section class="panel"><div class="panel-body">
      <div class="toolbar"><el-input v-model="query.keyword" clearable placeholder="搜索订单号" @keyup.enter="filter" @clear="filter" /><el-select v-model="query.status" style="width:140px" @change="filter"><el-option v-for="s in statuses" :key="s.value" :value="s.value" :label="s.label" /></el-select><span class="muted">共 {{ total }} 个订单</span></div>
      <div v-loading="loading">
        <article v-for="order in rows" :key="order.id" class="order-card">
          <header><div><strong>{{ order.shopName }}</strong><span>{{ order.orderNo }}</span><small>{{ formatDate(order.createdAt) }}</small></div><el-tag :type="orderStatusTypes[order.status]" round>{{ orderStatusLabels[order.status] }}</el-tag></header>
          <div class="items" @click="router.push(`/orders/${order.id}`)"><div v-for="item in order.items" :key="item.id"><img :src="item.productImage" /><span>{{ item.productName }} × {{ item.quantity }}</span></div><b>¥{{ order.totalAmount }}</b></div>
          <footer><span>{{ order.receiverName }} · {{ order.receiverAddress }}</span><div><el-button v-if="order.canCancel" size="small" @click="cancel(order)">取消订单</el-button><el-button v-if="order.canPay" size="small" type="primary" @click="pay(order)">立即付款</el-button><el-button v-if="order.canConfirm" size="small" type="primary" @click="confirm(order)">确认收货</el-button><el-button size="small" @click="router.push(`/orders/${order.id}`)">查看详情</el-button></div></footer>
        </article>
      </div>
      <el-empty v-if="!loading && !rows.length" description="暂无订单" />
      <div class="pagination-bar"><el-pagination v-model:current-page="query.page" :page-size="query.size" background layout="total,prev,pager,next" :total="total" @current-change="load" /></div>
    </div></section>
  </div>
</template>

<style scoped>
.order-card{overflow:hidden;margin-bottom:14px;border:1px solid var(--line);border-radius: 2px;background:var(--panel)}.order-card header{display:flex;align-items:center;justify-content:space-between;padding:13px 17px;border-bottom:1px solid var(--line);background:#f6f1e8}.order-card header div{display:flex;align-items:center;gap:12px}.order-card header strong{font-size:11px}.order-card header span,.order-card header small{color:var(--muted);font-size:8px}.items{display:flex;align-items:center;gap:14px;padding:17px}.items>div{display:flex;align-items:center;gap:8px;min-width:0;flex:1}.items img{width:60px;height:60px;border-radius: 2px;object-fit:cover}.items span{font-size:11px}.items>b{color:var(--brand);font-size:18px}.order-card footer{display:flex;align-items:center;justify-content:space-between;padding:11px 17px;border-top:1px solid var(--line)}.order-card footer>span{color:var(--muted);font-size:9px}.order-card footer div{display:flex;gap:6px}
.order-card {
  overflow: hidden;
  margin-bottom: 12px;
  border: 1px solid var(--border);
  border-radius: 14px;
  background: #fff;
  box-shadow: none;
  transition: border-color .18s ease;
}
.order-card:hover { border-color: var(--border-strong); }
.order-card header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 16px;
  border-bottom: 1px solid var(--border);
  background: #fafafa;
}
.order-card header div { display: flex; align-items: center; gap: 12px; }
.order-card header strong { font-size: 12.5px; font-weight: 600; }
.order-card header span, .order-card header small { color: var(--muted); font-size: 11.5px; }
.items { display: flex; align-items: center; gap: 16px; padding: 14px 16px; }
.items > div { display: flex; min-width: 0; flex: 1; align-items: center; gap: 10px; }
.items img { width: 56px; height: 56px; border-radius: 8px; object-fit: cover; background: var(--surface-2); }
.items span { font-size: 12.5px; }
.items b { color: var(--accent); font-size: 16px; font-weight: 600; }
.order-card footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  padding: 10px 16px 14px;
  border-top: 1px solid var(--border);
  color: var(--muted);
  font-size: 12px;
}
.order-card footer > div { display: flex; gap: 8px; }
.order-card footer .el-button { margin: 0; }

@media (max-width: 720px) {
  .items { flex-wrap: wrap; }
  .order-card footer { flex-direction: column; align-items: flex-start; }
}
</style>
