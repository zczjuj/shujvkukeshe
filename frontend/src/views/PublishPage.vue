<template>
  <div style="padding:16px">
    <h2>发布失物</h2>
    <form @submit.prevent="submit">
      <div><input v-model="name" placeholder="名称" required style="padding:6px; width:320px"/></div>
      <div><textarea v-model="description" placeholder="描述" style="padding:6px; width:320px; height:100px"></textarea></div>
      <div><input v-model="address" placeholder="丢失地点" style="padding:6px; width:320px"/></div>
      <div style="margin-top:8px">
        <input type="file" @change="onFile" accept="image/*"/>
        <div v-if="preview" style="margin-top:8px">
          <img :src="preview" alt="预览" style="max-width:200px; border:1px solid #eee"/>
        </div>
      </div>
      <button style="margin-top:8px; padding:6px 10px">发布</button>
    </form>
    <div v-if="msg" style="margin-top:10px; color:#42b883">{{ msg }}</div>
  </div>
  </template>

<script setup lang="ts">
import { ref } from 'vue'
import api from '../utils/api'
import { useAuthStore } from '../stores/auth'

const name = ref('')
const description = ref('')
const address = ref('')
const msg = ref('')
const auth = useAuthStore()
const file = ref<File | null>(null)
const preview = ref('')

function onFile(e: Event) {
  const input = e.target as HTMLInputElement
  const f = input.files?.[0]
  if (!f) return
  file.value = f
  preview.value = URL.createObjectURL(f)
}

async function submit() {
  const payload = { name: name.value, description: description.value, address: address.value }
  let imageUrl: string | undefined
  if (file.value) {
    const fd = new FormData()
    fd.append('file', file.value)
    const { data: up } = await api.post('/api/upload', fd, { headers: { 'Content-Type': 'multipart/form-data' } })
    imageUrl = up.url
  }
  if (imageUrl) (payload as any).imageUrl = imageUrl
  const { data } = await api.post('/api/items', payload as any, { params: { publisherId: auth.user?.userId } })
  msg.value = `创建成功：${data.itemId} - ${data.name}`
}
</script>


