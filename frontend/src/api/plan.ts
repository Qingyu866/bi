import api from './client'
import type { Plan, Task, ApiResponse, PageResponse } from '../types'

export interface PlanCreateRequest {
  title?: string
  description?: string
  planType: string
  date: string
  totalHours?: number
  status?: string
}

export const planApi = {
  create: async (data: PlanCreateRequest): Promise<Plan> => {
    const response = await api.post<ApiResponse<Plan>>('/plan', data)
    return response.data.data
  },

  getById: async (id: string): Promise<Plan> => {
    const response = await api.get<ApiResponse<Plan>>(`/plan/${id}`)
    return response.data.data
  },

  getByDate: async (date: string, pageNum = 1, pageSize = 10): Promise<PageResponse<Plan>> => {
    const response = await api.get<ApiResponse<PageResponse<Plan>>>(`/plan/date/${date}`, {
      params: { pageNum, pageSize }
    })
    return response.data.data
  },

  getByDateRange: async (startDate: string, endDate: string, pageNum = 1, pageSize = 10): Promise<PageResponse<Plan>> => {
    const response = await api.get<ApiResponse<PageResponse<Plan>>>('/plan/range', {
      params: { startDate, endDate, pageNum, pageSize }
    })
    return response.data.data
  },

  getAll: async (): Promise<Plan[]> => {
    const response = await api.get<ApiResponse<Plan[]>>('/plan/all')
    return response.data.data
  },

  update: async (id: string, data: PlanCreateRequest): Promise<Plan> => {
    const response = await api.put<ApiResponse<Plan>>(`/plan/${id}`, data)
    return response.data.data
  },

  updateStatus: async (id: string, status: string): Promise<void> => {
    await api.put(`/plan/${id}/status`, null, { params: { status } })
  },

  delete: async (id: string): Promise<void> => {
    await api.delete(`/plan/${id}`)
  }
}

export interface TaskCreateRequest {
  planId: string
  subject: string
  content?: string
  startTime?: string
  endTime?: string
  priority?: number
  estimatedMinutes?: number
}

export const taskApi = {
  create: async (data: TaskCreateRequest): Promise<Task> => {
    const response = await api.post<ApiResponse<Task>>('/task', data)
    return response.data.data
  },

  getById: async (id: string): Promise<Task> => {
    const response = await api.get<ApiResponse<Task>>(`/task/${id}`)
    return response.data.data
  },

  getByPlanId: async (planId: string): Promise<Task[]> => {
    const response = await api.get<ApiResponse<Task[]>>(`/task/plan/${planId}`)
    return response.data.data
  },

  update: async (id: string, data: TaskCreateRequest): Promise<Task> => {
    const response = await api.put<ApiResponse<Task>>(`/task/${id}`, data)
    return response.data.data
  },

  updateStatus: async (id: string, status: string): Promise<void> => {
    await api.put(`/task/${id}/status`, null, { params: { status } })
  },

  updateActualMinutes: async (id: string, actualMinutes: number): Promise<void> => {
    await api.put(`/task/${id}/actual`, null, { params: { actualMinutes } })
  },

  delete: async (id: string): Promise<void> => {
    await api.delete(`/task/${id}`)
  }
}
