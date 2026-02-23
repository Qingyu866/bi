import { useEffect, useState } from 'react'
import { Form, Input, Button, Card, Avatar, message } from 'antd'
import { UserOutlined } from '@ant-design/icons'
import { authApi } from '../api/auth'
import { useAuthStore } from '../stores/authStore'
import type { User } from '../types'

export default function Profile() {
  const { user, setUser } = useAuthStore()
  const [form] = Form.useForm()
  const [loading, setLoading] = useState(false)
  const [messageApi, contextHolder] = message.useMessage()

  useEffect(() => {
    if (user) {
      form.setFieldsValue(user)
    }
  }, [user, form])

  const handleSubmit = async (values: Partial<User>) => {
    try {
      setLoading(true)
      const updatedUser = await authApi.updateUserInfo(values)
      setUser(updatedUser)
      messageApi.success('更新成功')
    } catch (error) {
      messageApi.error('更新失败')
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="max-w-2xl mx-auto">
      {contextHolder}
      <h2 className="text-xl font-bold mb-6">个人信息</h2>

      <Card>
        <div className="flex items-center gap-6 mb-6">
          <Avatar size={80} icon={<UserOutlined />} src={user?.avatar} />
          <div>
            <h3 className="text-lg font-medium">{user?.nickname || user?.username}</h3>
            <p className="text-gray-500">{user?.email || '未设置邮箱'}</p>
          </div>
        </div>

        <Form
          form={form}
          layout="vertical"
          onFinish={handleSubmit}
          initialValues={user || {}}
        >
          <Form.Item name="username" label="用户名">
            <Input disabled />
          </Form.Item>

          <Form.Item
            name="nickname"
            label="昵称"
            rules={[{ max: 50, message: '昵称不能超过50个字符' }]}
          >
            <Input placeholder="请输入昵称" />
          </Form.Item>

          <Form.Item
            name="email"
            label="邮箱"
            rules={[
              { type: 'email', message: '请输入有效的邮箱地址' }
            ]}
          >
            <Input placeholder="请输入邮箱" />
          </Form.Item>

          <Form.Item>
            <Button type="primary" htmlType="submit" loading={loading}>
              保存修改
            </Button>
          </Form.Item>
        </Form>
      </Card>
    </div>
  )
}
