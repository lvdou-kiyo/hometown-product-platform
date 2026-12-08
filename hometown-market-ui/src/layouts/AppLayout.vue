<script setup>
import { computed, onBeforeUnmount, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  Bell, CollectionTag, DataAnalysis, Fold, Goods, House, List, Location,
  Management, Menu, ShoppingCart, SwitchButton, Tickets, User,
} from '@element-plus/icons-vue'
import { useAuthStore } from '../stores/auth'
import { notificationApi } from '../api'
import { roleLabels } from '../utils/format'
import FolkPattern from '../components/FolkPattern.vue'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()
const collapsed = ref(false)
const mobileOpen = ref(false)
const unread = ref(0)

const menus = computed(() => {
  if (auth.role === 'ADMIN') return [
    { path: '/admin/dashboard', label: '平台概览', icon: DataAnalysis },
    { path: '/admin/orders', label: '全部订单', icon: Tickets },
    { path: '/admin/shops', label: '商家审核', icon: Goods },
    { path: '/admin/categories', label: '分类管理', icon: CollectionTag },
    { path: '/admin/users', label: '用户管理', icon: Management },
  ]
  if (auth.role === 'SELLER') return [
    { path: '/seller/dashboard', label: '商家概览', icon: House },
    { path: '/seller/products', label: '商品管理', icon: Goods },
    { path: '/seller/orders', label: '订单发货', icon: List },
  ]
  return [
    { path: '/home', label: '家乡好物', icon: House },
    { path: '/shop', label: '发现特产', icon: Goods },
    { path: '/cart', label: '购物车', icon: ShoppingCart },
    { path: '/orders', label: '我的订单', icon: Tickets },
    { path: '/addresses', label: '收货地址', icon: Location },
  ]
})

/** 侧栏「产地小记」：与商品产地呼应的短文，定时轮播 */
const notes = [
  { origin: '河南信阳', text: '清明前的毛尖最嫩，采茶的人天不亮就上山，抢的是那几天。' },
  { origin: '云南大理', text: '白族阿妈用板蓝根染布，一缸染料要养三个月才出得了色。' },
  { origin: '河南西峡', text: '椴木上的香菇长得慢，一百天才能收一茬，急不得。' },
  { origin: '云南玉溪', text: '高原上昼夜温差大，橙子才攒得住那股酸甜。' },
  { origin: '河南固始', text: '土鸡蛋打的蛋糕，不加膨松剂，靠的是蛋本身的气力。' },
]
const noteIdx = ref(0)
const note = computed(() => notes[noteIdx.value])
let noteTimer = null

onMounted(async () => {
  try { unread.value = (await notificationApi.unreadCount()).count || 0 } catch { unread.value = 0 }
  noteTimer = setInterval(() => { noteIdx.value = (noteIdx.value + 1) % notes.length }, 6000)
})
onBeforeUnmount(() => { if (noteTimer) clearInterval(noteTimer) })

function handleCommand(command) {
  if (command === 'profile') router.push('/profile')
  if (command === 'notifications') router.push('/notifications')
  if (command === 'logout') {
    auth.logout()
    ElMessage.success('已安全退出')
    router.replace('/login')
  }
}
</script>

