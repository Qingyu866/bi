import api from './client'
import type { LoginRequest, RegisterRequest, LoginResult, User, ApiResponse } from '../types'

export const authApi = {
  login: async (data: LoginRequest): Promise<LoginResult> => {
    const response = await api.post<ApiResponse<LoginResult>>('/user/login', data)
    return response.data.data
  },

  register: async (data: RegisterRequest): Promise<LoginResult> => {
    const response = await api.post<ApiResponse<LoginResult>>('/user/register', data)
    return response.data.data
  },

  logout: async (): Promise<void> => {
    await api.post('/user/logout')
  },

  getUserInfo: async (): Promise<User> => {
    const response = await api.get<ApiResponse<User>>('/user/info')
    return response.data.data
  },

  updateUserInfo: async (data: Partial<User>): Promise<User> => {
    const response = await api.put<ApiResponse<User>>('/user/update', data)
    return response.data.data
  }
}
