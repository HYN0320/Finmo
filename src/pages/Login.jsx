// src/pages/Login.jsx
import { useState } from 'react'
import api from '../api/axios'

export default function Login() {
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [message, setMessage] = useState('')


  const handleLogin = async (e) => {
    e.preventDefault()
    setMessage('')

    try {
      // 1. 로그인해서 토큰 받기
      const res = await api.post('/api/auth/login', { email, password })
      const token = res.data
      localStorage.setItem('accessToken', token)

      // 2. 바로 /dashboard로 이동! (useAuth가 알아서 따라잡음)
window.location.replace("/dashboard")
    } catch (err) {
      console.log(err)
      setMessage('이메일 또는 비밀번호가 틀렸습니다.')
    }
  }

  return (
    <div className="min-h-screen bg-gradient-to-br from-indigo-600 via-purple-600 to-pink-600 flex items-center justify-center p-6">
      <div className="w-full max-w-md">
        <div className="text-center mb-10">
          <div className="inline-flex items-center justify-center w-20 h-20 bg-white/10 backdrop-blur-lg rounded-3xl shadow-2xl mb-6">
            <span className="text-4xl font-black text-white tracking-tighter">finmo</span>
          </div>
          <h1 className="text-5xl font-bold text-white mb-2">로그인</h1>
        </div>

        <div className="bg-white/95 backdrop-blur-2xl rounded-3xl shadow-2xl p-10 border border-white/20">
          <form onSubmit={handleLogin} className="space-y-6">
            <input
              type="email"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              placeholder="이메일"
              required
              className="w-full px-5 py-4 bg-gray-50 border-2 border-gray-200 rounded-2xl focus:border-indigo-500 outline-none transition"
            />
            <input
              type="password"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              placeholder="비밀번호"
              required
              className="w-full px-5 py-4 bg-gray-50 border-2 border-gray-200 rounded-2xl focus:border-indigo-500 outline-none transition"
            />

            {message && (
              <p className="text-red-600 text-center font-bold bg-red-100 p-3 rounded-xl">
                {message}
              </p>
            )}

            <button
              type="submit"
              className="w-full bg-gradient-to-r from-indigo-600 to-purple-600 text-white py-5 rounded-2xl font-bold text-xl hover:from-indigo-700 hover:to-purple-700 transition-all transform hover:scale-105 shadow-xl"
            >
              로그인
            </button>
          </form>

          <div className="text-center mt-8">
            <p className="text-gray-600">
              계정이 없나요?{' '}
              <a href="/signup" className="font-bold text-indigo-600 hover:underline">
                회원가입하기
              </a>
            </p>
          </div>
        </div>
      </div>
    </div>
  )
}