<template>
  <div style="padding:16px; max-width:360px">
    <h2>注册</h2>
    <form @submit.prevent="register">
      <div><input v-model="username" placeholder="用户名" required style="padding:6px; width:100%"/></div>
      <div><input v-model="password" type="password" placeholder="密码" required style="padding:6px; width:100%; margin-top:8px"/></div>
      <div><input v-model="studentId" placeholder="学号/工号(可选)" style="padding:6px; width:100%; margin-top:8px"/></div>
      <div><input v-model="mobile" placeholder="手机号(可选)" style="padding:6px; width:100%; margin-top:8px"/></div>
      <button style="margin-top:8px; padding:6px 10px; width:100%">注册并登录</button>
    </form>
    <div v-if="err" style="color:#c00; margin-top:8px">{{ err }}</div>
  </div>
  </template>

<script setup lang="ts">
import { ref } from 'vue'
import api from '../utils/api'
import { useAuthStore } from '../stores/auth'
import { useRouter } from 'vue-router'

const router = useRouter()
const auth = useAuthStore()
const username = ref('')
const password = ref('')
const studentId = ref('')
const mobile = ref('')
const err = ref('')

async function register() {
  try {
    const { data } = await api.post('/api/auth/register', {
      username: username.value,
      password: password.value,
      studentId: studentId.value || undefined,
      mobile: mobile.value || undefined
    })
    auth.setAuth(data.token, { userId: data.userId, username: username.value })
    router.push('/')
  } catch (e: any) {
    err.value = e?.response?.data?.message || '注册失败'
  }
}
</script>


