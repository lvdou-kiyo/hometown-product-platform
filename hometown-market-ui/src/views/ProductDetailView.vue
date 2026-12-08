<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ShoppingCart, Van } from '@element-plus/icons-vue'
import { cartApi, productApi } from '../api'
import { formatDate } from '../utils/format'

const route = useRoute()
const router = useRouter()
const loading = ref(true)
const product = ref(null)
const reviews = ref([])
const quantity = ref(1)
const activeImage = ref('')
const canBuy = computed(() => product.value?.status === 'ON_SALE' && product.value?.stock > 0)

async function load() {
  loading.value = true
  try {
    const [detail, reviewList] = await Promise.all([productApi.detail(route.params.id), productApi.reviews(route.params.id)])
    product.value = detail
    reviews.value = reviewList || []
    activeImage.value = detail.mainImage || detail.images?.[0]
  } finally { loading.value = false }
}
async function addCart() {
  if (!canBuy.value) return
  await cartApi.add({ productId: product.value.id, quantity: quantity.value })
  ElMessage.success('已加入购物车')
}
onMounted(load)
</script>

<template>
  <div v-loading="loading">
    <template v-if="product">
      <div class="crumbs"><span @click="router.push('/shop')">全部商品</span> / {{ product.categoryName }}</div>
      <section class="detail">
        <div class="gallery"><div class="main-img"><img :src="activeImage" :alt="product.name" /></div><div v-if="product.images?.length > 1" class="thumbs"><img v-for="img in product.images" :key="img" :src="img" :class="{ active: activeImage === img }" @click="activeImage = img" /></div></div>
        <div class="info">
          <span class="origin">{{ product.origin }} · {{ product.shopName }}</span>
          <h1>{{ product.name }}</h1><p class="subtitle">{{ product.subtitle }}</p>
          <div class="price-box"><strong>¥{{ product.price }}</strong><del v-if="product.originalPrice">¥{{ product.originalPrice }}</del><span>已售 {{ product.sales }} 件</span></div>
          <div class="feature"><el-icon><Van /></el-icon><div><strong>产地商家直发</strong><span>库存 {{ product.stock }} 件 · 下单后由认证商家发货</span></div></div>
          <div class="quantity"><span>购买数量</span><el-input-number v-model="quantity" :min="1" :max="Math.min(product.stock,99)" /></div>
          <div class="actions"><el-button size="large" :icon="ShoppingCart" :disabled="!canBuy" @click="addCart">加入购物车</el-button><el-button size="large" type="primary" :disabled="!canBuy" @click="addCart().then(() => router.push('/cart'))">立即购买</el-button></div>
          <p v-if="!canBuy" class="unavailable">商品已下架或库存不足</p>
        </div>
      </section>
      <div class="content-grid">
        <section class="panel description"><h2>商品故事</h2><p>{{ product.description }}</p><div class="origin-card"><span>产地</span><strong>{{ product.origin }}</strong><small>由 {{ product.shopName }} 提供</small></div></section>
        <section class="panel reviews"><div class="heading"><h2>买家评价</h2><span>{{ reviews.length }} 条</span></div><div v-for="item in reviews" :key="item.id" class="review"><div><strong>{{ item.buyerName }}</strong><el-rate :model-value="item.score" disabled /></div><p>{{ item.content || '买家未填写文字评价' }}</p><small>{{ formatDate(item.createdAt) }}</small></div><el-empty v-if="!reviews.length" description="暂无评价" /></section>
      </div>
    </template>
  </div>
</template>

