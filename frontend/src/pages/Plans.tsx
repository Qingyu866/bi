import { useEffect, useState } from 'react'
import { Table, Button, Modal, Form, Input, Select, DatePicker, InputNumber, message, Tag, Space, Popconfirm } from 'antd'
import { PlusOutlined, EditOutlined, DeleteOutlined } from '@ant-design/icons'
import dayjs from 'dayjs'
import { planApi, type PlanCreateRequest } from '../api/plan'
import type { Plan } from '../types'

const { TextArea } = Input
const { Option } = Select

export default function Plans() {
  const [plans, setPlans] = useState<Plan[]>([])
  const [loading, setLoading] = useState(false)
  const [modalVisible, setModalVisible] = useState(false)
  const [editingPlan, setEditingPlan] = useState<Plan | null>(null)
  const [form] = Form.useForm()
  const [messageApi, contextHolder] = message.useMessage()

  useEffect(() => {
    fetchPlans()
  }, [])

  const fetchPlans = async () => {
    try {
      setLoading(true)
      const data = await planApi.getAll()
      setPlans(data)
    } catch (error) {
      messageApi.error('获取计划列表失败')
    } finally {
      setLoading(false)
    }
  }

  const handleCreate = () => {
    setEditingPlan(null)
    form.resetFields()
    form.setFieldsValue({
      priority: 2,
      taskType: 'STUDY',
      planDate: dayjs()
    })
    setModalVisible(true)
  }

  const handleEdit = (plan: Plan) => {
    setEditingPlan(plan)
    form.setFieldsValue({
      ...plan,
      planDate: dayjs(plan.planDate)
    })
    setModalVisible(true)
  }

  const handleDelete = async (id: number) => {
    try {
      await planApi.delete(id)
      messageApi.success('删除成功')
      fetchPlans()
    } catch (error) {
      messageApi.error('删除失败')
    }
  }

  const handleStatusChange = async (id: number, status: string) => {
    try {
      await planApi.updateStatus(id, status)
      messageApi.success('状态更新成功')
      fetchPlans()
    } catch (error) {
      messageApi.error('状态更新失败')
    }
  }

  const handleSubmit = async (values: PlanCreateRequest) => {
    try {
      const data = {
        ...values,
        planDate: values.planDate
      }
      if (editingPlan) {
        await planApi.update(editingPlan.id, data)
        messageApi.success('更新成功')
      } else {
        await planApi.create(data)
        messageApi.success('创建成功')
      }
      setModalVisible(false)
      fetchPlans()
    } catch (error) {
      messageApi.error(editingPlan ? '更新失败' : '创建失败')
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

  const getTaskTypeLabel = (type: string) => {
    const labels: Record<string, string> = {
      STUDY: '学习计划',
      WORK: '工作计划',
      FITNESS: '健身计划',
      READING: '阅读计划',
      OTHER: '其他'
    }
    return labels[type] || type
  }

  const columns = [
    {
      title: '标题',
      dataIndex: 'title',
      key: 'title'
    },
    {
      title: '类型',
      dataIndex: 'taskType',
      key: 'taskType',
      render: (type: string) => getTaskTypeLabel(type)
    },
    {
      title: '计划日期',
      dataIndex: 'planDate',
      key: 'planDate'
    },
    {
      title: '总时长',
      dataIndex: 'totalHours',
      key: 'totalHours',
      render: (hours: number) => hours ? `${hours} 小时` : '-'
    },
    {
      title: '优先级',
      dataIndex: 'priority',
      key: 'priority',
      render: (priority: number) => {
        const colors = { 1: 'red', 2: 'orange', 3: 'green' }
        const labels = { 1: '高', 2: '中', 3: '低' }
        return <Tag color={colors[priority as keyof typeof colors]}>{labels[priority as keyof typeof labels]}</Tag>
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
      render: (_: unknown, record: Plan) => (
        <Space>
          <Button
            type="link"
            size="small"
            onClick={() => handleStatusChange(record.id, 'IN_PROGRESS')}
            disabled={record.status !== 'PENDING'}
          >
            开始
          </Button>
          <Button
            type="link"
            size="small"
            onClick={() => handleStatusChange(record.id, 'COMPLETED')}
            disabled={record.status === 'COMPLETED'}
          >
            完成
          </Button>
          <Button
            type="link"
            size="small"
            icon={<EditOutlined />}
            onClick={() => handleEdit(record)}
          />
          <Popconfirm
            title="确定要删除这个计划吗？"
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
        <h2 className="text-xl font-bold">计划管理</h2>
        <Button type="primary" icon={<PlusOutlined />} onClick={handleCreate}>
          新建计划
        </Button>
      </div>

      <Table
        columns={columns}
        dataSource={plans}
        rowKey="id"
        loading={loading}
        pagination={{ pageSize: 10 }}
      />

      <Modal
        title={editingPlan ? '编辑计划' : '新建计划'}
        open={modalVisible}
        onCancel={() => setModalVisible(false)}
        footer={null}
        width={600}
      >
        <Form form={form} layout="vertical" onFinish={handleSubmit}>
          <Form.Item
            name="title"
            label="计划标题"
            rules={[{ required: true, message: '请输入计划标题' }]}
          >
            <Input placeholder="请输入计划标题" />
          </Form.Item>
          <Form.Item name="description" label="计划描述">
            <TextArea rows={3} placeholder="请输入计划描述" />
          </Form.Item>
          <Form.Item
            name="taskType"
            label="任务类型"
            rules={[{ required: true, message: '请选择任务类型' }]}
          >
            <Select placeholder="请选择任务类型">
              <Option value="STUDY">学习计划</Option>
              <Option value="WORK">工作计划</Option>
              <Option value="FITNESS">健身计划</Option>
              <Option value="READING">阅读计划</Option>
              <Option value="OTHER">其他</Option>
            </Select>
          </Form.Item>
          <Form.Item
            name="planDate"
            label="计划日期"
            rules={[{ required: true, message: '请选择计划日期' }]}
          >
            <DatePicker className="w-full" />
          </Form.Item>
          <Form.Item name="totalHours" label="总时长（小时）">
            <InputNumber min={0} max={24} step={0.5} className="w-full" />
          </Form.Item>
          <Form.Item name="priority" label="优先级">
            <Select>
              <Option value={1}>高</Option>
              <Option value={2}>中</Option>
              <Option value={3}>低</Option>
            </Select>
          </Form.Item>
          <Form.Item>
            <Space>
              <Button type="primary" htmlType="submit">
                {editingPlan ? '更新' : '创建'}
              </Button>
              <Button onClick={() => setModalVisible(false)}>取消</Button>
            </Space>
          </Form.Item>
        </Form>
      </Modal>
    </div>
  )
}
