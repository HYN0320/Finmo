import { useState, useEffect } from 'react'
import { getMe } from '../api/auth'

export const useAuth = () => {
  const [user, setUser] = useState(null)
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    const initAuth = async () => {
      const token = localStorage.getItem('accessToken')
      if (!token) {
        setLoading(false)
        return
      }

      try {
        const userData = await getMe()
        setUser(userData)
      } catch (error) {
        console.error('인증 실패:', error)
        localStorage.removeItem('accessToken')
      } finally {
        setLoading(false)  // ← 여기서만 호출! 완벽!
      }
    }

    initAuth()
  }, [])  // 빈 배열 → 딱 한 번만 실행

  const logout = () => {
    localStorage.removeItem('accessToken')
    setUser(null)
    window.location.replace("/login")
  }

  return { user, loading, logout }
}