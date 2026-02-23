import { useEffect, useState } from 'react'
import { Row, Col, Card, Statistic, Spin } from 'antd'
import {
  CalendarOutlined,
  CheckCircleOutlined,
  ClockCircleOutlined,
  PercentageOutlined
} from '@ant-design/icons'
import ReactECharts from 'echarts-for-react'
import { statisticsApi } from '../api/template'

export default function Statistics() {
  const [loading, setLoading] = useState(true)
  const [overview, setOverview] = useState({
    totalPlans: 0,
    totalTasks: 0,
    completedTasks: 0,
    completionRate: 0
  })
  const [weekly, setWeekly] = useState({
    weekStart: '',
    weekEnd: '',
    weekPlans: 0,
    weekTasks: 0,
    weekCompleted: 0
  })
  const [planTypeDistribution, setPlanTypeDistribution] = useState<Record<string, number>>({})
  const [timeAllocation, setTimeAllocation] = useState({
    totalEstimatedMinutes: 0,
    totalActualMinutes: 0,
    totalEstimatedHours: 0,
    totalActualHours: 0,
    timeEfficiency: 0
  })

  useEffect(() => {
    fetchData()
  }, [])

  const fetchData = async () => {
    try {
      setLoading(true)
      const [overviewData, weeklyData, distributionData, timeData] = await Promise.all([
        statisticsApi.getOverview(),
        statisticsApi.getWeekly(),
        statisticsApi.getPlanTypeDistribution(),
        statisticsApi.getTimeAllocation()
      ])

      setOverview(overviewData)
      setWeekly(weeklyData)
      setTaskTypeDistribution(distributionData.distribution)
      setTimeAllocation(timeData)
    } catch (error) {
      console.error('Failed to fetch statistics:', error)
    } finally {
      setLoading(false)
    }
  }

  const getTaskTypeChartOption = () => {
    const data = Object.entries(taskTypeDistribution).map(([name, value]) => {
      const labels: Record<string, string> = {
        STUDY: '学习计划',
        WORK: '工作计划',
        FITNESS: '健身计划',
        READING: '阅读计划',
        OTHER: '其他'
      }
      return { value, name: labels[name] || name }
    })

    return {
      title: {
        text: '任务类型分布',
        left: 'center'
      },
      tooltip: {
        trigger: 'item',
        formatter: '{b}: {c} ({d}%)'
      },
      legend: {
        orient: 'vertical',
        left: 'left',
        top: 'middle'
      },
      series: [
        {
          type: 'pie',
          radius: ['40%', '70%'],
          avoidLabelOverlap: false,
          itemStyle: {
            borderRadius: 10,
            borderColor: '#fff',
            borderWidth: 2
          },
          label: {
            show: false,
            position: 'center'
          },
          emphasis: {
            label: {
              show: true,
              fontSize: 16,
              fontWeight: 'bold'
            }
          },
          labelLine: {
            show: false
          },
          data
        }
      ]
    }
  }

  const getTimeChartOption = () => {
    return {
      title: {
        text: '时间分配对比',
        left: 'center'
      },
      tooltip: {
        trigger: 'axis'
      },
      legend: {
        data: ['预估时长', '实际时长'],
        bottom: 0
      },
      xAxis: {
        type: 'category',
        data: ['总时长']
      },
      yAxis: {
        type: 'value',
        name: '小时'
      },
      series: [
        {
          name: '预估时长',
          type: 'bar',
          data: [timeAllocation.totalEstimatedHours],
          itemStyle: { color: '#1890ff' }
        },
        {
          name: '实际时长',
          type: 'bar',
          data: [timeAllocation.totalActualHours],
          itemStyle: { color: '#52c41a' }
        }
      ]
    }
  }

  const getWeeklyChartOption = () => {
    return {
      title: {
        text: '本周完成情况',
        left: 'center'
      },
      tooltip: {
        trigger: 'axis'
      },
      xAxis: {
        type: 'category',
        data: ['计划数', '任务数', '已完成']
      },
      yAxis: {
        type: 'value'
      },
      series: [
        {
          data: [weekly.weekPlans, weekly.weekTasks, weekly.weekCompleted],
          type: 'bar',
          itemStyle: {
            color: (params: { dataIndex: number }) => {
              const colors = ['#1890ff', '#722ed1', '#52c41a']
              return colors[params.dataIndex]
            }
          }
        }
      ]
    }
  }

  if (loading) {
    return (
      <div className="flex justify-center items-center h-64">
        <Spin size="large" />
      </div>
    )
  }

  return (
    <div>
      <h2 className="text-xl font-bold mb-6">数据分析</h2>

      <Row gutter={[16, 16]}>
        <Col xs={24} sm={12} lg={6}>
          <Card>
            <Statistic
              title="总计划数"
              value={overview.totalPlans}
              prefix={<CalendarOutlined />}
              valueStyle={{ color: '#1890ff' }}
            />
          </Card>
        </Col>
        <Col xs={24} sm={12} lg={6}>
          <Card>
            <Statistic
              title="总任务数"
              value={overview.totalTasks}
              prefix={<ClockCircleOutlined />}
              valueStyle={{ color: '#722ed1' }}
            />
          </Card>
        </Col>
        <Col xs={24} sm={12} lg={6}>
          <Card>
            <Statistic
              title="已完成任务"
              value={overview.completedTasks}
              prefix={<CheckCircleOutlined />}
              valueStyle={{ color: '#52c41a' }}
            />
          </Card>
        </Col>
        <Col xs={24} sm={12} lg={6}>
          <Card>
            <Statistic
              title="完成率"
              value={overview.completionRate}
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
          <Card>
            <ReactECharts option={getTaskTypeChartOption()} />
          </Card>
        </Col>
        <Col xs={24} lg={12}>
          <Card>
            <ReactECharts option={getWeeklyChartOption()} />
          </Card>
        </Col>
      </Row>

      <Row gutter={[16, 16]} className="mt-6">
        <Col span={24}>
          <Card>
            <ReactECharts option={getTimeChartOption()} />
          </Card>
        </Col>
      </Row>

      <Row gutter={[16, 16]} className="mt-6">
        <Col span={24}>
          <Card title="时间效率">
            <Statistic
              title="时间利用效率"
              value={timeAllocation.timeEfficiency}
              precision={2}
              suffix="%"
              valueStyle={{
                color: timeAllocation.timeEfficiency >= 80 ? '#52c41a' : 
                       timeAllocation.timeEfficiency >= 50 ? '#faad14' : '#ff4d4f'
              }}
            />
            <p className="text-gray-500 mt-2">
              预估总时长: {timeAllocation.totalEstimatedHours} 小时 | 
              实际总时长: {timeAllocation.totalActualHours} 小时
            </p>
          </Card>
        </Col>
      </Row>
    </div>
  )
}
