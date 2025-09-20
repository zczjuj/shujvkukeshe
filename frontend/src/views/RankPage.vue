<template>
  <div style="padding:16px">
    <h2>积分排行</h2>
    <button @click="load">刷新</button>
    <ol>
      <li v-for="u in users" :key="u.user_id">
        {{ u.username }} - {{ u.points }}
      </li>
    </ol>
  </div>
  </template>

<script setup lang="ts">
import { ref } from 'vue'
import api from '../utils/api'

const users = ref<any[]>([])

async function load() {
  const { data } = await api.get('/api/rank/top20')
  users.value = data
}

load()
</script>


