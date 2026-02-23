import { useEffect, useState } from 'react'
import { Row, Col, Card, Statistic, List, Tag, Spin } from 'antd'
import {
  CalendarOutlined,
  CheckCircleOutlined,
  ClockCircleOutlined,
  PercentageOutlined
} from '@ant-design/icons'
import ReactECharts from 'echarts-for-react'
import { planApi, taskApi } from '../api/plan'
import { statisticsApi } from '../api/template'
import type { Plan, Task } from '../types'

export default function Dashboard() {
  const [loading, setLoading] = useState(true)
  const [stats, setStats] = useState({
    totalPlans: 0,
    totalTasks: 0,
    completedTasks: 0,
    completionRate: 0
  })
  const [todayPlans, setTodayPlans] = useState<Plan[]>([])
  const [pendingTasks, setPendingTasks] = useState<Task[]>([])

  useEffect(() => {
    fetchData()
  }, [])

  const fetchData = async () => {
    try {
      setLoading(true)
      const today = new Date().toISOString().split('T')[0]
      
      const [overviewData, plansData] = await Promise.all([
        statisticsApi.getOverview(),
        planApi.getByDate(today, 1, 5)
      ])

      setStats(overviewData)
      setTodayPlans(plansData.records)

      if (plansData.records.length > 0) {
        const tasks = await taskApi.getByPlanId(plansData.records[0].id)
        setPendingTasks(tasks.filter(t => t.status === 'PENDING'))
      }
    } catch (error) {
      console.error('Failed to fetch dashboard data:', error)
    } finally {
      setLoading(false)
    }
  }

  const getStatusTag = (status: string) => {
    const colors: Record<string, string> = {
      PENDING: 'default',
      IN_PROGRESS: 'processing',
      COMPLETED: 'success',
      CANCELLED: 'error'
    }
    const labels: Record<string, string> = {
      PENDING: '待处理',
      IN_PROGRESS: '进行中',
      COMPLETED: '已完成',
      CANCELLED: '已取消'
    }
    return <Tag color={colors[status]}>{labels[status] || status}</Tag>
  }

  const getTaskTypeChartOption = () => ({
    title: {
      text: '任务类型分布',
      left: 'center'
    },
    tooltip: {
      trigger: 'item'
    },
    legend: {
      orient: 'vertical',
      left: 'left'
    },
    series: [
      {
        type: 'pie',
        radius: '50%',
        data: [
          { value: stats.totalPlans, name: '学习计划' },
          { value: stats.totalTasks, name: '工作任务' }
        ],
        emphasis: {
          itemStyle: {
            shadowBlur: 10,
            shadowOffsetX: 0,
            shadowColor: 'rgba(0, 0, 0, 0.5)'
          }
        }
      }
    ]
  })

  if (loading) {
    return (
      <div className="flex justify-center items-center h-64">
        <Spin size="large" />
      </div>
    )
  }

  return (
    <div>
      <h2 className="text-xl font-bold mb-6">仪表盘</h2>
      
      <Row gutter={[16, 16]}>
        <Col xs={24} sm={12} lg={6}>
          <Card>
            <Statistic
              title="总计划数"
              value={stats.totalPlans}
              prefix={<CalendarOutlined />}
              valueStyle={{ color: '#1890ff' }}
            />
          </Card>
        </Col>
        <Col xs={24} sm={12} lg={6}>
          <Card>
            <Statistic
              title="总任务数"
              value={stats.totalTasks}
              prefix={<ClockCircleOutlined />}
              valueStyle={{ color: '#722ed1' }}
            />
          </Card>
        </Col>
        <Col xs={24} sm={12} lg={6}>
          <Card>
            <Statistic
              title="已完成任务"
              value={stats.completedTasks}
              prefix={<CheckCircleOutlined />}
              valueStyle={{ color: '#52c41a' }}
            />
          </Card>
        </Col>
        <Col xs={24} sm={12} lg={6}>
          <Card>
            <Statistic
              title="完成率"
              value={stats.completionRate}
              precision={2}
              suffix="%"
              prefix={<PercentageOutlined />}
              valueStyle={{ color: '#faad14' }}
            />
          </Card>
        </Col>
      </Row>

      <Row gutter={[16, 16]} className="mt-6">
        <Col xs={24} lg={12}>
          <Card title="今日计划">
            <List
              dataSource={todayPlans}
              renderItem={(plan) => (
                <List.Item>
                  <List.Item.Meta
                    title={plan.title}
                    description={plan.description}
                  />
                  {getStatusTag(plan.status)}
                </List.Item>
              )}
              locale={{ emptyText: '今日暂无计划' }}
            />
          </Card>
        </Col>
        <Col xs={24} lg={12}>
          <Card title="待处理任务">
            <List
              dataSource={pendingTasks.slice(0, 5)}
              renderItem={(task) => (
                <List.Item>
                  <List.Item.Meta
                    title={task.subject}
                    description={`预估时长: ${task.estimatedMinutes || 0} 分钟`}
                  />
                  {getStatusTag(task.status)}
                </List.Item>
              )}
              locale={{ emptyText: '暂无待处理任务' }}
            />
          </Card>
        </Col>
      </Row>

      <Row gutter={[16, 16]} className="mt-6">
        <Col span={24}>
          <Card>
            <ReactECharts option={getTaskTypeChartOption()} />
          </Card>
        </Col>
      </Row>
    </div>
  )
}
