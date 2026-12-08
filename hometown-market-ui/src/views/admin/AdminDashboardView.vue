<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { CircleCheck, Goods, Money, Tickets } from '@element-plus/icons-vue'
import { adminApi } from '../../api'
import { formatDate, orderStatusLabels, orderStatusTypes } from '../../utils/format'

const router = useRouter()
const loading = ref(true)
const data = ref({})
const distribution = computed(() => Object.entries(data.value.statusDistribution || {}).map(([status, count]) => ({ status, count, percent: Math.round(Number(count) / Math.max(Number(data.value.totalOrders), 1) * 100) })))
onMounted(async () => { try { data.value = await adminApi.dashboard() } finally { loading.value = false } })
</script>

<template>
  <div v-loading="loading">
    <section class="hero"><div><span>PLATFORM OVERVIEW</span><h1>家乡好物交易概览</h1><p>掌握平台商品、订单、商家交易和履约状态。</p></div><div class="sales"><small>累计有效交易额</small><strong>¥{{ data.totalSales || 0 }}</strong></div></section>
    <div class="metrics">
      <article><div><Goods /></div><span>商品总数</span><strong>{{data.totalProducts||0}}</strong><small>在售 {{data.onSaleProducts||0}} 件</small></article>
      <article><div><Tickets /></div><span>订单总数</span><strong>{{data.totalOrders||0}}</strong><small>待付款 {{data.pendingPayment||0}} 单</small></article>
      <article><div><Money /></div><span>待发货</span><strong>{{data.paidOrders||0}}</strong><small>需要商家及时处理</small></article>
      <article><div><CircleCheck /></div><span>已完成</span><strong>{{data.completedOrders||0}}</strong><small>待收货 {{data.shippedOrders||0}} 单</small></article>
    </div>
    <div class="grid">
      <section class="panel chart"><div class="head"><h2>订单状态分布</h2><span>全平台</span></div><div v-for="item in distribution" :key="item.status" class="row"><span>{{orderStatusLabels[item.status]}}</span><div><i :style="{width:`${item.percent}%`}"></i></div><strong>{{item.count}}</strong></div></section>
      <section class="panel recent"><div class="head"><h2>最新订单</h2><el-button text type="primary" @click="router.push('/admin/orders')">全部订单</el-button></div><article v-for="order in (data.recentOrders||[]).slice(0,5)" :key="order.id" @click="router.push(`/orders/${order.id}`)"><div><strong>{{order.orderNo}}</strong><span>{{order.shopName}} · {{formatDate(order.createdAt)}}</span></div><b>¥{{order.totalAmount}}</b><el-tag :type="orderStatusTypes[order.status]">{{orderStatusLabels[order.status]}}</el-tag></article></section>
    </div>
    <section class="panel products"><div class="head"><h2>平台最新商品</h2><el-button text @click="router.push('/admin/shops')">商家管理</el-button></div><div class="product-grid"><article v-for="item in (data.recentProducts||[]).slice(0,6)" :key="item.id"><img :src="item.mainImage"/><div><strong>{{item.name}}</strong><span>{{item.origin}} · ¥{{item.price}}</span></div></article></div></section>
  </div>
</template>

