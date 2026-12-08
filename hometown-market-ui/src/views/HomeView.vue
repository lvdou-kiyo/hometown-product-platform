<script setup>
import { computed, onBeforeUnmount, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ArrowRight, Location, Search } from '@element-plus/icons-vue'
import { categoryApi, productApi } from '../api'

const router = useRouter()
const categories = ref([])
const products = ref([])
const loading = ref(true)
const keyword = ref('')

/** 分类图标 */
const ICONS = [
  [/茶/, '🍵'], [/果|生鲜|鲜/, '🍊'], [/粮|米|面/, '🌾'],
  [/坚|干|零食|休/, '🥜'], [/蜜|蜂/, '🍯'], [/油|调味|酱/, '🧂'],
  [/手|工|艺|陶|瓷|绣|染/, '🧣'], [/肉|腊|鸡|鸭/, '🥩'], [/饼|糕|点/, '🥮'],
  [/药|参|花/, '🌿'], [/酒/, '🍶'],
]
const catIcon = (n) => ICONS.find(([re]) => re.test(n || ''))?.[1] ?? '🌿'

const displayCats = computed(() => categories.value.slice(0, 8))

/** 头条：销量最高的一件 */
const headline = computed(() =>
  [...products.value].sort((a, b) => (b.sales || 0) - (a.sales || 0))[0]
)
/** 销量榜前三 */
const top3 = computed(() =>
  [...products.value]
    .sort((a, b) => (b.sales || 0) - (a.sales || 0))
    .slice(0, 3)
)

/** 其余商品 */
const rest = computed(() => {
  const h = headline.value
  const used = new Set(h?.mainImage ? [h.mainImage] : [])
  const out = []
  // 按销量遍历，同一张实物图只保留一次，避免列表出现两张相同图片
  for (const p of [...products.value].sort((a, b) => (b.sales || 0) - (a.sales || 0))) {
    if (p.id === h?.id) continue
    if (p.mainImage && used.has(p.mainImage)) continue
    if (p.mainImage) used.add(p.mainImage)
    out.push(p)
    if (out.length === 8) break
  }
  return out
})

/** 产地故事：从真实商品中提取产地与卖点 */
const stories = computed(() => {
  const seen = new Set()
  const out = []
  for (const p of products.value) {
    if (!p.origin || seen.has(p.origin)) continue
    seen.add(p.origin)
    out.push({
      id: p.id,
      origin: p.origin,
      name: p.name,
      desc: p.description || p.subtitle || '',
      year: p.sales || 0,
    })
    if (out.length === 4) break
  }
  return out
})

/** 开场轮播：三张暖调山水实景，配对应的短句 */
const slides = [
  {
    img: 'https://images.unsplash.com/photo-1500534314209-a25ddb2bd429?w=1800&q=80',
    pos: 'center 46%',
    kicker: 'ORIGIN · STORY · CRAFT',
    title: '山海之间，\n总有人在为你守着时令。',
    desc: '信阳的茶农在清明前采摘第一茬嫩芽，大理的白族阿妈把板蓝根泡进染缸，西峡的香菇要在椴木上慢慢长够一百天。',
  },
  {
    img: 'https://images.unsplash.com/photo-1476514525535-07fb3b4ae5f1?w=1800&q=80',
    pos: 'center 52%',
    kicker: 'FROM THE FIELD TO YOUR TABLE',
    title: '好山好水，\n养出一方好味道。',
    desc: '一片水域养一方人，一座山决定一个季节。我们把这些看不见的水土，装进每一件寄出去的包裹。',
  },
  {
    img: 'https://images.unsplash.com/photo-1500382017468-9049fed747ef?w=1800&q=80',
    pos: 'center 58%',
    kicker: 'HARVEST · SEASONS',
    title: '该熟的时候，\n才肯让你尝到。',
    desc: '不催熟，不抢早，不打蜡。等它自己长到时候，甜是自然甜，香也是自然香。',
  },
]
const slideIdx = ref(0)
const current = computed(() => slides[slideIdx.value])
let slideTimer = null

