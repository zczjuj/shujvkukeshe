<template>
  <div style="padding:16px">
    <h2>我的认领</h2>
    <button @click="load">刷新</button>
    <ul>
      <li v-for="c in claims" :key="c.claimId" style="margin:8px 0">
        物品#{{ c.item?.itemId }} - 状态：{{ c.status }}
        <span v-if="c.reply" style="color:#666">（{{ c.reply }}）</span>
      </li>
    </ul>
  </div>
  </template>

<script setup lang="ts">
import { ref } from 'vue'
import api from '../utils/api'
import { useAuthStore } from '../stores/auth'

const auth = useAuthStore()
const claims = ref<any[]>([])

async function load() {
  if (!auth.user) return
  const { data } = await api.get('/api/claims/my', { params: { userId: auth.user.userId } })
  claims.value = data
}

load()
</script>


