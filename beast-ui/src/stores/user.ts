import { defineStore } from 'pinia'
import { ref } from 'vue'
import request from '../utils/request'

export interface UserInfo {
  id: number
  username: string
  nickname: string
  avatar: string
  phone: string
  userType: string
}

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref<UserInfo | null>(null)

  async function login(username: string, password: string) {
    const res: any = await request.post('/auth/login', { username, password })
    token.value = res.data
    localStorage.setItem('token', res.data)
    await fetchUserInfo()
  }

  async function register(data: { username: string; password: string; nickname: string; phone?: string; userType?: string }) {
    const res: any = await request.post('/auth/register', data)
    token.value = res.data
    localStorage.setItem('token', res.data)
    await fetchUserInfo()
  }

  async function fetchUserInfo() {
    const res: any = await request.get('/auth/info')
    userInfo.value = res.data
  }

  function logout() {
    request.post('/auth/logout').catch(() => {})
    token.value = ''
    userInfo.value = null
    localStorage.removeItem('token')
  }

  const isLoggedIn = () => !!token.value
  const isTeacher = () => userInfo.value?.userType === 'ADMIN' || userInfo.value?.userType === 'TEACHER'
  const isStudent = () => userInfo.value?.userType === 'STUDENT'
  const isParent = () => userInfo.value?.userType === 'PARENT'

  return { token, userInfo, login, register, fetchUserInfo, logout, isLoggedIn, isTeacher, isStudent, isParent }
})
