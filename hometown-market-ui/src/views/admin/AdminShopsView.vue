<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { adminApi } from '../../api'
import { formatDate } from '../../utils/format'
const rows=ref([]);const loading=ref(false);const query=reactive({status:''})
async function load(){loading.value=true;try{rows.value=await adminApi.shops(query)}finally{loading.value=false}}
async function audit(row,status){await adminApi.auditShop(row.id,{status,remark:status==='APPROVED'?'审核通过':'状态更新'});ElMessage.success('商家状态已更新');load()}
onMounted(load)
</script>
<template><div><div class="page-heading"><div><h1>商家审核</h1><p>审核入驻店铺与经营状态。</p></div><el-select v-model="query.status" clearable placeholder="全部状态" style="width:150px" @change="load"><el-option value="APPROVED" label="已通过"/><el-option value="PENDING" label="待审核"/><el-option value="REJECTED" label="已驳回"/><el-option value="DISABLED" label="已停用"/></el-select></div><div v-loading="loading" class="shops"><article v-for="shop in rows" :key="shop.id" class="panel"><div class="top"><img :src="shop.logo"/><div><strong>{{shop.name}}</strong><span>{{shop.location}}</span></div><el-tag :type="shop.status==='APPROVED'?'success':shop.status==='REJECTED'?'danger':'warning'">{{shop.status}}</el-tag></div><p>{{shop.description}}</p><small>申请时间 {{formatDate(shop.createdAt)}}</small><footer><el-button v-if="shop.status!=='APPROVED'" size="small" type="primary" @click="audit(shop,'APPROVED')">审核通过</el-button><el-button v-if="shop.status==='APPROVED'" size="small" type="danger" @click="audit(shop,'DISABLED')">停用店铺</el-button></footer></article></div></div></template>
<style scoped>.shops{display:grid;grid-template-columns:repeat(2,1fr);gap:14px}.shops article{padding:20px}.top{display:flex;align-items:center;gap:11px}.top img{width:48px;height:48px;border-radius:50%;object-fit:cover}.top>div{display:flex;flex:1;flex-direction:column;gap:4px}.top strong{font-size:13px}.top span{color:var(--muted);font-size:9px}.shops p{min-height:38px;color:#606a5c;font-size:10px;line-height:1.7}.shops small{color:#aaa;font-size:8px}.shops footer{display:flex;justify-content:flex-end;margin-top:14px}@media(max-width:800px){.shops{grid-template-columns:1fr}}
</style>
