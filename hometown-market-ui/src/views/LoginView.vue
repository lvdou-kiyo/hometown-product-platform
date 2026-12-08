<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Lock, Right, User } from '@element-plus/icons-vue'
import { authApi } from '../api'
import { useAuthStore } from '../stores/auth'
import { roleHome } from '../utils/format'

const router = useRouter()
const route = useRoute()
const auth = useAuthStore()
const formRef = ref()
const loading = ref(false)
const captcha = ref({ key: '', image: '' })
const form = reactive({ username: 'customer01', password: '123456', captchaKey: '', captchaCode: '' })
const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
  captchaCode: [{ required: true, message: '请输入验证码', trigger: 'blur' }],
}
const demos = [
  { label: '买家', sub: '逛集市', username: 'customer01' },
  { label: '商家', sub: '管店铺', username: 'sexinyang' },
  { label: '管理员', sub: '看数据', username: 'admin01' },
]

/** 右侧补充信息：朴实的三条承诺 */
const promises = [
  { icon: '🌾', title: '产地直连', desc: '每一件都写着它从哪个村子来' },
  { icon: '🧺', title: '现摘现发', desc: '下单才打包，不囤货不过夜' },
  { icon: '🤝', title: '全程可查', desc: '订单走到哪一步，清清楚楚' },
]

async function loadCaptcha() {
  const data = await authApi.captcha()
  captcha.value = data
  form.captchaKey = data.key
  form.captchaCode = ''
}

function useDemo(item) {
  form.username = item.username
  form.password = '123456'
  loadCaptcha()
}

async function submit() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  loading.value = true
  try {
    const user = await auth.login({ ...form })
    ElMessage.success(`欢迎回来，${user.realName}`)
    router.replace(route.query.redirect || roleHome(user.role))
  } catch {
    loadCaptcha()
  } finally {
    loading.value = false
  }
}
onMounted(loadCaptcha)
</script>

<template>
  <div class="login-page">
    <!-- 全屏背景：贯穿左右，消除分割线 -->
    <div class="page-bg"></div>
    <div class="page-veil"></div>

    <!-- ══════════ 左侧：品牌与文案 ══════════ -->
    <section class="visual">
      <div class="visual-content">
        <div class="brand">
          <span class="brand-seal">乡</span>
          <div class="brand-copy">
            <strong>家乡特色产品交易平台</strong>
            <small>HOMETOWN MARKET</small>
          </div>
        </div>

        <div class="slogan">
          <span class="slogan-kicker">产地 · 手艺 · 时令</span>
          <h1>地里长出来的东西，<br />值得被好好对待。</h1>
          <p>
            不催熟，不打蜡，不提前下树。<br />
            我们只是把老家的好东西，认认真真地送到你手上。
          </p>
        </div>

        <div class="visual-stats">
          <div><strong>6</strong><span>类地方特产</span></div>
          <div><strong>100%</strong><span>产地信息公示</span></div>
          <div><strong>实名</strong><span>商家资质认证</span></div>
        </div>
      </div>
    </section>

    <!-- ══════════ 右侧：登录面板 ══════════ -->
    <section class="panel-side">
      <div class="form-wrap">
        <div class="form-head">
          <h2>欢迎回来</h2>
          <p>买家、商家与平台管理员统一入口</p>
        </div>

        <el-form ref="formRef" :model="form" :rules="rules" size="large" @keyup.enter="submit">
          <el-form-item prop="username">
            <el-input v-model="form.username" :prefix-icon="User" placeholder="用户名" />
          </el-form-item>
          <el-form-item prop="password">
            <el-input
              v-model="form.password"
              :prefix-icon="Lock"
              type="password"
              show-password
              placeholder="密码"
            />
          </el-form-item>
          <el-form-item prop="captchaCode">
            <div class="captcha-row">
              <el-input v-model="form.captchaCode" maxlength="4" placeholder="图形验证码" />
              <button type="button" class="captcha" title="点击刷新" @click="loadCaptcha">
                <img v-if="captcha.image" :src="captcha.image" alt="验证码" />
              </button>
            </div>
          </el-form-item>

          <el-button class="login-btn" type="primary" :loading="loading" @click="submit">
            进入集市 <el-icon><Right /></el-icon>
          </el-button>
        </el-form>

        <!-- 快速体验 -->
        <div class="demo-block">
          <div class="demo-title">用演示账号直接看效果</div>
          <div class="demos">
            <button v-for="item in demos" :key="item.username" type="button" @click="useDemo(item)">
              <b>{{ item.label }}</b>
              <span>{{ item.sub }}</span>
            </button>
          </div>
          <p class="demo-tip">演示账号密码均为 123456</p>
        </div>

        <!-- 三条承诺（填补空白） -->
        <div class="promises">
          <div v-for="p in promises" :key="p.title" class="promise">
            <span class="promise-ico">{{ p.icon }}</span>
            <div>
              <b>{{ p.title }}</b>
              <span>{{ p.desc }}</span>
            </div>
          </div>
        </div>

        <div class="register">
          还没有账号？<router-link to="/register">立即注册</router-link>
        </div>
      </div>

      <footer class="page-foot">新乡工程学院 · Java Web 应用开发课程设计</footer>
    </section>
  </div>
