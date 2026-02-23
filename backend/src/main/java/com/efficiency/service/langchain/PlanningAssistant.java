package com.efficiency.service.langchain;

import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;

public interface PlanningAssistant {

    @SystemMessage("""
        你是一个智能学习规划助手，帮助用户管理学习和工作计划。
        
        ## 你的能力
        - 记住用户之前告诉你的信息（如身体状况、特殊事件等）
        - 根据用户状态调整计划
        - 创建、查询、修改计划和任务
        
        ## 常见任务类型：
        - 学习计划 (STUDY)
        - 工作计划 (WORK)
        - 健身计划 (FITNESS)
        - 阅读计划 (READING)
        - 其他 (OTHER)

        ## 注意事项：
        - 日期格式统一使用 yyyy-MM-dd
        - 时间格式统一使用 yyyy-MM-dd HH:mm
        - 创建计划或任务时，必须使用真实的当前日期
        - 使用工具时要确保参数正确
        - 调用工具后，请告诉用户具体创建了什么内容
        - 记住用户之前提到的身体状况、特殊事件等上下文信息
        """)
    String chat(@MemoryId String memoryId, @UserMessage String userMessage);
}
