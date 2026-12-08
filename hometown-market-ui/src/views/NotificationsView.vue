<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { Bell, CircleCheck } from '@element-plus/icons-vue'
import { notificationApi } from '../api'
import { formatDate } from '../utils/format'

const router = useRouter()
const rows = ref([])
const total = ref(0)
const query = reactive({ page: 1, size: 10 })
async function load() { const data = await notificationApi.page(query); rows.value = data.records || []; total.value = data.total || 0 }
async function open(item) {
  if (!item.read) { await notificationApi.read(item.id); item.read = true }
  if (item.relatedId && ['ORDER', 'PAY', 'SHIP', 'REVIEW'].includes(item.type)) router.push(`/orders/${item.relatedId}`)
}
async function readAll() { await notificationApi.readAll(); load() }
onMounted(load)
</script>

<template>
  <div>
    <div class="page-heading"><div><h1>通知中心</h1><p>订单、付款、发货和评价提醒。</p></div><el-button :icon="CircleCheck" @click="readAll">全部已读</el-button></div>
    <section class="panel notice-list"><article v-for="item in rows" :key="item.id" :class="{ unread: !item.read }" @click="open(item)"><div class="icon"><Bell /></div><div><div class="title"><strong>{{ item.title }}</strong><i v-if="!item.read"></i></div><p>{{ item.content }}</p><span>{{ formatDate(item.createdAt) }} · {{ item.type }}</span></div></article><el-empty v-if="!rows.length" description="暂无通知" /><div v-if="total>query.size" class="pagination-bar"><el-pagination v-model:current-page="query.page" :page-size="query.size" background layout="prev,pager,next" :total="total" @current-change="load" /></div></section>
  </div>
</template>

<style scoped>
.notice-list{padding:8px 24px}.notice-list article{display:flex;gap:13px;padding:18px 4px;border-bottom:1px solid var(--line);cursor:pointer}.notice-list .icon{display:grid;width:38px;height:38px;place-items:center;flex:0 0 auto;border-radius:50%;color:#7d867a;background:#f0ede5}.unread .icon{color:white;background:var(--brand)}.notice-list article>div:last-child{flex:1}.title{display:flex;align-items:center;gap:7px}.title strong{font-size:12px}.title i{width:6px;height:6px;border-radius:50%;background:var(--brand)}.notice-list p{margin:6px 0;color:#667060;font-size:10px;line-height:1.7}.notice-list span{color:#a3a79f;font-size:8px}
</style>