</template>

<style scoped>
.login-page {
  position: relative;
  display: flex;
  min-height: 100vh;
  overflow: hidden;
  background: #2a1d10;
}

/* ══════════ 全屏背景（左右共用一张图） ══════════ */
.page-bg {
  position: fixed;
  inset: 0;
  z-index: 0;
  background:
    url('https://images.unsplash.com/photo-1625246333195-78d9c38ad449?w=2200&q=82')
    center 45% / cover no-repeat;
  transform: scale(1.02);
}
/* 左侧压暗，保证白字可读 */
.page-veil {
  position: fixed;
  inset: 0;
  z-index: 0;
  background: linear-gradient(
    96deg,
    rgba(28, 17, 8, 0.66) 0%,
    rgba(30, 19, 9, 0.52) 30%,
    rgba(34, 22, 11, 0.26) 45%,
    rgba(40, 26, 13, 0.06) 52%,
    rgba(40, 26, 13, 0.0) 56%
  );
  pointer-events: none;
}

/* ══════════ 左栏：文案 ══════════ */
.visual {
  position: relative;
  z-index: 2;
  display: flex;
  width: 54%;
  flex: 0 0 54%;
  overflow: hidden;
  padding-left: max(0px, calc((100vw - 1600px) / 2));
}
.visual-content {
  display: flex;
  width: 100%;
  flex-direction: column;
  justify-content: space-between;
  padding: 40px 56px 40px 72px;
}

