import { useEffect, useState } from 'react'
import { Table, Button, Modal, Form, Input, Select, DatePicker, InputNumber, message, Tag, Space, Popconfirm } from 'antd'
import { PlusOutlined, EditOutlined, DeleteOutlined, PlayCircleOutlined, CheckCircleOutlined } from '@ant-design/icons'
import dayjs from 'dayjs'
import { planApi, taskApi, type TaskCreateRequest } from '../api/plan'
import type { Task, Plan } from '../types'

const { TextArea } = Input
const { Option } = Select
const { RangePicker } = DatePicker

export default function Tasks() {
  const [tasks, setTasks] = useState<Task[]>([])
  const [plans, setPlans] = useState<Plan[]>([])
  const [loading, setLoading] = useState(false)
  const [modalVisible, setModalVisible] = useState(false)
  const [editingTask, setEditingTask] = useState<Task | null>(null)
  const [form] = Form.useForm()
  const [messageApi, contextHolder] = message.useMessage()
  const [timingTasks, setTimingTasks] = useState<Record<string, { startTime: Date; intervalId?: NodeJS.Timeout }>>({})

  useEffect(() => {
    fetchData()
    return () => {
      Object.values(timingTasks).forEach(t => {
        if (t.intervalId) clearInterval(t.intervalId)
      })
    }
  }, [])

  const fetchData = async () => {
    try {
      setLoading(true)
      const plansData = await planApi.getAll()
      setPlans(plansData)
      
      const allTasks: Task[] = []
      for (const plan of plansData) {
        const tasksData = await taskApi.getByPlanId(plan.id)
        allTasks.push(...tasksData)
      }
      setTasks(allTasks)
    } catch (error) {
      messageApi.error('获取数据失败')
    } finally {
      setLoading(false)
    }
  }

  const handleCreate = () => {
    setEditingTask(null)
    form.resetFields()
    form.setFieldsValue({
      priority: 2
    })
    setModalVisible(true)
  }

  const handleEdit = (task: Task) => {
    setEditingTask(task)
    form.setFieldsValue({
      ...task,
      timeRange: task.startTime && task.endTime 
        ? [dayjs(task.startTime), dayjs(task.endTime)] 
        : undefined
    })
    setModalVisible(true)
  }

  const handleDelete = async (id: string) => {
    try {
      await taskApi.delete(id)
      messageApi.success('删除成功')
      fetchData()
    } catch (error) {
      messageApi.error('删除失败')
    }
  }

  const handleStartTask = async (task: Task) => {
    try {
      await taskApi.updateStatus(task.id, 'IN_PROGRESS')
      const startTime = new Date()
      setTimingTasks(prev => ({
        ...prev,
        [task.id]: { startTime }
      }))
      messageApi.success('任务已开始计时')
      fetchData()
    } catch (error) {
      messageApi.error('开始任务失败')
    }
  }

  const handleCompleteTask = async (task: Task) => {
    try {
      const timing = timingTasks[task.id]
      let actualMinutes = task.actualMinutes
      
      if (timing?.startTime) {
        const endTime = new Date()
        actualMinutes = Math.round((endTime.getTime() - timing.startTime.getTime()) / 60000)
        await taskApi.updateActualMinutes(task.id, actualMinutes)
        setTimingTasks(prev => {
          const next = { ...prev }
          delete next[task.id]
          return next
        })
      }
      
      await taskApi.updateStatus(task.id, 'COMPLETED')
      messageApi.success(`任务完成！实际用时 ${actualMinutes || 0} 分钟`)
      fetchData()
    } catch (error) {
      messageApi.error('完成任务失败')
    }
  }

  const handleStatusChange = async (id: string, status: string) => {
    try {
      await taskApi.updateStatus(id, status)
      messageApi.success('状态更新成功')
      fetchData()
    } catch (error) {
      messageApi.error('状态更新失败')
    }
  }

  const handleSubmit = async (values: TaskCreateRequest & { timeRange?: [dayjs.Dayjs, dayjs.Dayjs] }) => {
    try {
      const data: TaskCreateRequest = {
        ...values,
        startTime: values.timeRange?.[0]?.format('YYYY-MM-DD HH:mm'),
        endTime: values.timeRange?.[1]?.format('YYYY-MM-DD HH:mm')
      }
      
      if (editingTask) {
        await taskApi.update(editingTask.id, data)
        messageApi.success('更新成功')
      } else {
        await taskApi.create(data)
        messageApi.success('创建成功')
      }
      setModalVisible(false)
      fetchData()
    } catch (error) {
      messageApi.error(editingTask ? '更新失败' : '创建失败')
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

  const getPlanTitle = (planId: string) => {
    const plan = plans.find(p => p.id === planId)
    if (!plan) return '-'
    return plan.title || `${plan.planType} - ${plan.date}`
  }

  const columns = [
    {
      title: '主题',
      dataIndex: 'subject',
      key: 'subject'
    },
    {
      title: '所属计划',
      dataIndex: 'planId',
      key: 'planId',
      render: (planId: string) => getPlanTitle(planId)
    },
    {
      title: '开始时间',
      dataIndex: 'startTime',
      key: 'startTime',
      render: (time: string) => time ? dayjs(time).format('MM-DD HH:mm') : '-'
    },
    {
      title: '结束时间',
      dataIndex: 'endTime',
      key: 'endTime',
      render: (time: string) => time ? dayjs(time).format('MM-DD HH:mm') : '-'
    },
    {
      title: '预估时长',
      dataIndex: 'estimatedMinutes',
      key: 'estimatedMinutes',
      render: (minutes: number) => minutes ? `${minutes} 分钟` : '-'
    },
    {
      title: '实际时长',
      dataIndex: 'actualMinutes',
      key: 'actualMinutes',
      render: (minutes: number, record: Task) => {
        const timing = timingTasks[record.id]
        if (timing?.startTime && record.status === 'IN_PROGRESS') {
          const elapsed = Math.round((Date.now() - timing.startTime.getTime()) / 60000)
          return <Tag color="blue">{elapsed} 分钟（计时中）</Tag>
        }
        return minutes ? `${minutes} 分钟` : '-'
      }
    },
    {
      title: '优先级',
      dataIndex: 'priority',
      key: 'priority',
      render: (priority: number) => {
        const colors: Record<number, string> = { 1: 'red', 2: 'orange', 3: 'green', 4: 'default' }
        const labels: Record<number, string> = { 1: '紧急', 2: '高', 3: '中', 4: '低' }
        return <Tag color={colors[priority] || 'default'}>{labels[priority] || '中'}</Tag>
      }
    },
    {
      title: '状态',
      dataIndex: 'status',
      key: 'status',
      render: (status: string) => getStatusTag(status)
    },
    {
      title: '操作',
      key: 'action',
      render: (_: unknown, record: Task) => (
        <Space>
          {record.status === 'PENDING' && (
            <Button
              type="link"
              size="small"
              icon={<PlayCircleOutlined />}
              onClick={() => handleStartTask(record)}
            >
              开始
            </Button>
          )}
          {record.status === 'IN_PROGRESS' && (
            <Button
              type="link"
              size="small"
              icon={<CheckCircleOutlined />}
              onClick={() => handleCompleteTask(record)}
            >
              完成
            </Button>
          )}
          <Button
            type="link"
            size="small"
            icon={<EditOutlined />}
            onClick={() => handleEdit(record)}
          />
          <Popconfirm
            title="确定要删除这个任务吗？"
            onConfirm={() => handleDelete(record.id)}
          >
            <Button type="link" size="small" danger icon={<DeleteOutlined />} />
          </Popconfirm>
        </Space>
      )
    }
  ]

  return (
    <div>
      {contextHolder}
      <div className="flex justify-between items-center mb-4">
        <h2 className="text-xl font-bold">任务管理</h2>
        <Button type="primary" icon={<PlusOutlined />} onClick={handleCreate}>
          新建任务
        </Button>
      </div>

      <Table
        columns={columns}
        dataSource={tasks}
        rowKey="id"
        loading={loading}
        pagination={{ pageSize: 10 }}
      />

      <Modal
        title={editingTask ? '编辑任务' : '新建任务'}
        open={modalVisible}
        onCancel={() => setModalVisible(false)}
        footer={null}
        width={600}
      >
        <Form form={form} layout="vertical" onFinish={handleSubmit}>
          <Form.Item
            name="planId"
            label="所属计划"
            rules={[{ required: true, message: '请选择所属计划' }]}
          >
            <Select placeholder="请选择所属计划">
              {plans.map(plan => (
                <Option key={plan.id} value={plan.id}>{plan.title || `${plan.planType} - ${plan.date}`}</Option>
              ))}
            </Select>
          </Form.Item>
          <Form.Item
            name="subject"
            label="任务主题"
            rules={[{ required: true, message: '请输入任务主题' }]}
          >
            <Input placeholder="请输入任务主题" />
          </Form.Item>
          <Form.Item name="content" label="任务内容">
            <TextArea rows={3} placeholder="请输入任务内容" />
          </Form.Item>
          <Form.Item name="timeRange" label="时间范围">
            <RangePicker 
              showTime 
              className="w-full" 
              format="YYYY-MM-DD HH:mm"
            />
          </Form.Item>
          <Form.Item name="estimatedMinutes" label="预估时长（分钟）">
            <InputNumber min={0} max={480} className="w-full" />
          </Form.Item>
          <Form.Item name="priority" label="优先级">
            <Select>
              <Option value={1}>紧急</Option>
              <Option value={2}>高</Option>
              <Option value={3}>中</Option>
              <Option value={4}>低</Option>
            </Select>
          </Form.Item>
          <Form.Item>
            <Space>
              <Button type="primary" htmlType="submit">
                {editingTask ? '更新' : '创建'}
              </Button>
              <Button onClick={() => setModalVisible(false)}>取消</Button>
            </Space>
          </Form.Item>
        </Form>
      </Modal>
    </div>
  )
}
