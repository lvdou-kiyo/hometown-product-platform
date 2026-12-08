<script setup>
import { reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { userApi } from '../api'
import { useAuthStore } from '../stores/auth'
import { roleLabels } from '../utils/format'

const auth = useAuthStore()
const loading = ref(false)
const form = reactive({ realName: auth.user?.realName || '', phone: auth.user?.phone || '', avatar: auth.user?.avatar || '' })
async function save() {
  loading.value = true
  try { const user = await userApi.updateProfile(form); auth.setUser(user); ElMessage.success('资料已更新') } finally { loading.value = false }
}
</script>

<template>
  <div>
    <div class="page-heading"><div><h1>个人资料</h1><p>维护联系方式和头像，便于商家处理订单。</p></div></div>
    <div class="profile-grid">
      <aside class="panel profile-card"><div class="cover"></div><el-avatar :size="82">{{ auth.user?.realName?.slice(0,1) }}</el-avatar><h2>{{ auth.user?.realName }}</h2><p>@{{ auth.user?.username }}</p><el-tag effect="plain">{{ roleLabels[auth.role] }}</el-tag><div class="info"><span>账号状态</span><strong>正常</strong><span>店铺信息</span><strong>{{ auth.user?.shopName || '非商家账号' }}</strong></div></aside>
      <section class="panel edit"><h2>基本资料</h2><p>用户名和角色由平台维护。</p><el-form label-position="top"><el-form-item label="真实姓名"><el-input v-model="form.realName" maxlength="32" /></el-form-item><el-form-item label="手机号"><el-input v-model="form.phone" maxlength="11" /></el-form-item><el-form-item label="头像地址"><el-input v-model="form.avatar" maxlength="255" /></el-form-item><el-button type="primary" :loading="loading" @click="save">保存修改</el-button></el-form></section>
    </div>
  </div>
</template>

<style scoped>
.profile-grid{display:grid;grid-template-columns:290px minmax(0,650px);gap:18px;align-items:start}.profile-card{padding:0 22px 22px;text-align:center;overflow:hidden}.cover{height:95px;margin:0 -22px;background:linear-gradient(130deg,var(--celadon),#bd6a45)}.profile-card :deep(.el-avatar){margin-top:-41px;border:5px solid var(--panel);background:var(--brand)}.profile-card h2{margin:12px 0 3px;font-size:18px}.profile-card>p{margin:0 0 10px;color:var(--muted);font-size:9px}.info{display:grid;grid-template-columns:1fr auto;gap:12px;margin-top:20px;padding-top:16px;border-top:1px solid var(--line);font-size:9px}.info span{color:var(--muted);text-align:left}.info strong{text-align:right}.edit{padding:28px}.edit h2{margin:0 0 6px;font-size:18px}.edit>p{margin:0 0 24px;color:var(--muted);font-size:9px}.edit :deep(.el-form){max-width:480px}@media(max-width:800px){.profile-grid{grid-template-columns:1fr}}
</style>