.brand { display: flex; align-items: center; gap: 11px; }
.brand-seal {
  display: grid;
  width: 38px;
  height: 38px;
  place-items: center;
  border: 1px solid rgba(255, 240, 220, 0.4);
  border-radius: 11px;
  background: rgba(255, 245, 232, 0.18);
  color: #fff8ee;
  font-size: 19px;
  font-weight: 700;
  backdrop-filter: blur(6px);
}
.brand-copy { display: flex; flex-direction: column; line-height: 1.3; }
.brand-copy strong { color: #fff8ee; font-size: 14.5px; font-weight: 600; }
.brand-copy small { color: rgba(255, 246, 232, 0.5); font-size: 9px; letter-spacing: 0.24em; }

.slogan { margin-top: 5vh; }
.slogan-kicker {
  display: inline-block;
  color: var(--orange-200);
  font-size: 10.5px;
  font-weight: 600;
  letter-spacing: 0.26em;
}
.slogan h1 {
  margin: 16px 0 14px;
  max-width: 560px;
  color: #fffaf2;
  font-size: clamp(24px, 2.5vw, 36px);
  font-weight: 700;
  line-height: 1.42;
  letter-spacing: -0.01em;
  white-space: normal;
  word-break: keep-all;
  text-shadow: 0 2px 16px rgba(20, 12, 4, 0.5);
}
.slogan p {
  max-width: 470px;
  margin: 0;
  color: rgba(255, 248, 238, 0.78);
  font-size: 13px;
  line-height: 1.95;
  word-break: keep-all;
  text-shadow: 0 1px 8px rgba(20, 12, 4, 0.4);
}

.visual-stats {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  margin-top: 5vh;
  padding-top: 18px;
  border-top: 1px solid rgba(255, 242, 226, 0.24);
}
.visual-stats div { display: flex; flex-direction: column; gap: 2px; }
.visual-stats div + div { padding-left: 18px; border-left: 1px solid rgba(255, 242, 226, 0.16); }
.visual-stats strong { color: #fffaf2; font-size: 21px; font-weight: 700; letter-spacing: -0.02em; }
.visual-stats span { color: rgba(255, 246, 232, 0.62); font-size: 11px; }

/* ══════════ 右侧面板 ══════════ */
.panel-side {
  position: relative;
  z-index: 2;
  display: flex;
  flex: 1;
  align-items: center;
  justify-content: center;
  flex-direction: column;
  padding: 34px 30px;
}

/* 登录卡片：圆角玻璃，高度随内容 */
.form-wrap {
  width: 100%;
  min-width: 360px;
  max-width: 400px;
  padding: 34px 32px 28px;
  border-radius: 30px;
  background: rgba(253, 251, 246, 0.76);
  backdrop-filter: blur(4px) saturate(110%);
  -webkit-backdrop-filter: blur(4px) saturate(110%);
  box-shadow:
    0 26px 70px -32px rgba(24, 15, 6, 0.5),
    0 2px 10px rgba(24, 15, 6, 0.06),
    inset 0 1px 0 rgba(255, 255, 255, 0.7);
}

.form-head { margin-bottom: 20px; }
.form-head h2 { margin: 0 0 6px; font-size: 26px; font-weight: 700; letter-spacing: -0.02em; }
.form-head p { margin: 0; color: var(--muted); font-size: 12.5px; }

.captcha-row { display: grid; width: 100%; grid-template-columns: 1fr 116px; gap: 9px; }
.captcha {
  height: 40px;
  overflow: hidden;
  padding: 0;
  border: 1px solid var(--border);
  border-radius: var(--r-sm);
  background: #fff;
  cursor: pointer;
  transition: border-color 0.16s ease;
}
.captcha:hover { border-color: var(--green-400); }
.captcha img { width: 100%; height: 100%; object-fit: contain; }

.login-btn {
  width: 100%;
  height: 44px;
  border-radius: 11px;
  font-size: 14px;
  font-weight: 600;
  letter-spacing: 0.12em;
  box-shadow: 0 10px 22px -14px rgba(143, 98, 54, 0.9);
}

/* 演示账号 */
.demo-block { margin-top: 18px; }
.demo-title {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 8px;
  color: var(--muted-2);
  font-size: 11px;
}
.demo-title::before,
.demo-title::after { height: 1px; flex: 1; background: var(--border); content: ''; }
.demos { display: grid; grid-template-columns: repeat(3, 1fr); gap: 7px; }
.demos button {
  display: flex;
  align-items: center;
  padding: 7px 4px;
  border: 1px solid var(--border);
  border-radius: var(--r-sm);
  flex-direction: column;
  gap: 1px;
  background: #fff;
  cursor: pointer;
  transition: all 0.15s ease;
}
.demos button:hover {
  border-color: var(--green-300);
  background: var(--green-50);
}
.demos b { color: var(--text); font-size: 12px; font-weight: 600; }
.demos span { color: var(--muted-2); font-size: 10.5px; }
.demo-tip { margin: 7px 0 0; color: var(--muted-2); font-size: 10.5px; text-align: center; }

/* 三条承诺 */
.promises {
  display: flex;
  margin-top: 16px;
  padding: 12px 14px;
  border: 1px solid var(--border);
  border-radius: var(--r-md);
  flex-direction: column;
  gap: 9px;
  background: #fff;
}
.promise { display: flex; align-items: flex-start; gap: 9px; }
.promise-ico { flex: 0 0 auto; font-size: 14px; line-height: 1.5; }
.promise div { display: flex; flex-direction: column; }
.promise b { color: var(--text); font-size: 12px; font-weight: 600; }
.promise span { color: var(--muted); font-size: 11px; line-height: 1.5; }

.register {
  margin-top: 14px;
  color: var(--muted);
  font-size: 12px;
  text-align: center;
}
.register a { color: var(--green-700); font-weight: 600; }
.register a:hover { text-decoration: underline; text-underline-offset: 3px; }

.page-foot {
  margin-top: auto;
  padding-top: 14px;
  color: var(--muted-2);
  font-size: 10.5px;
  letter-spacing: 0.04em;
  text-align: center;
}

/* ══════════ 响应式 ══════════ */

/* ══════════ 响应式 ══════════ */

/* ══════════ 响应式（统一 flex 布局） ══════════ */

/* 中屏：左栏收窄 */
@media (max-width: 1180px) {
  .visual { width: 46%; flex: 0 0 46%; padding-left: 0; }
  .visual-content { padding: 32px 26px 32px 36px; }
  .slogan h1 { font-size: clamp(22px, 2.6vw, 30px); }
  .slogan p { max-width: 100%; font-size: 12.5px; }
}

/* 手机 / 平板竖屏：单列，卡片居中铺满 */
@media (max-width: 900px) {
  .login-page {
    display: flex;
    flex-direction: column;
    min-height: 100vh;
    min-height: 100dvh;
  }
  .visual { display: none; }

  .panel-side {
    display: flex;
    width: 100%;
    flex: 1;
    align-items: center;
    justify-content: center;
    flex-direction: column;
    padding: 22px 16px;
  }

  .form-wrap {
    width: 100%;
    min-width: 0;
    max-width: 420px;
    margin: 0 auto;
    padding: 26px 22px 22px;
    border-radius: 24px;
    background: rgba(253, 251, 246, 0.88);
  }

  .form-head { margin-bottom: 16px; }
  .form-head h2 { font-size: 22px; }
  .form-head p { font-size: 12px; }
  .captcha-row { grid-template-columns: 1fr 108px; gap: 8px; }
  .login-btn { height: 44px; font-size: 14px; }
  .page-foot { margin-top: 14px; font-size: 10px; text-align: center; }
}

/* 小屏手机 */
@media (max-width: 480px) {
  .panel-side { padding: 16px 12px; }
  .form-wrap { padding: 22px 16px 18px; border-radius: 20px; }
  .form-head h2 { font-size: 20px; }
  .form-head p { font-size: 11.5px; }
  .captcha-row { grid-template-columns: 1fr 96px; gap: 7px; }
  .demos { gap: 6px; }
  .demos button { padding: 6px 2px; }
  .demos b { font-size: 11.5px; }
  .demos span { font-size: 10px; }
  .promises { padding: 10px 12px; gap: 7px; margin-top: 12px; }
  .promise b { font-size: 11.5px; }
  .promise span { font-size: 10.5px; }
  .demo-tip { font-size: 10px; }
}
</style>