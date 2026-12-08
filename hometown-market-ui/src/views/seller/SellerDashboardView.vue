<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ArrowRight, Goods, Money, Tickets } from '@element-plus/icons-vue'
import { sellerApi } from '../../api'
import { formatDate, orderStatusLabels, orderStatusTypes } from '../../utils/format'

const router = useRouter()
const loading = ref(true)
const shop = ref(null)
const data = ref({})
onMounted(async () => {
  try { const [dashboard, shopInfo] = await Promise.all([sellerApi.dashboard(), sellerApi.shop()]); data.value = dashboard; shop.value = shopInfo } finally { loading.value = false }
})
</script>

<template>
  <div v-loading="loading">
    <section class="hero">
      <img class="seller-village" src="/art/hero-village.svg" alt="" />
      <img class="seller-fish" src="/art/fish-sticker.svg" alt="" />
      <div><span>LOCAL BUSINESS PARTNER</span><h1>{{ shop?.name || '我的家乡店铺' }}</h1><p>{{ shop?.description }}</p><el-button type="primary" @click="router.push('/seller/products')">管理商品</el-button></div>
      <div class="shop-card"><strong>{{ shop?.location }}</strong><small>认证产地商家</small><span>APPROVED</span></div>
    </section>
    <div class="metrics">
      <article><div><Goods /></div><span>商品总数</span><strong>{{ data.totalProducts || 0 }}</strong></article>
      <article><div><Tickets /></div><span>店铺订单</span><strong>{{ data.totalOrders || 0 }}</strong></article>
      <article><div><Money /></div><span>待发货</span><strong>{{ data.paidOrders || 0 }}</strong></article>
      <article><span>已完成</span><strong>{{ data.completedOrders || 0 }}</strong></article>
    </div>
    <section class="panel"><div class="panel-head"><div><h2>最近上架商品</h2><p>平台最新商品展示</p></div><el-button text @click="router.push('/seller/products')">商品管理 <ArrowRight /></el-button></div><div class="products"><article v-for="item in data.recentProducts || []" :key="item.id"><img :src="item.mainImage" /><div><strong>{{ item.name }}</strong><span>{{ item.origin }}</span></div><b>¥{{ item.price }}</b></article></div></section>
    <section v-if="data.recentOrders?.length" class="panel orders"><div class="panel-head"><div><h2>最新订单</h2><p>买家创建的平台订单</p></div></div><article v-for="order in data.recentOrders.slice(0,4)" :key="order.id"><strong>{{ order.orderNo }}</strong><span>{{ formatDate(order.createdAt) }}</span><b>¥{{ order.totalAmount }}</b><el-tag :type="orderStatusTypes[order.status]">{{ orderStatusLabels[order.status] }}</el-tag></article></section>
  </div>
</template>

<style scoped>
.hero{position:relative;display:flex;min-height:300px;align-items:center;justify-content:space-between;overflow:hidden;padding:38px 44px;border-radius: 2px;color:white;background:radial-gradient(circle at 80% 12%,rgba(240,205,150,.22),transparent 26%),linear-gradient(125deg,#4a3524,#7a5636)}.seller-village{position:absolute;right:-30px;bottom:-120px;width:500px;opacity:.42}.seller-fish{position:absolute;left:42%;bottom:22px;width:125px;opacity:.16;transform:rotate(-8deg)}.hero>div:not(.shop-card){position:relative;z-index:2}.hero>div:first-of-type>span{color:#f0cd96;font-size:9px;letter-spacing:.18em}.hero h1{margin:12px 0 8px;font-size:34px}.hero p{max-width:540px;color:rgba(255,255,255,.68);font-size:12px}.hero :deep(.el-button--primary){background:#fff;border-color:#fff;color:var(--celadon)}.shop-card{position:relative;z-index:2;display:flex;width:180px;height:150px;align-items:center;justify-content:center;border:1px solid rgba(255,255,255,.2);border-radius: 2px;flex-direction:column;background:rgba(255,255,255,.08);backdrop-filter:blur(8px)}.shop-card strong{font-size:18px}.shop-card small{margin-top:7px;color:rgba(255,255,255,.6)}.shop-card span{margin-top:18px;padding:5px 9px;border-radius: 2px;color:#d8f5e6;background:rgba(111,211,157,.18);font-size:8px}.metrics{display:grid;grid-template-columns:repeat(4,1fr);gap:14px;margin:17px 0}.metrics article{display:grid;min-height:105px;grid-template-columns:42px 1fr auto;align-items:center;gap:12px;padding:19px;border:1px solid var(--line);border-radius: 2px;background:var(--panel)}.metrics article>div{display:grid;width:42px;height:42px;place-items:center;border-radius:50%;color:var(--brand);background:#fae9df}.metrics span{color:var(--muted);font-size:10px}.metrics strong{font-size:26px}.panel{padding:23px;margin-bottom:17px}.panel-head{display:flex;align-items:center;justify-content:space-between;margin-bottom:14px}.panel-head h2{margin:0 0 3px;font-size:17px}.panel-head p{margin:0;color:var(--muted);font-size:8px}.products{display:grid;grid-template-columns:repeat(3,1fr);gap:10px}.products article{display:flex;align-items:center;gap:10px;padding:10px;border:1px solid var(--line);border-radius: 2px}.products img{width:48px;height:48px;border-radius:8px;object-fit:cover}.products div{display:flex;min-width:0;flex:1;flex-direction:column;gap:4px}.products strong{white-space:nowrap;overflow:hidden;text-overflow:ellipsis;font-size:10px}.products span{color:var(--muted);font-size:8px}.products b{color:var(--brand);font-size:12px}.orders article{display:grid;grid-template-columns:1fr 150px 100px 80px;padding:12px;border-bottom:1px solid var(--line);font-size:10px}.orders article span{color:var(--muted);font-size:9px}@media(max-width:1000px){.hero{align-items:flex-start;flex-direction:column}.shop-card{display:none}.metrics{grid-template-columns:1fr 1fr}.products{grid-template-columns:1fr 1fr}}@media(max-width:620px){.metrics,.products{grid-template-columns:1fr}}
</style>
