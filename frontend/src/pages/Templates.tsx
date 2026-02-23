import { useEffect, useState } from 'react'
import { Card, Row, Col, Tag, Button, message, Spin, Typography } from 'antd'
import { BookOutlined, FileTextOutlined } from '@ant-design/icons'
import { templateApi } from '../api/template'
import type { PlanTemplate } from '../types'

const { Title, Paragraph } = Typography

export default function Templates() {
  const [templates, setTemplates] = useState<PlanTemplate[]>([])
  const [loading, setLoading] = useState(true)
  const [messageApi, contextHolder] = message.useMessage()

  useEffect(() => {
    fetchTemplates()
  }, [])

  const fetchTemplates = async () => {
    try {
      setLoading(true)
      const data = await templateApi.getPublic()
      setTemplates(data)
    } catch (error) {
      messageApi.error('获取模板列表失败')
    } finally {
      setLoading(false)
    }
  }

  const getTaskTypeColor = (type: string) => {
    const colors: Record<string, string> = {
      STUDY: 'blue',
      WORK: 'green',
      FITNESS: 'orange',
      READING: 'purple',
      OTHER: 'default'
    }
    return colors[type] || 'default'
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

  const handleUseTemplate = (template: PlanTemplate) => {
    messageApi.info(`已选择模板：${template.name}，请前往计划管理创建计划`)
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
      {contextHolder}
      <h2 className="text-xl font-bold mb-6">模板中心</h2>

      <Row gutter={[16, 16]}>
        {templates.map((template) => (
          <Col xs={24} sm={12} lg={8} xl={6} key={template.id}>
            <Card
              hoverable
              className="h-full"
              actions={[
                <Button
                  type="link"
                  onClick={() => handleUseTemplate(template)}
                >
                  使用模板
                </Button>
              ]}
            >
              <div className="flex items-center gap-2 mb-3">
                <FileTextOutlined className="text-2xl text-blue-500" />
                <Title level={5} className="mb-0">
                  {template.name}
                </Title>
              </div>
              <Tag color={getTaskTypeColor(template.taskType)}>
                {getTaskTypeLabel(template.taskType)}
              </Tag>
              <Paragraph
                ellipsis={{ rows: 2 }}
                className="text-gray-500 mt-2 mb-0"
              >
                {template.description}
              </Paragraph>
            </Card>
          </Col>
        ))}
      </Row>

      {templates.length === 0 && (
        <Card className="text-center py-12">
          <BookOutlined className="text-6xl text-gray-300 mb-4" />
          <p className="text-gray-500">暂无模板</p>
        </Card>
      )}
    </div>
  )
}
