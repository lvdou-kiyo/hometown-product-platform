<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Location, Search } from '@element-plus/icons-vue'
import { categoryApi, productApi } from '../api'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const rows = ref([])
const total = ref(0)
const categories = ref([])
const query = reactive({
  page: 1,
  size: 12,
  keyword: route.query.keyword ? String(route.query.keyword) : '',
  categoryId: route.query.categoryId ? Number(route.query.categoryId) : null,
  sort: 'new',
})

const currentCategory = computed(
  () => categories.value.find((c) => c.id === query.categoryId)?.name || ''
)

/** 页头文案随筛选状态变化，避免空泛 */
const heading = computed(() => {
  if (query.keyword) return `“${query.keyword}” 的搜索结果`
  if (currentCategory.value) return currentCategory.value
  return '发现家乡特产'
})
const subheading = computed(() => {
  if (query.keyword) return `在 ${total.value} 件好物里，看看有没有你要的那个味道。`
  if (currentCategory.value) return `这一类共有 ${total.value} 件，每一件都标着产地。`
  return `共 ${total.value} 件产地直供的好物，来自 6 个省市。`
})

async function load() {
  loading.value = true
  try {
    const data = await productApi.page({ ...query, categoryId: query.categoryId || undefined })
    // 同一张实物图只展示一次，避免列表里出现重复商品图
    const seen = new Set()
    rows.value = (data.records || []).filter((p) => {
      if (!p.mainImage) return true
      if (seen.has(p.mainImage)) return false
      seen.add(p.mainImage)
      return true
    })
    total.value = data.total || 0
  } finally {
    loading.value = false
  }
}
function search() { query.page = 1; load() }
function pickCategory(id) {
  query.categoryId = query.categoryId === id ? null : id
  query.page = 1
  load()
}
onMounted(async () => { categories.value = await categoryApi.list(); load() })
</script>

<template>
  <div class="shop">
    <!-- ══════════ 页头 ══════════ -->
    <header class="shop-head">
      <div>
        <h1>{{ heading }}</h1>
        <p>{{ subheading }}</p>
      </div>
    </header>

    <!-- ══════════ 筛选条 ══════════ -->
    <section class="filter">
      <el-input
        v-model="query.keyword"
        :prefix-icon="Search"
        clearable
        placeholder="搜索商品或产地"
        @keyup.enter="search"
        @clear="search"
      />
      <el-select v-model="query.sort" style="width: 132px" @change="search">
        <el-option value="new" label="最新上架" />
        <el-option value="sales" label="销量优先" />
        <el-option value="priceAsc" label="价格从低到高" />
        <el-option value="priceDesc" label="价格从高到低" />
      </el-select>
      <el-button type="primary" @click="search">搜索</el-button>
      <span class="filter-count">共 <b>{{ total }}</b> 件</span>
    </section>

    <!-- ══════════ 分类胶囊 ══════════ -->
    <nav class="chips">
      <button :class="{ on: !query.categoryId }" @click="pickCategory(null)">全部</button>
      <button
        v-for="c in categories"
        :key="c.id"
        :class="{ on: query.categoryId === c.id }"
        @click="pickCategory(c.id)"
      >
        {{ c.name }}
      </button>
    </nav>

    <!-- ══════════ 商品网格 ══════════ -->
    <div v-loading="loading" class="grid">
      <article v-for="item in rows" :key="item.id" @click="router.push(`/products/${item.id}`)">
        <div class="thumb">
          <img :src="item.mainImage" :alt="item.name" loading="lazy" />
          <span v-if="item.sales >= 50" class="hot">热卖</span>
        </div>
        <div class="info">
          <div class="origin">
            <el-icon><Location /></el-icon>{{ item.origin }}
          </div>
          <h3>{{ item.name }}</h3>
          <p class="sub">{{ item.subtitle }}</p>
          <div class="foot">
            <span class="price hm-price"><small>¥</small>{{ item.price }}</span>
            <span class="shop-name">{{ item.shopName }}</span>
          </div>
          <div class="sold-line">{{ item.sales || 0 }} 人已购</div>
        </div>
      </article>
    </div>

    <el-empty v-if="!loading && !rows.length" description="没有找到相关好物，换个词试试" />

    <div class="pagination-bar">
      <el-pagination
        v-model:current-page="query.page"
        :page-size="query.size"
        background
        layout="prev,pager,next,total"
        :total="total"
        @current-change="load"
      />
    </div>
  </div>
