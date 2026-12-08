<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Delete } from '@element-plus/icons-vue'
import { cartApi } from '../api'

const router = useRouter()
const loading = ref(true)
const items = ref([])
const selected = ref([])
const totalAmount = computed(() => items.value.filter(i => selected.value.includes(i.id)).reduce((sum, i) => sum + Number(i.subtotal), 0))
const selectedItems = computed(() => items.value.filter(i => selected.value.includes(i.id)))
const sameShop = computed(() => new Set(selectedItems.value.map(i => i.shopId)).size <= 1)

async function load() {
  loading.value = true
  try {
    items.value = await cartApi.list()
    selected.value = items.value.filter(i => i.available).map(i => i.id)
  } finally { loading.value = false }
}
async function update(item, value) { await cartApi.update(item.id, value); item.quantity = value; item.subtotal = Number(item.price) * value }
async function remove(item) {
  await ElMessageBox.confirm(`从购物车删除“${item.productName}”？`, '删除商品')
  await cartApi.remove(item.id)
  load()
}
function checkout() {
  if (!selected.value.length) return ElMessage.warning('请选择商品')
  if (!sameShop.value) return ElMessage.warning('一次只能结算同一店铺的商品')
  router.push({ path: '/checkout', query: { ids: selected.value.join(',') } })
}
onMounted(load)
</script>

<template>
  <div v-loading="loading">
    <div class="page-heading"><div><h1>购物车</h1><p>来自不同产地的家乡好物，确认后一起带回家。</p></div></div>
    <div v-if="items.length" class="cart-layout">
      <section class="panel cart-list">
        <div class="list-head"><el-checkbox :model-value="selected.length === items.length" @change="v => selected = v ? items.filter(i => i.available).map(i => i.id) : []">全选</el-checkbox><span>商品</span><span>单价</span><span>数量</span><span>小计</span><span></span></div>
        <article v-for="item in items" :key="item.id">
          <el-checkbox v-model="selected" :value="item.id" :disabled="!item.available" />
          <div class="product"><img :src="item.productImage" /><div><strong>{{ item.productName }}</strong><span>{{ item.shopName }}</span><small v-if="!item.available">商品已下架或库存不足</small></div></div>
          <b>¥{{ item.price }}</b>
          <el-input-number :model-value="item.quantity" :min="1" :max="Math.min(item.stock,99)" size="small" @change="v => update(item,v)" />
          <strong class="subtotal">¥{{ item.subtotal }}</strong>
          <el-button link type="danger" :icon="Delete" @click="remove(item)">删除</el-button>
        </article>
      </section>
      <aside class="panel summary"><h3>结算信息</h3><div><span>已选商品</span><strong>{{ selected.length }} 件</strong></div><div><span>合计金额</span><strong class="total">¥{{ totalAmount.toFixed(2) }}</strong></div><p v-if="!sameShop">不同店铺的商品需要分开结算</p><el-button type="primary" :disabled="!sameShop || !selected.length" @click="checkout">去结算</el-button></aside>
    </div>
    <el-empty v-else description="购物车还是空的"><el-button type="primary" @click="router.push('/shop')">去发现家乡好物</el-button></el-empty>
  </div>
</template>

<style scoped>
.cart-layout{display:grid;grid-template-columns:minmax(0,1fr) 280px;align-items:start;gap:18px}.cart-list{overflow:hidden}.list-head,.cart-list article{display:grid;grid-template-columns:32px minmax(240px,1fr) 90px 130px 100px 70px;align-items:center;gap:12px;padding:17px 20px}.list-head{color:var(--muted);background:#f4efe5;font-size:9px}.cart-list article{border-bottom:1px solid var(--line)}.cart-list article:last-child{border:0}.product{display:flex;align-items:center;gap:12px}.product img{width:65px;height:65px;border-radius: 2px;object-fit:cover;background:#eee}.product div{display:flex;flex-direction:column;gap:5px}.product strong{font-size:12px}.product span,.product small{color:var(--muted);font-size:9px}.product small{color:#bd5c3d}.cart-list article>b{font-size:11px}.subtotal{color:var(--brand);font-size:15px}.summary{padding:23px;position:sticky;top:105px}.summary h3{margin:0 0 20px;font-size:17px}.summary>div{display:flex;justify-content:space-between;margin:14px 0;font-size:11px}.total{color:var(--brand);font-size:22px}.summary p{color:#bd5c3d;font-size:9px}.summary .el-button{width:100%;height:43px;margin-top:15px}@media(max-width:1000px){.cart-layout{grid-template-columns:1fr}.summary{position:static}.list-head{display:none}.cart-list article{grid-template-columns:28px 1fr auto}.cart-list article>b{display:none}.cart-list article .el-input-number{grid-column:2}.subtotal{grid-column:3;grid-row:2}.cart-list article .el-button{grid-column:3;grid-row:1}}
.cart-layout { display: grid; grid-template-columns: minmax(0, 1fr) 318px; align-items: start; gap: 16px; }
.cart-list { overflow: hidden; padding: 0; border-radius: 16px; box-shadow: none; }
.list-head {
  display: grid;
  grid-template-columns: 74px minmax(0, 1fr) 82px 118px 86px 56px;
  align-items: center;
  gap: 10px;
  padding: 11px 18px;
  border-bottom: 1px solid var(--border);
  background: #fafafa;
  color: var(--muted);
  font-size: 11.5px;
}
.cart-list article {
  display: grid;
  grid-template-columns: 74px minmax(0, 1fr) 82px 118px 86px 56px;
  align-items: center;
  gap: 10px;
  padding: 14px 18px;
  border-bottom: 1px solid var(--border);
}
.cart-list article:last-child { border-bottom: 0; }
.product { display: flex; min-width: 0; align-items: center; gap: 12px; }
.product img { width: 56px; height: 56px; border-radius: 8px; object-fit: cover; background: var(--surface-2); }
.product div { display: flex; min-width: 0; flex-direction: column; }
.product strong { overflow: hidden; white-space: nowrap; text-overflow: ellipsis; font-size: 13px; font-weight: 600; }
.product span { color: var(--muted); font-size: 11.5px; }
.product small { color: var(--danger); font-size: 11px; }
.cart-list article > b { color: var(--text-2); font-size: 13px; font-weight: 500; }
.subtotal { color: var(--accent); font-size: 15px; font-weight: 600; }

.summary { position: sticky; top: 84px; padding: 20px; border-radius: 16px; box-shadow: none; }
.summary h3 { margin-bottom: 12px; font-size: 15px; font-weight: 600; }
.summary > div { display: flex; justify-content: space-between; padding: 7px 0; color: var(--muted); font-size: 12.5px; }
.summary > div strong { color: var(--text); font-weight: 600; }
.summary .total { color: var(--accent); font-size: 22px; font-weight: 600; letter-spacing: -.02em; }
.summary p { margin: 10px 0 0; color: var(--warning); font-size: 11.5px; }
.summary .el-button { width: 100%; height: 44px; margin-top: 14px; }

@media (max-width: 980px) { .cart-layout { grid-template-columns: 1fr; } .summary { position: static; } }
@media (max-width: 760px) {
  .list-head { display: none; }
  .cart-list article { display: flex; flex-wrap: wrap; gap: 10px 12px; }
  .cart-list article .product { flex: 1 1 190px; }
  .subtotal { margin-left: auto; }
}
</style>
