export interface User {
  id: number
  username: string
  email: string
  nickname: string
  avatar: string
  status: number
  role: string
}

export interface LoginRequest {
  username: string
  password: string
}

export interface RegisterRequest {
  username: string
  password: string
  email?: string
  nickname?: string
}

export interface LoginResult {
  token: string
  userInfo: User
}

export interface Plan {
  id: string
  userId: string
  title: string
  description: string
  planType: string
  date: string
  totalHours: number
  status: string
  createdAt: string
  updatedAt: string
  tasks?: Task[]
}

export interface Task {
  id: string
  planId: string
  userId: string
  subject: string
  content: string
  startTime: string
  endTime: string
  priority: number
  estimatedMinutes: number
  actualMinutes: number
  status: string
  createdAt: string
  updatedAt: string
}

export interface PlanTemplate {
  id: number
  name: string
  description: string
  taskType: string
  templateContent: string
  isPublic: number
  creatorId: number
  createdAt: string
  updatedAt: string
}

export interface Statistics {
  totalPlans: number
  totalTasks: number
  completedTasks: number
  completionRate: number
}

export interface ApiResponse<T> {
  code: number
  message: string
  data: T
}

export interface PageResponse<T> {
  current: number
  size: number
  total: number
  records: T[]
}
