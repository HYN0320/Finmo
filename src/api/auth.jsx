import api from './axios';

export const login = async (email, password) => {
  const res = await api.post('/api/auth/login', { email, password });
  const token = res.data;
  localStorage.setItem('accessToken', token);
  return token;
};

export const getMe = async () => {
  const res = await api.get('/api/user/me');
  return res.data;
};

export const logout = () => {
  localStorage.removeItem('accessToken');
    window.location.replace("/login")
};