function goSlide(i) {
  slideIdx.value = i
  restartSlides()
}
function nextSlide() { slideIdx.value = (slideIdx.value + 1) % slides.length }
function restartSlides() {
  if (slideTimer) clearInterval(slideTimer)
  slideTimer = setInterval(nextSlide, 6000)
}

const totalSales = computed(() => products.value.reduce((s, p) => s + (p.sales || 0), 0))

function goSearch() {
  const k = keyword.value.trim()
  router.push(k ? { path: '/shop', query: { keyword: k } } : '/shop')
}

onMounted(async () => {
  restartSlides()
  try {
    const [cats, page] = await Promise.all([
      categoryApi.list(),
      productApi.page({ page: 1, size: 60, sort: 'sales' }),
    ])
    categories.value = cats || []
    products.value = page.records || []
  } finally {
    loading.value = false
  }
})
onBeforeUnmount(() => { if (slideTimer) clearInterval(slideTimer) })
</script>

<template>
  <div class="home">
    <!-- ══════════ 一句话开场：整幅图文 ══════════ -->
    <section class="opening">
      <div
        v-for="(s, i) in slides"
        :key="i"
        class="opening-bg"
        :class="{ on: i === slideIdx }"
        :style="{ backgroundImage: `url('${s.img}')`, backgroundPosition: s.pos }"
      ></div>
      <div class="opening-shade"></div>
      <div class="opening-inner">
        <span class="opening-eyebrow">{{ current.kicker }}</span>
        <h1>{{ current.title }}</h1>
        <p>{{ current.desc }}</p>

        <div class="opening-search">
          <el-input
            v-model="keyword"
            size="large"
            placeholder="搜索一件好物，或一个你牵挂的地方"
            @keyup.enter="goSearch"
          >
            <template #prefix><el-icon><Search /></el-icon></template>
          </el-input>
          <el-button type="primary" size="large" @click="goSearch">去找好物</el-button>
        </div>

        <div class="opening-meta">
          <span><b>{{ categories.length || 6 }}</b> 个特色分类</span>
          <span class="divider"></span>
          <span><b>{{ totalSales.toLocaleString() }}</b> 件已送达</span>
          <span class="divider"></span>
          <span><b>100%</b> 产地公示</span>
        </div>

        <div class="dots">
          <button
            v-for="(s, i) in slides"
            :key="i"
            :class="{ on: i === slideIdx }"
            :aria-label="`第 ${i + 1} 张`"
            @click="goSlide(i)"
          ></button>
        </div>
      </div>
    </section>

    <!-- ══════════ 分类导航 ══════════ -->
    <nav class="cats">
      <button
        v-for="c in displayCats"
        :key="c.id"
        class="cat"
        @click="router.push({ path: '/shop', query: { categoryId: c.id } })"
      >
        <span class="cat-ico">{{ catIcon(c.name) }}</span>
        <span class="cat-name">{{ c.name }}</span>
      </button>
    </nav>

    <!-- ══════════ 销量榜 Top3 ══════════ -->
    <section v-if="top3.length" class="rank">
      <div class="rank-head">
        <div>
          <h2>这个月，大家在买什么</h2>
          <p>按销量排出的前三名，每一件都来自真实的产地。</p>
        </div>
        <button class="rank-more" @click="router.push('/shop')">
          看完整榜单 <el-icon><ArrowRight /></el-icon>
        </button>
      </div>

      <div class="rank-list">
        <article
          v-for="(p, i) in top3"
          :key="p.id"
          class="rank-item"
          :class="`rank-item--${i + 1}`"
          @click="router.push(`/products/${p.id}`)"
        >
          <div class="rank-no">{{ String(i + 1).padStart(2, '0') }}</div>
          <div class="rank-img">
            <img :src="p.mainImage" :alt="p.name" />
          </div>
          <div class="rank-info">
            <div class="rank-origin">
              <el-icon><Location /></el-icon>{{ p.origin }}
            </div>
            <h3>{{ p.name }}</h3>
            <p class="rank-sub">{{ p.subtitle }}</p>
            <div class="rank-foot">
              <span class="price hm-price"><small>¥</small>{{ p.price }}</span>
              <span class="rank-sold">{{ p.sales }} 人已购</span>
            </div>
          </div>
        </article>
      </div>
    </section>

    <!-- ══════════ 产地故事（图文叙述） ══════════ -->
    <section v-if="stories.length" class="stories">
      <div class="stories-head">
        <h2>每一件好物，都有它的来处</h2>
        <p>我们把这些地方的名字，写在每一件商品上。</p>
      </div>
      <div class="story-grid">
        <article
          v-for="s in stories"
          :key="s.id"
          class="story"
          @click="router.push(`/products/${s.id}`)"
        >
          <div class="story-origin">
            <el-icon><Location /></el-icon>{{ s.origin }}
          </div>
          <h3>{{ s.name }}</h3>
          <p>{{ s.desc }}</p>
          <span class="story-more">看看来自这里的心意 <el-icon><ArrowRight /></el-icon></span>
        </article>
      </div>
    </section>

    <!-- ══════════ 商品列表 ══════════ -->
    <section class="goods">
      <div class="goods-head">
        <div>
          <h2>把家乡的味道带回家</h2>
          <p>每一件都来自真实的产地，库存、销量、评价全部公开。</p>
        </div>
        <button class="goods-more" @click="router.push('/shop')">
          浏览全部 <el-icon><ArrowRight /></el-icon>
        </button>
      </div>

      <div v-loading="loading" class="grid">
        <article
          v-for="item in rest"
          :key="item.id"
          class="card"
          @click="router.push(`/products/${item.id}`)"
        >
          <div class="card-img">
            <img :src="item.mainImage" :alt="item.name" loading="lazy" />
          </div>
          <div class="card-body">
            <h3>{{ item.name }}</h3>
            <p class="card-sub">{{ item.subtitle }}</p>
            <div class="card-foot">
              <span class="price hm-price"><small>¥</small>{{ item.price }}</span>
              <span class="card-sold">{{ item.sales }} 人已购</span>
            </div>
          </div>
        </article>
      </div>

      <el-empty v-if="!loading && !rest.length" description="暂无在售商品" />
    </section>

    <!-- ══════════ 结尾引言 ══════════ -->
    <section class="closing">
      <div class="closing-bg"></div>
      <div class="closing-shade"></div>
      <div class="closing-inner">
        <span class="closing-kicker">一方水土，一方味道</span>
        <p class="closing-quote">
        “所谓的家乡味，不过是你离家之后，<br />
        还能尝到的那一口熟悉。”
      </p>
        <el-button plain @click="router.push('/shop')">再看看别处的风味</el-button>
      </div>
    </section>
  </div>
