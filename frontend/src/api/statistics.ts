import api from './client'
import type { ApiResponse, from '../types'

export interface StatisticsData {
  totalPlans: number
  totalTasks: number
  completedTasks: number
  completionRate: number
  todayPlans: number
  todayTasks: number
  todayCompleted: number
  weeklyHours: number
  planTypeDistribution: Record<string, number>
}

export const statisticsApi = {
  getOverview: async (): Promise<StatisticsData> => {
    const response = await api.get<ApiResponse<StatisticsData>>('/statistics/overview')
    return response.data.data
  },

  getPlanTypeDistribution: async (): Promise<Record<string, number>> => {
    const response = await api.get<ApiResponse<{ distribution: Record<string, number> }>>('/statistics/plan-type')
    return response.data.data.distribution
  }
}