<template>
  <div class="shell" :class="{ collapsed }">
    <aside class="sidebar">
      <div class="brand">
        <div class="seal">乡</div>
        <div v-if="!collapsed" class="brand-copy"><strong>家乡好物</strong><span>HOMETOWN MARKET</span></div>
      </div>
      <div v-if="!collapsed" class="role-chip"><i></i>{{ roleLabels[auth.role] }}</div>
      <el-menu :default-active="route.path" :collapse="collapsed" router class="menu">
        <el-menu-item v-for="item in menus" :key="item.path" :index="item.path">
          <el-icon><component :is="item.icon" /></el-icon>
          <template #title>{{ item.label }}</template>
        </el-menu-item>
      </el-menu>
      <div v-if="!collapsed" class="side-note">
        <div class="note-title"><span class="note-dot"></span>产地小记</div>
        <p>{{ note.text }}</p>
        <div class="note-foot">
          <span class="note-origin">{{ note.origin }}</span>
          <span class="note-idx">{{ noteIdx + 1 }}/{{ notes.length }}</span>
        </div>
      </div>
      <button class="collapse-btn" @click="collapsed = !collapsed">
        <el-icon><Fold /></el-icon><span v-if="!collapsed">收起导航</span>
      </button>
    </aside>
    <section class="main">
      <header class="topbar">
        <div class="top-left">
          <el-button class="mobile-menu-btn" circle :icon="Menu" @click="mobileOpen = true" />
          <div><span class="eyebrow">ORIGIN · STORY · CRAFT</span><h2>{{ route.meta.title }}</h2></div>
        </div>
        <div class="top-actions">
          <el-badge :value="unread" :hidden="!unread" :max="99">
            <el-button circle class="icon-btn" @click="router.push('/notifications')"><el-icon><Bell /></el-icon></el-button>
          </el-badge>
          <el-dropdown trigger="click" @command="handleCommand">
            <div class="user-entry">
              <el-avatar :size="36">{{ auth.user?.realName?.slice(0, 1) }}</el-avatar>
              <div><strong>{{ auth.user?.realName }}</strong><span>{{ roleLabels[auth.role] }}</span></div>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile" :icon="User">个人资料</el-dropdown-item>
                <el-dropdown-item command="notifications" :icon="Bell">通知中心</el-dropdown-item>
                <el-dropdown-item command="logout" :icon="SwitchButton" divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </header>
      <main class="content"><FolkPattern /><router-view /></main>
    </section>
    <el-drawer v-model="mobileOpen" direction="ltr" size="270px" :with-header="false">
      <div class="mobile-brand">
        <div class="seal">乡</div>
        <div><strong>家乡好物</strong><span>{{ roleLabels[auth.role] }}</span></div>
      </div>
      <el-menu :default-active="route.path" router @select="mobileOpen = false">
        <el-menu-item v-for="item in menus" :key="item.path" :index="item.path">
          <el-icon><component :is="item.icon" /></el-icon>
          <template #title>{{ item.label }}</template>
        </el-menu-item>
      </el-menu>
    </el-drawer>
  </div>
</template>