</template>

<style scoped>
.shop { display: flex; flex-direction: column; gap: 14px; }

/* ══════════ 页头 ══════════ */
.shop-head h1 {
  margin: 0 0 5px;
  font-size: 23px;
  font-weight: 700;
  letter-spacing: -0.02em;
}
.shop-head p { margin: 0; color: var(--muted); font-size: 12.5px; }

/* ══════════ 筛选条 ══════════ */
.filter {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 9px;
  padding: 12px 14px;
  border: 1px solid var(--border);
  border-radius: var(--r-lg);
  background: var(--surface);
}
.filter .el-input { width: 268px; }
.filter-count { margin-left: auto; color: var(--muted); font-size: 12px; }
.filter-count b { color: var(--green-700); font-size: 13px; }

/* ══════════ 分类胶囊 ══════════ */
.chips { display: flex; flex-wrap: wrap; gap: 7px; }
.chips button {
  height: 28px;
  padding: 0 13px;
  border: 1px solid var(--border);
  border-radius: 999px;
  background: var(--surface);
  color: var(--text-2);
  font-size: 12.5px;
  cursor: pointer;
  transition: all 0.15s ease;
}
.chips button:hover {
  border-color: var(--green-300);
  color: var(--green-800);
  background: var(--green-50);
}
.chips button.on {
  border-color: var(--green-600);
  background: var(--green-600);
  color: #fff;
  font-weight: 600;
}

/* ══════════ 网格 ══════════ */
.grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 14px;
}
.grid article {
  display: flex;
  overflow: hidden;
  border: 1px solid var(--border);
  border-radius: var(--r-lg);
  flex-direction: column;
  background: var(--surface);
  cursor: pointer;
  transition: transform 0.16s ease, box-shadow 0.16s ease, border-color 0.16s ease;
}
.grid article:hover {
  border-color: var(--green-200);
  transform: translateY(-2px);
  box-shadow: var(--shadow-md);
}

.thumb { position: relative; height: 176px; overflow: hidden; background: var(--surface-2); }
.thumb img { width: 100%; height: 100%; object-fit: cover; transition: transform 0.35s ease; }
.grid article:hover .thumb img { transform: scale(1.04); }
.hot {
  position: absolute;
  left: 8px;
  top: 8px;
  padding: 2px 7px;
  border-radius: 5px;
  background: var(--orange-600);
  color: #fff;
  font-size: 10.5px;
  font-weight: 600;
}

.info { display: flex; flex: 1; padding: 11px 13px 12px; flex-direction: column; }
.origin {
  display: inline-flex;
  align-items: center;
  gap: 3px;
  color: var(--green-700);
  font-size: 11px;
  font-weight: 500;
}
.origin .el-icon { font-size: 11px; }
.info h3 {
  overflow: hidden;
  margin: 5px 0 3px;
  font-size: 13.5px;
  font-weight: 600;
  white-space: nowrap;
  text-overflow: ellipsis;
}
.sub {
  overflow: hidden;
  margin: 0 0 10px;
  color: var(--muted-2);
  font-size: 11.5px;
  white-space: nowrap;
  text-overflow: ellipsis;
}
.foot {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  gap: 8px;
  margin-top: auto;
  padding-top: 9px;
  border-top: 1px solid var(--surface-3);
}
.foot .price { font-size: 17px; }
.shop-name {
  overflow: hidden;
  color: var(--muted-2);
  font-size: 11px;
  white-space: nowrap;
  text-overflow: ellipsis;
}
.sold-line { margin-top: 4px; color: var(--muted-2); font-size: 10.5px; }

/* ══════════ 响应式 ══════════ */
@media (max-width: 1240px) { .grid { grid-template-columns: repeat(3, minmax(0, 1fr)); } }
@media (max-width: 900px) {
  .grid { grid-template-columns: repeat(2, minmax(0, 1fr)); }
  .filter .el-input { width: 100%; }
  .filter-count { margin-left: 0; }
}
@media (max-width: 520px) {
  .grid { grid-template-columns: 1fr; }
  .thumb { height: 200px; }
}
</style>