</template>

<style scoped>
.home { display: flex; flex-direction: column; gap: 40px; }

/* ══════════ 开场大图 ══════════ */
.opening {
  position: relative;
  overflow: hidden;
  margin: -24px -30px 0;
  border-radius: 0 0 22px 22px;
}
.opening-bg {
  position: absolute;
  inset: 0;
  background-size: cover;
  background-repeat: no-repeat;
  opacity: 0;
  transform: scale(1.04);
  transition: opacity 1.1s ease, transform 7s ease-out;
}
.opening-bg.on { opacity: 1; transform: scale(1); }
.opening-shade {
  position: absolute;
  inset: 0;
  background: linear-gradient(
    100deg,
    rgba(46, 29, 16, 0.78) 0%,
    rgba(50, 32, 17, 0.62) 36%,
    rgba(56, 36, 19, 0.26) 66%,
    rgba(60, 39, 21, 0.06) 100%
  );
}
.opening-inner {
  position: relative;
  z-index: 2;
  max-width: 700px;
  padding: 54px 46px 48px;
  color: #fff;
}
.opening-eyebrow {
  display: inline-block;
  color: #f2d3a8;
  font-size: 10.5px;
  font-weight: 600;
  letter-spacing: 0.3em;
}
.opening h1 {
  margin: 18px 0 16px;
  white-space: pre-line;
  text-shadow: 0 2px 14px rgba(30, 18, 8, 0.42);
  color: #fff;
  font-size: clamp(28px, 3.1vw, 42px);
  font-weight: 700;
  line-height: 1.34;
  letter-spacing: -0.01em;
}
.opening p {
  max-width: 560px;
  white-space: pre-line;
  text-shadow: 0 1px 8px rgba(30, 18, 8, 0.35);
  margin: 0 0 26px;
  color: rgba(255, 255, 255, 0.76);
  font-size: 13.5px;
  line-height: 2.05;
}
.opening-search { display: flex; max-width: 500px; gap: 10px; }
.opening-search :deep(.el-input__wrapper) {
  height: 44px;
  border-radius: 999px;
  padding-left: 18px;
  box-shadow: none;
}
.opening-search :deep(.el-button) {
  height: 44px;
  min-width: 104px;
  border-radius: 999px;
  border-color: #fff;
  background: #fff;
  color: var(--green-800);
  font-weight: 600;
}
.opening-search :deep(.el-button:hover) {
  border-color: var(--orange-100);
  background: var(--orange-100);
  color: var(--green-900);
}
.dots { display: flex; gap: 7px; margin-top: 18px; }
.dots button {
  width: 24px;
  height: 3px;
  padding: 0;
  border: 0;
  border-radius: 2px;
  background: rgba(255, 246, 232, 0.34);
  cursor: pointer;
  transition: background 0.25s ease, width 0.25s ease;
}
.dots button.on { width: 34px; background: #fff8ee; }

.opening-meta {
  display: flex;
  align-items: center;
  gap: 14px;
  margin-top: 22px;
  color: rgba(255, 255, 255, 0.66);
  font-size: 12px;
}
.opening-meta b { color: #fff; font-size: 15px; font-weight: 700; margin-right: 3px; }
.opening-meta .divider { width: 1px; height: 11px; background: rgba(255, 255, 255, 0.22); }

/* ══════════ 分类 ══════════ */
.cats {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(96px, 1fr));
  gap: 6px;
  margin-top: -18px;
  padding: 8px;
  border: 1px solid var(--border);
  border-radius: var(--r-lg);
  background: var(--surface);
  box-shadow: var(--shadow-sm);
}
.cat {
  display: flex;
  align-items: center;
  gap: 7px;
  padding: 8px 9px;
  border: 0;
  border-radius: var(--r-sm);
  background: transparent;
  cursor: pointer;
  transition: background 0.15s ease;
}
.cat:hover { background: var(--green-50); }
.cat-ico {
  display: grid;
  width: 28px;
  height: 28px;
  flex: 0 0 auto;
  place-items: center;
  border-radius: 8px;
  background: var(--surface-2);
  font-size: 15px;
  line-height: 1;
}
.cat:hover .cat-ico { background: #fff; }
.cat-name {
  overflow: hidden;
  color: var(--text);
  font-size: 12.5px;
  font-weight: 500;
  white-space: nowrap;
  text-overflow: ellipsis;
}

/* ══════════ 销量榜 Top3 ══════════ */
.rank-head {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 14px;
}
.rank-head h2 { font-size: 21px; font-weight: 700; letter-spacing: -0.02em; }
.rank-head p { margin: 6px 0 0; color: var(--muted); font-size: 12.5px; }
.rank-more {
  display: inline-flex;
  flex: 0 0 auto;
  align-items: center;
  gap: 3px;
  padding: 6px 14px;
  border: 1px solid var(--border);
  border-radius: 999px;
  background: #fff;
  color: var(--green-800);
  font-size: 12.5px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.15s ease;
}
.rank-more:hover { border-color: var(--orange-300); background: var(--orange-50); }

.rank-list {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 12px;
}
.rank-item {
  position: relative;
  display: grid;
  overflow: hidden;
  grid-template-columns: 112px minmax(0, 1fr);
  border: 1px solid var(--border);
  border-radius: var(--r-lg);
  background: var(--surface);
  cursor: pointer;
  transition: transform 0.16s ease, box-shadow 0.16s ease, border-color 0.16s ease;
}
.rank-item:hover {
  border-color: var(--orange-200);
  transform: translateY(-2px);
  box-shadow: var(--shadow-md);
}
.rank-no {
  position: absolute;
  left: 0;
  top: 0;
  z-index: 2;
  display: grid;
  width: 34px;
  height: 34px;
  place-items: center;
  border-radius: 0 0 12px 0;
  color: #fff;
  font-size: 15px;
  font-weight: 800;
  letter-spacing: -0.02em;
}
.rank-item--1 .rank-no { background: linear-gradient(135deg, #d9a441, #b8801f); }
.rank-item--2 .rank-no { background: linear-gradient(135deg, #a8a8a8, #828282); }
.rank-item--3 .rank-no { background: linear-gradient(135deg, #c08457, #9d6239); }

.rank-img { overflow: hidden; background: var(--surface-2); }
.rank-img img { width: 100%; height: 100%; object-fit: cover; transition: transform 0.35s ease; }
.rank-item:hover .rank-img img { transform: scale(1.05); }

.rank-info {
  display: flex;
  min-width: 0;
  padding: 11px 13px 11px 12px;
  flex-direction: column;
  gap: 2px;
}
.rank-origin {
  display: inline-flex;
  align-items: center;
  gap: 3px;
  color: var(--green-700);
  font-size: 11px;
  font-weight: 500;
}
.rank-origin .el-icon { font-size: 11px; }
.rank-info h3 {
  overflow: hidden;
  margin: 1px 0 0;
  font-size: 14px;
  font-weight: 600;
  white-space: nowrap;
  text-overflow: ellipsis;
}
.rank-sub {
  overflow: hidden;
  margin: 0;
  color: var(--muted-2);
  font-size: 11.5px;
  white-space: nowrap;
  text-overflow: ellipsis;
}
.rank-foot {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  gap: 8px;
  margin-top: auto;
  padding-top: 8px;
  border-top: 1px solid var(--surface-3);
}
.rank-foot .price { font-size: 17px; }
.rank-sold { color: var(--muted-2); font-size: 10.5px; }

/* ══════════ 产地故事 ══════════ */
.stories-head { margin-bottom: 16px; }
.stories-head h2 { font-size: 21px; font-weight: 700; letter-spacing: -0.02em; }
.stories-head p { margin: 6px 0 0; color: var(--muted); font-size: 12.5px; }
.story-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(240px, 1fr));
  gap: 12px;
}
.story {
  padding: 16px 18px 14px;
  border: 1px solid var(--border);
  border-radius: var(--r-lg);
  background: var(--surface);
  cursor: pointer;
  transition: border-color 0.16s ease, box-shadow 0.16s ease, transform 0.16s ease;
}
.story:hover {
  border-color: var(--green-200);
  transform: translateY(-2px);
  box-shadow: var(--shadow-md);
}
.story-origin {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 2px 8px;
  border-radius: 999px;
  background: var(--green-50);
  color: var(--green-800);
  font-size: 11px;
  font-weight: 600;
}
.story h3 {
  margin: 10px 0 6px;
  font-size: 14.5px;
  font-weight: 600;
  line-height: 1.45;
}
.story p {
  display: -webkit-box;
  overflow: hidden;
  margin: 0 0 12px;
  color: var(--muted);
  font-size: 12px;
  line-height: 1.75;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 3;
}
.story-more {
  display: inline-flex;
  align-items: center;
  gap: 2px;
  color: var(--green-700);
  font-size: 12px;
  font-weight: 500;
}

/* ══════════ 商品列表 ══════════ */
.goods-head {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 16px;
}
.goods-head h2 { font-size: 21px; font-weight: 700; letter-spacing: -0.02em; }
.goods-head p { margin: 6px 0 0; color: var(--muted); font-size: 12.5px; }
.goods-more {
  display: inline-flex;
  flex: 0 0 auto;
  align-items: center;
  gap: 3px;
  padding: 6px 14px;
  border: 1px solid var(--border);
  border-radius: 999px;
  background: #fff;
  color: var(--green-800);
  font-size: 12.5px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.15s ease;
}
.goods-more:hover { border-color: var(--green-300); background: var(--green-50); }

.grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 14px;
}
.card {
  overflow: hidden;
  border: 1px solid var(--border);
  border-radius: var(--r-lg);
  background: var(--surface);
  cursor: pointer;
  transition: transform 0.16s ease, box-shadow 0.16s ease, border-color 0.16s ease;
}
.card:hover {
  border-color: var(--green-200);
  transform: translateY(-2px);
  box-shadow: var(--shadow-md);
}
.card-img { height: 158px; overflow: hidden; background: var(--surface-2); }
.card-img img { width: 100%; height: 100%; object-fit: cover; transition: transform 0.35s ease; }
.card:hover .card-img img { transform: scale(1.05); }
.card-body { padding: 11px 13px 13px; }
.card-body h3 {
  overflow: hidden;
  margin: 0 0 3px;
  font-size: 13.5px;
  font-weight: 600;
  white-space: nowrap;
  text-overflow: ellipsis;
}
.card-sub {
  overflow: hidden;
  margin: 0 0 10px;
  color: var(--muted-2);
  font-size: 11.5px;
  white-space: nowrap;
  text-overflow: ellipsis;
}
.card-foot {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  padding-top: 9px;
  border-top: 1px solid var(--surface-3);
}
.card-foot .price { font-size: 17px; }
.card-sold { color: var(--muted-2); font-size: 11px; }

/* ══════════ 结尾引言 ══════════ */
.closing {
  position: relative;
  overflow: hidden;
  margin-bottom: 20px;
  border-radius: var(--r-xl);
}
.closing-bg {
  position: absolute;
  inset: 0;
  background:
    url('https://images.unsplash.com/photo-1508804185872-d7badad00f7d?w=1800&q=80')
    center 58% / cover no-repeat;
  transform: scale(1.02);
}
.closing-shade {
  position: absolute;
  inset: 0;
  background: linear-gradient(
    180deg,
    rgba(46, 30, 16, 0.72) 0%,
    rgba(40, 26, 13, 0.62) 46%,
    rgba(32, 21, 11, 0.82) 100%
  );
}
.closing-inner {
  position: relative;
  z-index: 2;
  display: flex;
  align-items: center;
  padding: 52px 24px 46px;
  flex-direction: column;
  gap: 14px;
  text-align: center;
}
.closing-kicker {
  display: inline-block;
  padding: 3px 12px;
  border: 1px solid rgba(242, 211, 168, 0.44);
  border-radius: 999px;
  color: #f2d3a8;
  font-size: 10.5px;
  font-weight: 600;
  letter-spacing: 0.24em;
}
.closing-quote {
  max-width: 720px;
  margin: 0;
  color: #fffaf2;
  font-size: clamp(16px, 1.8vw, 21px);
  font-weight: 500;
  line-height: 1.95;
  letter-spacing: 0.01em;
  text-shadow: 0 2px 10px rgba(0, 0, 0, 0.35);
}
.closing :deep(.el-button) {
  height: 36px;
  border-color: rgba(255, 255, 255, 0.34);
  border-radius: 999px;
  background: transparent;
  color: rgba(255, 255, 255, 0.9);
}
.closing :deep(.el-button:hover) {
  border-color: #fff;
  background: rgba(255, 255, 255, 0.12);
  color: #fff;
}

/* ══════════ 响应式 ══════════ */
@media (max-width: 1180px) {
  .rank-list { grid-template-columns: 1fr; }
  .rank-item { grid-template-columns: 132px minmax(0, 1fr); }
}
@media (max-width: 900px) {
  .home { gap: 30px; }
  .opening-inner { padding: 40px 26px 36px; }
  .opening-search { flex-direction: column; }
  .opening-search :deep(.el-button) { width: 100%; }
}
@media (max-width: 640px) {
  .opening { margin: -18px -18px 0; }
  .grid { grid-template-columns: repeat(2, minmax(0, 1fr)); gap: 10px; }
  .card-img { height: 128px; }
}
</style>