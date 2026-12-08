<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { adminApi } from '../../api'
import { formatDate, orderStatusLabels, orderStatusTypes } from '../../utils/format'

const router = useRouter()
const rows = ref([])
const total = ref(0)
const loading = ref(false)
const query = reactive({ page: 1, size: 10, status: '', keyword: '' })
const statuses = ['PENDING_PAYMENT','PAID','SHIPPED','COMPLETED','CANCELLED']
async function load(){loading.value=true;try{const d=await adminApi.orders(query);rows.value=d.records||[];total.value=d.total||0}finally{loading.value=false}}
onMounted(load)
</script>
<template>
  <div><div class="page-heading"><div><h1>全部订单</h1><p>平台所有交易订单与履约状态。</p></div><el-tag size="large">共 {{total}} 单</el-tag></div><section class="panel"><div class="panel-body"><div class="toolbar"><el-input v-model="query.keyword" clearable placeholder="订单号或收货人" @keyup.enter="load" @clear="load"/><el-select v-model="query.status" clearable style="width:140px" @change="load"><el-option v-for="s in statuses" :key="s" :value="s" :label="orderStatusLabels[s]"/></el-select><el-button @click="load">查询</el-button></div><el-table v-loading="loading" :data="rows"><el-table-column label="订单" min-width="180"><template #default="{row}"><div class="two"><strong class="clickable" @click="router.push(`/orders/${row.id}`)">{{row.orderNo}}</strong><span>{{formatDate(row.createdAt)}}</span></div></template></el-table-column><el-table-column prop="shopName" label="店铺" width="150"/><el-table-column prop="buyerName" label="买家" width="100"/><el-table-column label="商品" min-width="180"><template #default="{row}">{{row.items.map(i=>i.productName).join('、')}}</template></el-table-column><el-table-column label="金额" width="100"><template #default="{row}"><b>¥{{row.totalAmount}}</b></template></el-table-column><el-table-column label="状态" width="95"><template #default="{row}"><el-tag :type="orderStatusTypes[row.status]">{{orderStatusLabels[row.status]}}</el-tag></template></el-table-column><el-table-column label="操作" width="70"><template #default="{row}"><el-button link type="primary" @click="router.push(`/orders/${row.id}`)">查看</el-button></template></el-table-column></el-table><div class="pagination-bar"><el-pagination v-model:current-page="query.page" :page-size="query.size" background layout="total,prev,pager,next" :total="total" @current-change="load"/></div></div></section></div>
</template>
<style scoped>.two{display:flex;flex-direction:column;gap:4px}.two strong{font-size:10px}.two span{color:var(--muted);font-size:8px}</style>
