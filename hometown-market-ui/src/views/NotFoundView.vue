<template>
  <div class="not-found"><strong>404</strong><h1>这页好物走丢了</h1><p>返回集市继续发现家乡特色。</p><el-button type="primary" @click="$router.replace('/')">返回首页</el-button></div>
</template>
<style scoped>
.not-found{display:grid;min-height:100vh;place-content:center;justify-items:center;text-align:center}.not-found strong{color:#e8ded0;font-size:180px;line-height:.9}.not-found h1{margin:10px 0}.not-found p{color:var(--muted);margin:0 0 22px}
</style>
