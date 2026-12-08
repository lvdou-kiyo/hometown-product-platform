<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Location } from '@element-plus/icons-vue'
import { addressApi, cartApi, orderApi } from '../api'

const route = useRoute()
const router = useRouter()
const loading = ref(true)
const submitting = ref(false)
const cartItems = ref([])
const addresses = ref([])
const addressId = ref(null)
const remark = ref('')
const ids = computed(() => String(route.query.ids || '').split(',').filter(Boolean).map(Number))
const selected = computed(() => cartItems.value.filter(i => ids.value.includes(i.id)))
const total = computed(() => selected.value.reduce((sum, i) => sum + Number(i.subtotal), 0))

async function submit() {
  if (!addressId.value) return ElMessage.warning('请选择收货地址')
  submitting.value = true
  try {
    const order = await orderApi.checkout({ cartItemIds: ids.value, addressId: addressId.value, remark: remark.value })
    ElMessage.success('订单创建成功')
    router.replace(`/orders/${order.id}`)
  } finally { submitting.value = false }
}
onMounted(async () => {
  try {
    const [cart, addr] = await Promise.all([cartApi.list(), addressApi.list()])
    cartItems.value = cart
    addresses.value = addr
    addressId.value = addr.find(i => i.defaultFlag)?.id || addr[0]?.id || null
  } finally { loading.value = false }
})
</script>

<template>
  <div v-loading="loading">
    <div class="page-heading"><div><h1>确认订单</h1><p>确认收货信息与商品数量后，创建待付款订单。</p></div></div>
    <div class="layout">
      <section class="panel body">
        <h2>收货地址</h2>
        <el-radio-group v-model="addressId" class="addresses">
          <el-radio v-for="addr in addresses" :key="addr.id" :value="addr.id" border>
            <div class="addr"><strong>{{ addr.receiverName }} {{ addr.phone }}</strong><span>{{ addr.fullAddress }}</span></div>
          </el-radio>
        </el-radio-group>
        <el-button v-if="!addresses.length" @click="router.push('/addresses')">新增收货地址</el-button>
        <h2 class="section-title">商品清单</h2>
        <article v-for="item in selected" :key="item.id" class="item"><img :src="item.productImage" /><div><strong>{{ item.productName }}</strong><span>{{ item.shopName }}</span></div><p>×{{ item.quantity }}</p><b>¥{{ item.subtotal }}</b></article>
        <h2 class="section-title">订单备注</h2>
        <el-input v-model="remark" type="textarea" :rows="3" maxlength="255" placeholder="选填，例如希望的发货时间" />
      </section>
      <aside class="panel summary"><h3>订单汇总</h3><div><span>商品件数</span><strong>{{ selected.reduce((s,i)=>s+i.quantity,0) }} 件</strong></div><div><span>配送费</span><strong>¥0.00</strong></div><div><span>应付金额</span><strong class="total">¥{{ total.toFixed(2) }}</strong></div><el-button type="primary" :loading="submitting" @click="submit">提交订单</el-button><p><el-icon><Location /></el-icon>订单提交后请及时完成模拟付款</p></aside>
    </div>
  </div>
</template>

<style scoped>
.layout{display:grid;grid-template-columns:minmax(0,1fr) 290px;gap:18px;align-items:start}.body{padding:25px}.body h2{margin:0 0 15px;font-size:16px}.section-title{margin-top:28px!important;padding-top:24px;border-top:1px solid var(--line)}.addresses{display:flex;flex-direction:column;align-items:stretch;gap:9px}.addresses :deep(.el-radio){height:auto;margin:0;padding:14px}.addr{display:flex;flex-direction:column;gap:5px}.addr strong{font-size:11px}.addr span{white-space:normal;color:var(--muted);font-size:9px}.item{display:flex;align-items:center;gap:12px;padding:12px 0;border-bottom:1px solid var(--line)}.item img{width:58px;height:58px;border-radius: 2px;object-fit:cover}.item div{display:flex;flex:1;flex-direction:column;gap:4px}.item strong{font-size:11px}.item span{color:var(--muted);font-size:8px}.item p{color:var(--muted);font-size:10px}.item b{font-size:13px}.summary{padding:23px;position:sticky;top:105px}.summary h3{margin:0 0 20px;font-size:16px}.summary>div{display:flex;justify-content:space-between;margin:13px 0;font-size:10px}.total{color:var(--brand);font-size:22px}.summary .el-button{width:100%;height:43px;margin-top:14px}.summary p{display:flex;align-items:center;gap:4px;color:var(--muted);font-size:8px;line-height:1.6}@media(max-width:880px){.layout{grid-template-columns:1fr}.summary{position:static}}
</style>