<style scoped>
.hero{display:flex;align-items:center;justify-content:space-between;padding:35px 42px;border-radius:21px;color:white;background:linear-gradient(125deg,#4a3524,#7a5636)}.hero span{color:#e9c68e;font-size:8px;letter-spacing:.18em}.hero h1{margin:10px 0 6px;font-size:30px}.hero p{margin:0;color:rgba(255,255,255,.62);font-size:11px}.sales{display:flex;width:210px;height:105px;justify-content:center;border:1px solid rgba(255,255,255,.18);border-radius: 2px;flex-direction:column;padding-left:25px;background:rgba(255,255,255,.07)}.sales small{color:rgba(255,255,255,.6);font-size:9px}.sales strong{margin-top:7px;color:#f2cb8f;font-size:27px}.metrics{display:grid;grid-template-columns:repeat(4,1fr);gap:13px;margin:16px 0}.metrics article{display:grid;min-height:110px;grid-template-columns:40px 1fr auto;align-items:center;gap:11px;padding:18px;border:1px solid var(--line);border-radius: 2px;background:var(--panel)}.metrics article>div{display:grid;width:40px;height:40px;place-items:center;border-radius:50%;color:var(--brand);background:#f9e9df}.metrics span{color:var(--muted);font-size:10px}.metrics strong{font-size:25px}.metrics small{grid-column:2/4;color:#a7a79e;font-size:8px}.grid{display:grid;grid-template-columns:1.2fr .8fr;gap:15px}.chart,.recent,.products{padding:22px;margin-bottom:15px}.head{display:flex;align-items:center;justify-content:space-between;margin-bottom:15px}.head h2{margin:0;font-size:16px}.head span{color:var(--muted);font-size:8px}.row{display:grid;grid-template-columns:65px 1fr 25px;align-items:center;gap:10px;margin:12px 0}.row span{color:#6b7468;font-size:9px}.row>div{height:7px;border-radius:8px;background:#eee9df}.row i{display:block;height:100%;min-width:2px;border-radius:8px;background:var(--brand)}.row strong{font-size:9px;text-align:right}.recent article{display:grid;grid-template-columns:1fr 80px 65px;align-items:center;gap:8px;padding:10px 2px;border-bottom:1px solid var(--line);cursor:pointer}.recent article div{display:flex;min-width:0;flex-direction:column;gap:3px}.recent article strong{font-size:9px}.recent article span{color:var(--muted);font-size:7px}.recent article b{font-size:10px}.product-grid{display:grid;grid-template-columns:repeat(6,1fr);gap:9px}.product-grid article{display:flex;align-items:center;gap:8px;padding:9px;border:1px solid var(--line);border-radius: 2px}.product-grid img{width:43px;height:43px;border-radius:7px;object-fit:cover}.product-grid div{display:flex;min-width:0;flex-direction:column;gap:3px}.product-grid strong{white-space:nowrap;overflow:hidden;text-overflow:ellipsis;font-size:8px}.product-grid span{color:var(--muted);font-size:7px}@media(max-width:1100px){.metrics{grid-template-columns:1fr 1fr}.product-grid{grid-template-columns:repeat(3,1fr)}}@media(max-width:850px){.grid{grid-template-columns:1fr}.sales{display:none}}@media(max-width:600px){.metrics,.product-grid{grid-template-columns:1fr 1fr}}
.hero {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 24px;
  padding: 24px 26px;
  border: 1px solid var(--border);
  border-radius: 16px;
  color: var(--text);
  background: #fff;
  box-shadow: var(--shadow-xs);
}
.hero > div:first-child > span { display: none; }
.hero h1 { margin: 0 0 6px; font-size: 22px; font-weight: 600; letter-spacing: -.02em; }
.hero p { margin: 0; color: var(--muted); font-size: 12.5px; }
.sales {
  width: 230px;
  height: auto;
  padding: 14px 18px;
  border: 1px solid var(--accent-border);
  border-radius: 12px;
  background: var(--accent-soft);
}
.sales small { color: var(--accent); font-size: 11px; }
.sales strong { margin-top: 4px; color: var(--accent); font-size: 24px; font-weight: 600; letter-spacing: -.02em; }

.metrics { gap: 12px; margin: 16px 0; }
.metrics article {
  min-height: 0;
  padding: 16px;
  border: 1px solid var(--border);
  border-radius: 12px;
  box-shadow: none;
  grid-template-columns: 36px minmax(0, 1fr);
  gap: 4px 10px;
}
.metrics article > div {
  width: 36px;
  height: 36px;
  grid-row: span 2;
  border-radius: 10px;
  background: var(--accent-soft);
  color: var(--accent);
}
.metrics article > span { font-size: 12px; color: var(--muted); }
.metrics article > strong { font-size: 22px; font-weight: 600; letter-spacing: -.02em; }
.metrics article > small { grid-column: 2; color: var(--muted-2); font-size: 11px; }

.grid { gap: 12px; }
.panel { border-radius: 12px; box-shadow: none; }
.head { display: flex; align-items: center; justify-content: space-between; padding: 15px 18px; border-bottom: 1px solid var(--border); }
.head h2 { font-size: 14.5px; font-weight: 600; }
.head span { color: var(--muted); font-size: 11.5px; }
.row { padding: 10px 18px; }
.row > div { height: 6px; border-radius: 999px; background: var(--surface-2); }
.row > div i { border-radius: 999px; background: var(--accent); }
.recent article { padding: 12px 18px; border-bottom: 1px solid var(--border); }
.recent article:last-child { border-bottom: 0; }
.recent article strong { font-size: 12.5px; }
.recent article span { color: var(--muted); font-size: 11.5px; }
.recent article b { color: var(--accent); font-size: 14px; }
.products .product-grid { gap: 12px; padding: 16px 18px 18px; }
.products article { border-radius: 10px; }
.products img { border-radius: 8px; }
.products strong { font-size: 12.5px; }
.products span { color: var(--muted); font-size: 11.5px; }

@media (max-width: 900px) {
  .hero { flex-direction: column; align-items: flex-start; }
  .sales { width: 100%; }
  .metrics { grid-template-columns: repeat(2, 1fr); }
  .grid { grid-template-columns: 1fr; }
}
</style>
