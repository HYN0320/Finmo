// src/pages/Signup.jsx
import { useState } from 'react'
import api from '../api/axios'
import { Link, useNavigate } from 'react-router-dom'

export default function Signup() {
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [confirmPassword, setConfirmPassword] = useState('')
  const [name, setName] = useState('')
  const [message, setMessage] = useState('')
  const [isSuccess, setIsSuccess] = useState(false)
  const navigate = useNavigate()

  const handleSubmit = async (e) => {
    e.preventDefault()
    setMessage('')

    if (password !== confirmPassword) {
      setIsSuccess(false)
      setMessage('비밀번호가 일치하지 않습니다!')
      return
    }

    try {
      await api.post('/api/auth/signup', { email, password, name })
      setIsSuccess(true)
      setMessage('회원가입 성공! 3초 후 로그인 페이지로 이동합니다...')
      setTimeout(() => navigate('/login'), 3000)
    } catch (err) {
      setIsSuccess(false)
      setMessage(err.response?.data || '회원가입 실패! 이미 있는 이메일인가요?')
    }
  }

  return (
    <div className="min-h-screen bg-gradient-to-br from-indigo-600 via-purple-600 to-pink-600 flex items-center justify-center p-6">
      <div className="w-full max-w-md">
        {/* finmo 로고 + 타이틀 */}
        <div className="text-center mb-10">
          <div className="inline-flex items-center justify-center w-20 h-20 bg-white/10 backdrop-blur-lg rounded-3xl shadow-2xl mb-6">
            <span className="text-4xl font-black text-white tracking-tighter">finmo</span>
          </div>
          <h1 className="text-5xl font-bold text-white mb-2">회원가입</h1>
          <p className="text-white/80 text-lg">당신의 자산을 한눈에</p>
        </div>

        <div className="bg-white/95 backdrop-blur-2xl rounded-3xl shadow-2xl p-10 border border-white/20">
          <form onSubmit={handleSubmit} className="space-y-6">
            {/* 이름 */}
            <div>
              <label className="block text-gray-700 font-semibold mb-2">이름</label>
              <input
                type="text"
                value={name}
                onChange={(e) => setName(e.target.value)}
                required
                className="w-full px-5 py-4 bg-gray-50 border-2 border-gray-200 rounded-2xl focus:border-indigo-500 focus:outline-none transition text-gray-800 font-medium"
                placeholder="홍길동"
              />
            </div>

            {/* 이메일 */}
            <div>
              <label className="block text-gray-700 font-semibold mb-2">이메일</label>
              <input
                type="email"
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                required
                className="w-full px-5 py-4 bg-gray-50 border-2 border-gray-200 rounded-2xl focus:border-indigo-500 focus:outline-none transition text-gray-800 font-medium"
                placeholder="you@finmo.com"
              />
            </div>

            {/* 비밀번호 */}
            <div>
              <label className="block text-gray-700 font-semibold mb-2">비밀번호</label>
              <input
                type="password"
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                required
                minLength="6"
                className="w-full px-5 py-4 bg-gray-50 border-2 border-gray-200 rounded-2xl focus:border-indigo-500 focus:outline-none transition"
                placeholder="6자리 이상"
              />
            </div>

            {/* 비밀번호 확인 */}
            <div>
              <label className="block text-gray-700 font-semibold mb-2">비밀번호 확인</label>
              <input
                type="password"
                value={confirmPassword}
                onChange={(e) => setConfirmPassword(e.target.value)}
                required
                className="w-full px-5 py-4 bg-gray-50 border-2 border-gray-200 rounded-2xl focus:border-indigo-500 focus:outline-none transition"
                placeholder="다시 입력해주세요"
              />
            </div>

            {/* 메시지 */}
            {message && (
              <div className={`p-4 rounded-2xl text-center font-bold text-lg transition-all ${
                isSuccess 
                  ? 'bg-green-100 text-green-700 border-2 border-green-300' 
                  : 'bg-red-100 text-red-700 border-2 border-red-300'
              }`}>
                {message}
              </div>
            )}

            {/* 제출 버튼 */}
            <button
              type="submit"
              className="w-full bg-gradient-to-r from-indigo-600 to-purple-600 text-white py-5 rounded-2xl font-bold text-xl hover:from-indigo-700 hover:to-purple-700 transition-all transform hover:scale-105 shadow-xl"
            >
              회원가입 완료
            </button>
          </form>

          {/* 로그인 링크 */}
          <div className="text-center mt-8">
            <p className="text-gray-600">
              이미 계정이 있나요?{' '}
              <Link to="/login" className="font-bold text-indigo-600 hover:text-indigo-800 hover:underline">
                로그인하기
              </Link>
            </p>
          </div>
        </div>

        {/* 하단 문구 */}
        <p className="text-center text-white/70 mt-8 text-sm">
          finmo와 함께 자산을 관리해보세요
        </p>
      </div>
    </div>
  )
}