<template>
  <div>
    <nav style="display:flex; gap:12px; padding:12px; border-bottom:1px solid #eee">
      <router-link to="/">失物列表</router-link>
      <router-link to="/publish">发布失物</router-link>
      <router-link to="/claims">我的认领</router-link>
      <router-link to="/rank">积分排行</router-link>
      <span style="margin-left:auto"></span>
      <template v-if="isAuthed">
        <span>已登录：{{ user?.username }}</span>
        <a href="#" @click.prevent="logout">退出</a>
      </template>
      <template v-else>
        <router-link to="/login">登录</router-link>
      </template>
    </nav>
    <router-view />
  </div>
  </template>

<script setup lang="ts">
import { storeToRefs } from 'pinia'
import { useAuthStore } from './stores/auth'
const auth = useAuthStore()
const { isAuthed, user } = storeToRefs(auth)
function logout(){ auth.logout() }
</script>

<style>
body { margin: 0; font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Oxygen, Ubuntu, Cantarell, 'Helvetica Neue', 'Noto Sans SC', 'Noto Sans', 'PingFang SC', 'Hiragino Sans GB', Arial, 'Microsoft YaHei', sans-serif; }
a { text-decoration: none; color: #333 }
a.router-link-active { color: #42b883 }
</style>


