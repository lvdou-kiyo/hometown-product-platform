<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { orderApi } from '../api'
import { formatDate, orderStatusLabels, orderStatusTypes } from '../utils/format'

const route = useRoute()
const router = useRouter()
const loading = ref(true)
const order = ref(null)
const reviewVisible = ref(false)
const currentItem = ref(null)
const reviewForm = reactive({ score: 5, content: '' })

async function load() {
  loading.value = true
  try { order.value = await orderApi.detail(route.params.id) } finally { loading.value = false }
}
async function pay() { await orderApi.pay(order.value.id); ElMessage.success('模拟支付成功'); load() }
async function cancel() { await orderApi.cancel(order.value.id); ElMessage.success('订单已取消'); load() }
async function confirm() { await orderApi.confirm(order.value.id); ElMessage.success('已确认收货'); load() }
function openReview(item) { currentItem.value = item; reviewForm.score = 5; reviewForm.content = ''; reviewVisible.value = true }
async function submitReview() {
  await orderApi.review(order.value.id, { orderItemId: currentItem.value.id, ...reviewForm })
  ElMessage.success('评价成功'); reviewVisible.value = false; load()
}
onMounted(load)
</script>

<template>
  <div v-loading="loading">
    <template v-if="order">
      <div class="page-heading"><div><h1>订单详情</h1><p>订单号 {{ order.orderNo }} · {{ formatDate(order.createdAt) }}</p></div><el-tag size="large" :type="orderStatusTypes[order.status]">{{ orderStatusLabels[order.status] }}</el-tag></div>
      <section class="panel status-bar"><div class="status-icon">{{ order.status === 'COMPLETED' ? '✓' : order.status === 'CANCELLED' ? '×' : '…' }}</div><div><h2>{{ orderStatusLabels[order.status] }}</h2><p v-if="order.status==='PENDING_PAYMENT'">请完成模拟付款，商家才会开始处理。</p><p v-else-if="order.status==='PAID'">商家正在备货，请耐心等待。</p><p v-else-if="order.status==='SHIPPED'">商品已发出，物流单号：{{ order.trackingNo }}</p><p v-else-if="order.status==='COMPLETED'">交易已完成，感谢支持家乡好物。</p><p v-else>订单已关闭。</p></div><div class="actions"><el-button v-if="order.canCancel" @click="cancel">取消订单</el-button><el-button v-if="order.canPay" type="primary" @click="pay">模拟付款</el-button><el-button v-if="order.canConfirm" type="primary" @click="confirm">确认收货</el-button></div></section>
      <div class="grid">
        <div>
          <section class="panel items"><h2>{{ order.shopName }}</h2><article v-for="item in order.items" :key="item.id"><img :src="item.productImage" /><div><strong>{{ item.productName }}</strong><span>¥{{ item.price }} × {{ item.quantity }}</span></div><b>¥{{ item.subtotal }}</b><el-button v-if="order.canReview && !item.reviewed" link type="primary" @click="openReview(item)">评价</el-button><el-tag v-else-if="item.reviewed" size="small" effect="plain">已评价</el-tag></article></section>
          <section class="panel address"><h2>收货信息</h2><div><span>收货人</span><strong>{{ order.receiverName }} {{ order.receiverPhone }}</strong></div><div><span>收货地址</span><strong>{{ order.receiverAddress }}</strong></div><div><span>订单备注</span><strong>{{ order.remark || '无' }}</strong></div></section>
        </div>
        <aside class="panel summary"><h2>订单信息</h2><div><span>订单号</span><strong>{{ order.orderNo }}</strong></div><div><span>下单时间</span><strong>{{ formatDate(order.createdAt) }}</strong></div><div><span>付款时间</span><strong>{{ formatDate(order.paymentTime) }}</strong></div><div><span>发货时间</span><strong>{{ formatDate(order.shippingTime) }}</strong></div><div class="amount"><span>订单金额</span><strong>¥{{ order.totalAmount }}</strong></div><el-button @click="router.push('/orders')">返回订单列表</el-button></aside>
      </div>
    </template>
    <el-dialog v-model="reviewVisible" title="评价家乡好物" width="480px"><div class="review-product">{{ currentItem?.productName }}</div><el-form label-position="top"><el-form-item label="商品评分"><el-rate v-model="reviewForm.score" show-score /></el-form-item><el-form-item label="评价内容"><el-input v-model="reviewForm.content" type="textarea" :rows="4" maxlength="500" show-word-limit /></el-form-item></el-form><template #footer><el-button @click="reviewVisible=false">取消</el-button><el-button type="primary" @click="submitReview">提交评价</el-button></template></el-dialog>
  </div>
</template>

<style scoped>
.status-bar{display:flex;align-items:center;gap:16px;padding:22px 25px;margin-bottom:17px}.status-icon{display:grid;width:48px;height:48px;place-items:center;border-radius:50%;color:white;background:var(--forest);font-size:24px}.status-bar>div:nth-child(2){flex:1}.status-bar h2{margin:0 0 5px;font-size:18px}.status-bar p{margin:0;color:var(--muted);font-size:10px}.actions{display:flex;gap:7px}.grid{display:grid;grid-template-columns:1fr 300px;gap:17px;align-items:start}.items,.address,.summary{padding:23px}.items h2,.address h2,.summary h2{margin:0 0 18px;font-size:16px}.items article{display:flex;align-items:center;gap:12px;padding:12px 0;border-bottom:1px solid var(--line)}.items article img{width:67px;height:67px;border-radius: 2px;object-fit:cover}.items article div{display:flex;flex:1;flex-direction:column;gap:5px}.items article strong{font-size:11px}.items article span{color:var(--muted);font-size:9px}.items article>b{font-size:13px}.address{margin-top:17px}.address div{display:flex;margin:12px 0;gap:15px}.address span{width:65px;color:var(--muted);font-size:9px}.address strong{font-size:10px}.summary{position:sticky;top:105px}.summary>div{display:flex;justify-content:space-between;margin:13px 0;gap:15px;font-size:9px}.summary span{color:var(--muted)}.summary strong{text-align:right}.summary .amount{margin-top:20px;padding-top:17px;border-top:1px solid var(--line)}.summary .amount strong{color:var(--brand);font-size:22px}.summary .el-button{width:100%;margin-top:14px}.review-product{padding:12px;margin-bottom:15px;border-radius:8px;background:#f5f0e7;font-size:11px}@media(max-width:850px){.grid{grid-template-columns:1fr}.summary{position:static}.status-bar{align-items:flex-start;flex-wrap:wrap}}
</style>