<style scoped>
.shell { display: flex; min-height: 100vh; }
.sidebar {
  position: sticky;
  top: 0;
  display: flex;
  width: 244px;
  height: 100vh;
  flex: 0 0 auto;
  flex-direction: column;
  overflow: hidden;
  color: #e8e6df;
  background: #121516;
  border-right: 1px solid #26292a;
  transition: width .22s ease;
}
.sidebar::before {
  position: absolute;
  inset: 0;
  background:
    radial-gradient(120% 60% at 0% 0%, rgba(154, 123, 69, .1), transparent 60%),
    repeating-linear-gradient(90deg, rgba(255, 255, 255, .018) 0 1px, transparent 1px 3px);
  content: '';
  pointer-events: none;
}
.collapsed .sidebar { width: 74px; }
.brand { position: relative; display: flex; height: 92px; align-items: center; gap: 13px; padding: 0 22px; border-bottom: 1px solid rgba(255, 255, 255, .07); }
.seal {
  display: grid;
  width: 38px;
  height: 38px;
  flex: 0 0 auto;
  place-items: center;
  border-radius: 1px;
  color: #fff;
  background: var(--accent);
  font-family: var(--font-serif);
  font-size: 20px;
  font-weight: 600;
  box-shadow: inset 0 0 0 1px rgba(255, 255, 255, .18);
}
.brand-copy { display: flex; flex-direction: column; }
.brand-copy strong { font-family: var(--font-serif); font-size: 17px; font-weight: 600; letter-spacing: .16em; }
.brand-copy span { margin-top: 3px; color: rgba(232, 230, 223, .38); font-size: 8px; letter-spacing: .26em; }
.role-chip {
  position: relative;
  display: flex;
  width: fit-content;
  align-items: center;
  gap: 8px;
  margin: 18px 22px 16px;
  padding: 5px 10px;
  border: 1px solid rgba(255, 255, 255, .1);
  border-radius: 1px;
  color: rgba(232, 230, 223, .72);
  font-size: 10px;
  letter-spacing: .12em;
}
.role-chip i { width: 5px; height: 5px; background: var(--gold); }
.menu { position: relative; border: 0; background: transparent; }
.menu:not(.el-menu--collapse) { width: 100%; }
.menu :deep(.el-menu-item) {
  height: 44px;
  margin: 2px 12px;
  border-radius: 1px;
  color: rgba(232, 230, 223, .62);
  font-size: 13px;
  letter-spacing: .08em;
}
.menu :deep(.el-menu-item .el-icon) { color: rgba(232, 230, 223, .45); }
.menu :deep(.el-menu-item:hover) { color: #fff; background: rgba(255, 255, 255, .05); }
.menu :deep(.el-menu-item:hover .el-icon) { color: #fff; }
.menu :deep(.el-menu-item.is-active) {
  color: #fff;
  background: linear-gradient(90deg, rgba(168, 56, 44, .22), rgba(168, 56, 44, 0) 88%);
  box-shadow: inset 2px 0 0 var(--accent);
}
.menu :deep(.el-menu-item.is-active .el-icon) { color: var(--accent-2); }
.side-note {
  margin: auto 12px 14px;
  padding: 12px 13px;
  border: 1px solid var(--orange-200);
  border-radius: var(--r-md);
  background: linear-gradient(160deg, var(--orange-50) 0%, #fffdfa 78%);
}
.note-title {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-bottom: 7px;
  color: var(--orange-700);
  font-size: 11.5px;
  font-weight: 700;
  letter-spacing: 0.04em;
}
.note-dot {
  width: 5px;
  height: 5px;
  border-radius: 50%;
  background: var(--orange-600);
}
.side-note p {
  margin: 0 0 9px;
  color: var(--text-2);
  font-size: 11.5px;
  line-height: 1.75;
}
.note-foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding-top: 8px;
  border-top: 1px dashed var(--orange-200);
}
.note-origin { color: var(--orange-700); font-size: 10.5px; font-weight: 600; }
.note-idx { color: var(--muted-2); font-size: 10px; }

.collapse-btn {
  position: relative;
  display: flex;
  height: 40px;
  margin: auto 12px 18px;
  align-items: center;
  justify-content: center;
  gap: 8px;
  border: 0;
  border-top: 1px solid rgba(255, 255, 255, .06);
  border-radius: 0;
  color: rgba(232, 230, 223, .42);
  background: transparent;
  font-size: 11px;
  letter-spacing: .1em;
  cursor: pointer;
}
.collapse-btn:hover { color: #fff; }
.main { min-width: 0; flex: 1; }
.topbar {
  position: sticky;
  top: 0;
  z-index: 10;
  display: flex;
  min-height: 76px;
  align-items: center;
  justify-content: space-between;
  padding: 12px 36px;
  border-bottom: 1px solid var(--line);
  background: rgba(250, 249, 245, .92);
  backdrop-filter: blur(12px);
}
.topbar::after { display: none; }
.eyebrow { color: var(--gold); font-size: 8.5px; font-weight: 600; letter-spacing: .26em; }
.topbar h2 { margin: 4px 0 0; font-family: var(--font-serif); font-size: 19px; font-weight: 600; letter-spacing: .1em; }
.top-left { display: flex; align-items: center; gap: 12px; }
.mobile-menu-btn { display: none; }
.top-actions, .user-entry { display: flex; align-items: center; }
.top-actions { gap: 18px; }
.icon-btn { border: 1px solid var(--line); border-radius: 2px; background: #fff; }
.icon-btn:hover { border-color: var(--ink); color: var(--ink); }
.user-entry { gap: 10px; padding-left: 18px; border-left: 1px solid var(--line); cursor: pointer; }
.user-entry :deep(.el-avatar) { background: var(--ink); color: #fff; }
.user-entry div { display: flex; flex-direction: column; gap: 1px; }
.user-entry strong { font-size: 12.5px; font-weight: 600; }
.user-entry span { color: var(--muted); font-size: 9.5px; letter-spacing: .1em; }
.content { position: relative; max-width: 1480px; margin: 0 auto; padding: 30px 36px 56px; }
.mobile-brand { display: flex; align-items: center; gap: 12px; padding: 14px 12px 20px; border-bottom: 1px solid var(--line-2); }
.mobile-brand div:last-child { display: flex; flex-direction: column; gap: 2px; }
.mobile-brand strong { color: var(--ink); font-family: var(--font-serif); font-size: 17px; letter-spacing: .12em; }
.mobile-brand span { color: var(--muted); font-size: 10px; }
@media (max-width: 900px) { .sidebar { width: 74px; } .brand-copy, .role-chip, .collapse-btn span { display: none; } .topbar { padding: 12px 20px; } .content { padding: 22px 20px 44px; } .user-entry div { display: none; } }
@media (max-width: 560px) {
  .sidebar { display: none; }
  .mobile-menu-btn { display: inline-flex; }
  .topbar { min-height: 70px; }
  .eyebrow { display: none; }
  .topbar h2 { margin: 0; font-size: 17px; }
}

/* ===== 收敛：少一点排版腔调 ===== */
.seal { border-radius: 6px; font-family: inherit; font-size: 19px; }
.brand-copy strong { font-family: inherit; letter-spacing: .04em; }
.brand-copy span { letter-spacing: .18em; }
.role-chip { border-radius: 4px; letter-spacing: .04em; }
.menu :deep(.el-menu-item) { letter-spacing: 0; font-size: 13px; }
.topbar h2 { font-family: inherit; letter-spacing: 0; }
.user-entry span { letter-spacing: 0; }
.icon-btn { border-radius: 4px; }
.user-entry :deep(.el-avatar) { border-radius: 4px; }
/* ===== 结构层重做：浅色工作台 ===== */

.sidebar,
.sidebar::before { background: #fff; }
.sidebar::before { display: none; }
.sidebar { width: 238px; border-right: 1px solid var(--border); color: var(--text); background: rgba(255, 253, 250, .96); }
.brand { height: 64px; padding: 0 16px; border-bottom: 1px solid var(--border); }
.seal { width: 32px; height: 32px; border-radius: 10px; font-size: 16px; font-weight: 700; background: var(--green-500); box-shadow: 0 4px 12px -6px rgba(31,157,85,.85); }
.brand-copy strong { color: var(--text); font-size: 14.5px; font-weight: 700; }
.brand-copy span { margin-top: 1px; color: var(--muted-2); font-size: 9.5px; letter-spacing: .05em; }
.role-chip {
  margin: 14px 14px 8px;
  padding: 5px 9px;
  border: 1px solid var(--border);
  border-radius: 999px;
  color: var(--muted);
  background: #fafafa;
  font-size: 11px;
  letter-spacing: 0;
}
.role-chip i { width: 6px; height: 6px; border-radius: 50%; background: var(--green-500); }
.menu :deep(.el-menu-item) {
  height: 40px;
  margin: 2px 10px;
  border-radius: 9px;
  color: var(--text-2);
  font-size: 13px;
  font-weight: 500;
}
.menu :deep(.el-menu-item .el-icon) { color: var(--muted); font-size: 16px; }
.menu :deep(.el-menu-item:hover) { color: var(--green-700); background: var(--green-50); }
.menu :deep(.el-menu-item:hover .el-icon) { color: var(--text-2); }
.menu :deep(.el-menu-item.is-active) {
  color: var(--green-700);
  background: var(--green-50);
  box-shadow: inset 3px 0 0 var(--green-500);
  font-weight: 600;
}
.menu :deep(.el-menu-item.is-active .el-icon) { color: var(--green-600); }
.collapse-btn {
  height: 44px;
  margin: auto 10px 12px;
  border-top: 1px solid var(--border);
  border-radius: 0;
  color: var(--muted-2);
  font-size: 11.5px;
  letter-spacing: 0;
}
.collapse-btn:hover { color: var(--text); }
.topbar {
  min-height: 64px;
  padding: 10px 32px;
  border-bottom: 1px solid var(--border);
  background: rgba(255, 255, 255, .82);
  backdrop-filter: saturate(180%) blur(10px);
}
.topbar h2 { margin: 0; font-size: 16px; font-weight: 600; letter-spacing: -.01em; }
.topbar .eyebrow { display: none; }
.icon-btn { width: 34px; height: 34px; border-radius: 999px; color: var(--text-2); }
.icon-btn:hover { border-color: var(--green-300); color: var(--green-700); background: var(--green-50); }
.user-entry { padding-left: 16px; border-left: 1px solid var(--border); }
.user-entry :deep(.el-avatar) {
  border: 1px solid var(--green-200);
  background: var(--green-50);
  color: var(--green-700);
  font-weight: 600;
}
.user-entry strong { font-size: 12.5px; font-weight: 600; }
.content { max-width: 1400px; padding: 26px 32px 56px; }
.mobile-brand { border-bottom: 1px solid var(--border); }



/* ══════════ 整页暖调山水背景 ══════════ */
.shell {
  background-color: #faf7f2;
  background-image:
    linear-gradient(
      170deg,
      rgba(250, 247, 242, 0.34) 0%,
      rgba(250, 246, 240, 0.26) 48%,
      rgba(252, 248, 242, 0.46) 100%
    ),
    url('https://images.unsplash.com/photo-1500534314209-a25ddb2bd429?w=1800&q=80');
  background-size: cover, cover;
  background-position: center, center 40%;
  background-repeat: no-repeat, no-repeat;
  background-attachment: fixed, fixed;
}

/* 侧栏半透明，让山峦透出来 */
.sidebar {
  background: rgba(255, 252, 247, 0.62);
  backdrop-filter: blur(10px) saturate(112%);
}
.sidebar::before { display: none; }
/* 侧栏文字加轻微描边阴影，保证在图案上依然清晰 */
.brand-copy strong,
.menu :deep(.el-menu-item) { text-shadow: 0 1px 2px rgba(255, 255, 255, 0.7); }

/* 顶栏半透明毛玻璃 */
.topbar {
  background: rgba(255, 253, 249, 0.68);
  backdrop-filter: saturate(150%) blur(12px);
}

/* 内容区卡片保持实底，避免文字压图看不清 */
.shell :deep(.panel),
.shell :deep(.el-card) { background: rgba(255, 253, 250, 0.95); }
</style>
