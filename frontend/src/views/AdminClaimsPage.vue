<template>
  <div style="padding:16px">
    <h2>认领审核（待审核）</h2>
    <div style="margin-bottom:8px">
      <button :disabled="page===0" @click="page--; load()">上一页</button>
      <span> 第 {{ page+1 }} / {{ totalPages }} 页 </span>
      <button :disabled="page+1>=totalPages" @click="page++; load()">下一页</button>
    </div>
    <ul>
      <li v-for="c in claims" :key="c.claimId" style="margin:8px 0">
        认领#{{ c.claimId }} · 物品#{{ c.item?.itemId }} · 认领人#{{ c.claimer?.userId }} · 状态：{{ c.status }}
        <div style="margin-top:6px">
          <input v-model="c._reply" placeholder="回复备注" style="padding:4px"/>
          <button @click="approve(c)">通过</button>
          <button @click="reject(c)">拒绝</button>
        </div>
      </li>
    </ul>
  </div>
  </template>

<script setup lang="ts">
import { ref } from 'vue'
import api from '../utils/api'

const claims = ref<any[]>([])
const page = ref(0)
const size = ref(10)
const totalPages = ref(1)

async function load() {
  const { data } = await api.get('/api/claims/pending', { params: { page: page.value, size: size.value } })
  claims.value = (data.content || []).map((x:any) => ({ ...x, _reply: '' }))
  totalPages.value = data.totalPages || 1
}

async function approve(c: any) {
  await api.post(`/api/claims/${c.claimId}/approve`, null, { params: { reply: c._reply || undefined } })
  load()
}

async function reject(c: any) {
  await api.post(`/api/claims/${c.claimId}/reject`, null, { params: { reply: c._reply || undefined } })
  load()
}

load()
</script>


