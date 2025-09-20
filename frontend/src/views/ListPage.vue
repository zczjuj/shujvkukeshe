<template>
  <div style="padding:16px">
    <h2>失物列表 / 搜索</h2>
    <form @submit.prevent="fetchItems">
      <input v-model="q" placeholder="名称或描述关键词" style="padding:6px; width:260px" />
      <button style="margin-left:8px; padding:6px 10px">搜索</button>
    </form>
    <div v-if="loading">加载中...</div>
    <ul>
      <li v-for="it in items" :key="it.itemId || it.item_id" style="margin:10px 0;">
        <div style="display:flex; gap:10px; align-items:flex-start">
          <img v-if="it.imageUrl" :src="it.imageUrl" style="width:80px; height:80px; object-fit:cover; border:1px solid #eee"/>
          <div>
            <b>{{ it.name }}</b>
            <div style="color:#666">{{ it.description }}</div>
            <div style="font-size:12px;color:#999">地点：{{ it.address }} · 状态：{{ it.status }}</div>
            <button @click="claim(it)" style="margin-top:6px; padding:4px 8px">申请认领</button>
          </div>
        </div>
      </li>
    </ul>
    <div style="margin-top:10px; display:flex; gap:8px; align-items:center">
      <button :disabled="page===0" @click="page--; fetchItems()">上一页</button>
      <span>第 {{ page+1 }} / {{ totalPages }} 页</span>
      <button :disabled="page+1>=totalPages" @click="page++; fetchItems()">下一页</button>
    </div>
  </div>
  </template>

<script setup lang="ts">
import { ref, watch } from 'vue'
import api from '../utils/api'
import { useAuthStore } from '../stores/auth'

const q = ref('')
const items = ref<any[]>([])
const loading = ref(false)
const page = ref(0)
const size = ref(10)
const totalPages = ref(1)
const auth = useAuthStore()

async function fetchItems() {
  loading.value = true
  try {
    const { data } = await api.get('/api/items', { params: { q: q.value || undefined, page: page.value, size: size.value } })
    items.value = data.content
    totalPages.value = data.totalPages || 1
  } finally {
    loading.value = false
  }
}

fetchItems()

let timer: any
watch(q, () => {
  clearTimeout(timer)
  timer = setTimeout(() => { page.value = 0; fetchItems() }, 300)
})

async function claim(it: any) {
  if (!auth.user) return alert('请先登录')
  await api.post('/api/claims', { status: '待审核' }, { params: { userId: auth.user.userId, itemId: it.itemId } })
  alert('已提交认领申请')
}
</script>


