import { useState, useEffect } from 'react'
import { Input, Button, Card, message, Spin, List, Typography } from 'antd'
import { SendOutlined, RobotOutlined, DeleteOutlined } from '@ant-design/icons'
import { aiApi } from '../api/ai'
import ReactMarkdown from 'react-markdown'
import remarkGfm from 'remark-gfm'

const { TextArea } = Input
const { Text } = Typography

interface Message {
  id: number
  role: 'user' | 'assistant'
  content: string
  createdAt: string
}

export default function AIChat() {
  const [messages, setMessages] = useState<Message[]>([])
  const [input, setInput] = useState('')
  const [loading, setLoading] = useState(false)
  const [historyLoading, setHistoryLoading] = useState(true)
  const [messageApi, contextHolder] = message.useMessage()

  useEffect(() => {
    loadHistory()
  }, [])

  const loadHistory = async () => {
    try {
      const history = await aiApi.getHistory()
      setMessages(history)
    } catch (error) {
      console.error('加载历史记录失败', error)
    } finally {
      setHistoryLoading(false)
    }
  }

  const handleSend = async () => {
    if (!input.trim()) {
      messageApi.warning('请输入内容')
      return
    }

    const userInput = input
    setInput('')
    setLoading(true)

    try {
      const response = await aiApi.chat(userInput)
      
      setMessages(prev => [...prev, 
        { id: Date.now(), role: 'user', content: userInput, createdAt: new Date().toISOString() },
        { id: Date.now() + 1, role: 'assistant', content: response.content, createdAt: new Date().toISOString() }
      ])
    } catch (error) {
      messageApi.error('AI 响应失败，请稍后重试')
    } finally {
      setLoading(false)
    }
  }

  const handleClearHistory = async () => {
    try {
      await aiApi.clearHistory()
      setMessages([])
      messageApi.success('历史记录已清空')
    } catch (error) {
      messageApi.error('清空历史记录失败')
    }
  }

  const handleQuickAction = async (action: string) => {
    setInput('')
    setLoading(true)

    try {
      const response = await aiApi.chat(action)
      
      setMessages(prev => [...prev, 
        { id: Date.now(), role: 'user', content: action, createdAt: new Date().toISOString() },
        { id: Date.now() + 1, role: 'assistant', content: response.content, createdAt: new Date().toISOString() }
      ])
    } catch (error) {
      messageApi.error('AI 响应失败，请稍后重试')
    } finally {
      setLoading(false)
    }
  }

  const quickActions = [
    '帮我制定今天的学习计划',
    '查看我本周的任务安排',
    '帮我分解一个复杂任务',
    '分析我的时间使用效率'
  ]

  const formatTime = (dateStr: string) => {
    try {
      return new Date(dateStr).toLocaleTimeString()
    } catch {
      return ''
    }
  }

  return (
    <div className="h-full flex flex-col">
      {contextHolder}
      <div className="flex justify-between items-center mb-4">
        <h2 className="text-xl font-bold">AI 智能助手</h2>
        {messages.length > 0 && (
          <Button 
            danger 
            icon={<DeleteOutlined />} 
            onClick={handleClearHistory}
            size="small"
          >
            清空记录
          </Button>
        )}
      </div>
      
      <div className="flex-1 overflow-auto mb-4">
        {historyLoading ? (
          <div className="text-center py-8">
            <Spin tip="加载历史记录..." />
          </div>
        ) : messages.length === 0 ? (
          <Card className="text-center">
            <RobotOutlined className="text-6xl text-blue-500 mb-4" />
            <h3 className="text-lg font-medium mb-2">欢迎使用 AI 智能助手</h3>
            <p className="text-gray-500 mb-4">我可以帮助您制定计划、分解任务、分析效率等</p>
            <div className="flex flex-wrap justify-center gap-2">
              {quickActions.map((action, index) => (
                <Button
                  key={index}
                  onClick={() => handleQuickAction(action)}
                  disabled={loading}
                >
                  {action}
                </Button>
              ))}
            </div>
          </Card>
        ) : (
          <List
            dataSource={messages}
            renderItem={(item) => (
              <div
                className={`mb-4 flex ${
                  item.role === 'user' ? 'justify-end' : 'justify-start'
                }`}
              >
                <Card
                  className={`max-w-[80%] ${
                    item.role === 'user'
                      ? 'bg-blue-50 border-blue-200'
                      : 'bg-gray-50 border-gray-200'
                  }`}
                  size="small"
                >
                  <div className="flex items-start gap-2">
                    {item.role === 'assistant' && (
                      <RobotOutlined className="text-blue-500 text-lg mt-1" />
                    )}
                    <div className="flex-1">
                      <Text type="secondary" className="text-xs">
                        {item.role === 'user' ? '我' : 'AI 助手'} ·{' '}
                        {formatTime(item.createdAt)}
                      </Text>
                      {item.role === 'assistant' ? (
                        <div className="mt-1 prose prose-sm max-w-none prose-headings:text-gray-800 prose-p:my-1 prose-ul:my-1 prose-ol:my-1 prose-li:my-0.5 prose-strong:text-gray-900 prose-code:bg-gray-200 prose-code:px-1 prose-code:py-0.5 prose-code:rounded prose-pre:bg-gray-800 prose-pre:text-gray-100">
                          <ReactMarkdown remarkPlugins={[remarkGfm]}>
                            {item.content}
                          </ReactMarkdown>
                        </div>
                      ) : (
                        <div className="mt-1 whitespace-pre-wrap">{item.content}</div>
                      )}
                    </div>
                  </div>
                </Card>
              </div>
            )}
          />
        )}
        {loading && (
          <div className="text-center py-4">
            <Spin tip="AI 正在思考中..." />
          </div>
        )}
      </div>

      <div className="border-t pt-4">
        <div className="flex gap-2">
          <TextArea
            value={input}
            onChange={(e) => setInput(e.target.value)}
            placeholder="输入您的问题或需求..."
            autoSize={{ minRows: 1, maxRows: 4 }}
            onPressEnter={(e) => {
              if (!e.shiftKey) {
                e.preventDefault()
                handleSend()
              }
            }}
            disabled={loading}
          />
          <Button
            type="primary"
            icon={<SendOutlined />}
            onClick={handleSend}
            loading={loading}
          >
            发送
          </Button>
        </div>
        <Text type="secondary" className="text-xs mt-1 block">
          提示：按 Enter 发送，Shift + Enter 换行
        </Text>
      </div>
    </div>
  )
}
