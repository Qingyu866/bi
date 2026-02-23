import api from './client'
import type { ApiResponse } from '../types'

interface ChatMessage {
  id: number
  role: 'user' | 'assistant'
  content: string
  createdAt: string
}

export const aiApi = {
  chat: async (query: string): Promise<ChatMessage> => {
    const response = await api.post<ApiResponse<ChatMessage>>('/ai/chat', { query })
    return response.data.data
  },

  getHistory: async (): Promise<ChatMessage[]> => {
    const response = await api.get<ApiResponse<ChatMessage[]>>('/ai/history')
    return response.data.data
  },

  clearHistory: async (): Promise<void> => {
    await api.delete('/ai/history')
  },

  generatePlan: async (description: string): Promise<string> => {
    const response = await api.post<ApiResponse<{ response: string }>>('/ai/plan/generate', { description })
    return response.data.data.response
  },

  breakdownTask: async (taskDescription: string, planId?: number): Promise<string> => {
    const response = await api.post<ApiResponse<{ response: string }>>('/ai/task/breakdown', {
      taskDescription,
      planId: planId?.toString()
    })
    return response.data.data.response
  }
}