<style scoped>
.crumbs{margin-bottom:18px;color:var(--muted);font-size:10px}.crumbs span{color:var(--brand);cursor:pointer}.detail{display:grid;grid-template-columns:minmax(380px,1fr) minmax(380px,.9fr);gap:34px;padding:30px;border:1px solid var(--line);border-radius: 2px;background:var(--panel)}.gallery{min-width:0}.main-img{height:430px;overflow:hidden;border-radius: 2px;background:#eee4d3}.main-img img{width:100%;height:100%;object-fit:cover}.thumbs{display:flex;gap:8px;margin-top:10px}.thumbs img{width:64px;height:64px;border:2px solid transparent;border-radius: 2px;object-fit:cover;cursor:pointer}.thumbs img.active{border-color:var(--brand)}.info{padding:8px 5px}.origin{color:#9b7255;font-size:10px}.info h1{margin:10px 0;font-size:34px;line-height:1.25}.subtitle{color:var(--muted);font-size:12px}.price-box{display:flex;align-items:baseline;gap:10px;margin:24px 0;padding:18px;border-radius: 2px;background:#f6ede1}.price-box strong{color:var(--brand);font-size:34px}.price-box del{color:#a99;font-size:12px}.price-box span{margin-left:auto;color:#8c7b67;font-size:10px}.feature{display:flex;gap:10px;padding:14px 0;border-top:1px solid var(--line);border-bottom:1px solid var(--line)}.feature .el-icon{color:var(--forest);font-size:22px}.feature div{display:flex;flex-direction:column;gap:4px}.feature strong{font-size:12px}.feature span{color:var(--muted);font-size:9px}.quantity{display:flex;align-items:center;gap:18px;margin:24px 0;font-size:11px}.actions{display:flex;gap:9px}.actions .el-button{flex:1;height:46px}.unavailable{color:#bf5c3d;font-size:10px}.content-grid{display:grid;grid-template-columns:1fr 380px;gap:18px;margin-top:18px}.description,.reviews{padding:25px}.description h2{margin:0 0 18px;font-size:18px}.description>p{color:#596557;font-size:13px;line-height:2;white-space:pre-wrap}.origin-card{display:flex;margin-top:22px;padding:17px;border-radius: 2px;flex-direction:column;gap:5px;background:#f2eee4}.origin-card span,.origin-card small{color:#938b7c;font-size:9px}.origin-card strong{font-family:serif;font-size:21px}.heading{display:flex;align-items:center;justify-content:space-between;margin-bottom:14px}.heading h2{margin:0;font-size:18px}.heading span{color:var(--muted);font-size:9px}.review{padding:15px 0;border-bottom:1px solid var(--line)}.review>div{display:flex;align-items:center;justify-content:space-between}.review strong{font-size:11px}.review :deep(.el-rate__icon){font-size:13px}.review p{color:#596557;font-size:11px;line-height:1.7}.review small{color:#aaa;font-size:8px}@media(max-width:1000px){.detail,.content-grid{grid-template-columns:1fr}.main-img{height:360px}}
.crumbs { margin-bottom: 14px; color: var(--muted); font-size: 12px; }
.crumbs span { cursor: pointer; }
.crumbs span:hover { color: var(--accent); }

.detail {
  display: grid;
  grid-template-columns: minmax(0, 1.05fr) minmax(0, .95fr);
  gap: 34px;
  padding: 24px;
  border: 1px solid var(--border);
  border-radius: 16px;
  background: #fff;
  box-shadow: var(--shadow-xs);
}
.main-img { overflow: hidden; border-radius: 12px; background: var(--surface-2); aspect-ratio: 1 / 1; }
.main-img img { width: 100%; height: 100%; object-fit: cover; }
.thumbs { display: flex; gap: 8px; margin-top: 10px; }
.thumbs img {
  width: 62px;
  height: 62px;
  border: 1px solid var(--border);
  border-radius: 8px;
  object-fit: cover;
  cursor: pointer;
}
.thumbs img.active { border-color: var(--accent); box-shadow: 0 0 0 2px var(--accent-soft); }

.info { display: flex; flex-direction: column; }
.info .origin { color: var(--muted); font-size: 12px; }
.info h1 { margin: 8px 0 6px; font-size: 26px; font-weight: 600; letter-spacing: -.025em; line-height: 1.3; }
.info .subtitle { margin: 0; color: var(--muted); font-size: 13px; }
.price-box {
  display: flex;
  align-items: baseline;
  gap: 10px;
  margin: 18px 0;
  padding: 16px 18px;
  border-radius: 12px;
  background: var(--accent-soft);
}
.price-box strong { color: var(--accent); font-size: 30px; font-weight: 600; letter-spacing: -.03em; }
.price-box del { color: var(--muted-2); font-size: 12px; }
.price-box span { margin-left: auto; color: var(--muted); font-size: 12px; }
.feature {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  padding: 14px 0;
  border-top: 1px solid var(--border);
  border-bottom: 1px solid var(--border);
  color: var(--muted);
}
.feature strong { display: block; color: var(--text-2); font-size: 12.5px; font-weight: 600; }
.feature span { font-size: 11.5px; }
.quantity { display: flex; align-items: center; justify-content: space-between; padding: 16px 0; }
.quantity > span { color: var(--text-2); font-size: 12.5px; }
.actions { display: grid; grid-template-columns: 1fr 1fr; gap: 10px; margin-top: auto; }
.actions .el-button { width: 100%; height: 44px; margin: 0; }
.unavailable { margin: 12px 0 0; color: var(--danger); font-size: 12px; }

.content-grid { display: grid; grid-template-columns: 1.45fr 1fr; gap: 16px; margin-top: 16px; }
.description, .reviews { padding: 22px; border-radius: 16px; box-shadow: none; }
.description h2, .reviews h2 { margin-bottom: 12px; font-size: 16px; font-weight: 600; }
.description > p { margin: 0; color: var(--text-2); font-size: 13px; line-height: 1.9; }
.origin-card { margin-top: 18px; padding: 14px 16px; border-radius: 12px; background: var(--surface-2); }
.origin-card span { color: var(--muted); font-size: 11px; }
.origin-card strong { display: block; margin: 2px 0; font-size: 17px; }
.origin-card small { color: var(--muted-2); font-size: 11.5px; }
.reviews .heading { display: flex; align-items: baseline; justify-content: space-between; }
.reviews .heading span { color: var(--muted); font-size: 12px; }
.review { padding: 14px 0; border-top: 1px solid var(--border); }
.review:first-of-type { border-top: 0; }
.review strong { font-size: 12.5px; }
.review p { margin: 6px 0; color: var(--text-2); font-size: 12.5px; line-height: 1.8; }
.review small { color: var(--muted-2); font-size: 11px; }

@media (max-width: 980px) {
  .detail { grid-template-columns: 1fr; gap: 22px; padding: 18px; }
  .content-grid { grid-template-columns: 1fr; }
}
@media (max-width: 560px) {
  .info h1 { font-size: 21px; }
  .price-box strong { font-size: 25px; }
  .actions { grid-template-columns: 1fr; }
}
</style>
