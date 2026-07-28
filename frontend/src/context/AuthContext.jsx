import { createContext, useContext, useMemo, useState } from 'react'
import api from '../api/client'

const AuthContext = createContext(null)

export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => {
    const saved = localStorage.getItem('campushire_user')
    return saved ? JSON.parse(saved) : null
  })

  const save = (data) => {
    localStorage.setItem('campushire_token', data.token)
    localStorage.setItem('campushire_user', JSON.stringify(data))
    setUser(data)
  }

  const login = async (payload) => {
    const { data } = await api.post('/auth/login', payload)
    save(data)
    return data
  }

  const register = async (payload) => {
    const { data } = await api.post('/auth/register', payload)
    save(data)
    return data
  }

  const logout = () => {
    localStorage.removeItem('campushire_token')
    localStorage.removeItem('campushire_user')
    setUser(null)
  }

  const value = useMemo(
    () => ({ user, login, register, logout }),
    [user]
  )

  return (
    <AuthContext.Provider value={value}>
      {children}
    </AuthContext.Provider>
  )
}

export const useAuth = () => useContext(AuthContext)
