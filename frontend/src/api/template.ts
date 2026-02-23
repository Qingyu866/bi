import api from './client'
import type { PlanTemplate, ApiResponse } from '../types'

export const templateApi = {
  getPublic: async (): Promise<PlanTemplate[]> => {
    const response = await api.get<ApiResponse<PlanTemplate[]>>('/template/public')
    return response.data.data
  },

  getByType: async (taskType: string): Promise<PlanTemplate[]> => {
    const response = await api.get<ApiResponse<PlanTemplate[]>>(`/template/type/${taskType}`)
    return response.data.data
  },

  getById: async (id: number): Promise<PlanTemplate> => {
    const response = await api.get<ApiResponse<PlanTemplate>>(`/template/${id}`)
    return response.data.data
  },

  create: async (data: Partial<PlanTemplate>): Promise<PlanTemplate> => {
    const response = await api.post<ApiResponse<PlanTemplate>>('/template', data)
    return response.data.data
  },

  delete: async (id: number): Promise<void> => {
    await api.delete(`/template/${id}`)
  }
}

export const statisticsApi = {
  getOverview: async () => {
    const response = await api.get<ApiResponse<{
      totalPlans: number
      totalTasks: number
      completedTasks: number
      completionRate: number
    }>>('/statistics/overview')
    return response.data.data
  },

  getWeekly: async () => {
    const response = await api.get<ApiResponse<{
      weekStart: string
      weekEnd: string
      weekPlans: number
      weekTasks: number
      weekCompleted: number
    }>>('/statistics/weekly')
    return response.data.data
  },

  getPlanTypeDistribution: async () => {
    const response = await api.get<ApiResponse<{
      distribution: Record<string, number>
    }>>('/statistics/plan-type')
    return response.data.data
  },

  getTimeAllocation: async () => {
    const response = await api.get<ApiResponse<{
      totalEstimatedMinutes: number
      totalActualMinutes: number
      totalEstimatedHours: number
      totalActualHours: number
      timeEfficiency: number
    }>>('/statistics/time-allocation')
    return response.data.data
  }
}
