<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { authApi } from '../api'

const router = useRouter()
const formRef = ref()
const loading = ref(false)
const form = reactive({ username: '', password: '', confirmPassword: '', realName: '', phone: '' })
const validateConfirm = (_rule, value, callback) => value === form.password ? callback() : callback(new Error('两次输入的密码不一致'))
const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }, { pattern: /^[A-Za-z0-9_]{4,32}$/, message: '4-32位字母、数字或下划线', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }, { min: 6, max: 32, message: '密码长度为6-32位', trigger: 'blur' }],
  confirmPassword: [{ required: true, message: '请再次输入密码', trigger: 'blur' }, { validator: validateConfirm, trigger: ['blur', 'change'] }],
  realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }],
  phone: [{ pattern: /^$|^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }],
}

async function submit() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  loading.value = true
  try {
    await authApi.register({ username: form.username, password: form.password, realName: form.realName, phone: form.phone })
    ElMessage.success('注册成功，请登录')
    router.replace('/login')
  } finally { loading.value = false }
}
</script>

<template>
  <div class="register-page">
    <img class="register-flower" src="/art/flower-sticker.svg" alt="" />
    <img class="register-fish" src="/art/fish-sticker.svg" alt="" />
    <div class="card">
      <div class="brand"><span>乡</span><div><strong>家乡特色产品交易平台</strong><small>买家账号注册</small></div></div>
      <h1>注册你的家乡好物账号</h1>
      <p>注册后可以收藏产地好物、加入购物车、下单和评价。</p>
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top" size="large">
        <div class="grid">
          <el-form-item label="用户名" prop="username"><el-input v-model="form.username" placeholder="例如 hometown2026" /></el-form-item>
          <el-form-item label="真实姓名" prop="realName"><el-input v-model="form.realName" /></el-form-item>
          <el-form-item label="手机号" prop="phone"><el-input v-model="form.phone" placeholder="选填" /></el-form-item>
          <el-form-item label="登录密码" prop="password"><el-input v-model="form.password" type="password" show-password /></el-form-item>
          <el-form-item label="确认密码" prop="confirmPassword"><el-input v-model="form.confirmPassword" type="password" show-password /></el-form-item>
        </div>
        <el-button class="submit" type="primary" :loading="loading" @click="submit">完成注册</el-button>
      </el-form>
      <div class="back">已有账号？<router-link to="/login">返回登录</router-link></div>
    </div>
  </div>
</template>

<style scoped>
.register-page { position: relative; display: grid; min-height: 100vh; place-items: center; overflow: hidden; padding: 30px 18px; background: radial-gradient(circle at 15% 12%, rgba(49,91,68,.14), transparent 28%), var(--paper); }
.register-flower { position: fixed; right: -40px; top: -25px; width: 260px; opacity: .13; }
.register-fish { position: fixed; left: -55px; bottom: -15px; width: 310px; opacity: .1; }
.card { position: relative; z-index: 1; }
.card { width: min(680px,100%); padding: 40px; border: 1px solid var(--line); border-radius: 22px; background: var(--panel); box-shadow: 0 25px 70px rgba(63,47,28,.1); }
.brand { display: flex; align-items: center; gap: 12px; }
.brand > span { display: grid; width: 44px; height: 44px; place-items: center; border-radius: 50%; color: white; background: var(--brand); font-size: 20px; font-weight: 700; }
.brand div { display: flex; flex-direction: column; gap: 3px; }
.brand strong { font-size: 14px; }.brand small { color: var(--muted); font-size: 10px; }
h1 { margin: 32px 0 7px; font-size: 28px; }.card > p { margin: 0 0 26px; color: var(--muted); font-size: 11px; }
.grid { display: grid; grid-template-columns: 1fr 1fr; gap: 0 17px; }
.submit { width: 100%; height: 44px; margin-top: 6px; }
.back { margin-top: 20px; color: var(--muted); font-size: 11px; text-align: center; }.back a { color: var(--brand); font-weight: 700; }
@media(max-width:620px){.card{padding:28px 21px}.grid{grid-template-columns:1fr}}
</style>
