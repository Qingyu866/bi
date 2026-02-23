# 智能效率规划平台升级方案 A：AI 深化方向

> 版本：v1.0  
> 创建日期：2026-02-23  
> 目标：冲击优秀毕业设计

---

## 一、项目概述

### 1.1 当前项目现状

| 维度 | 现状 | 问题 |
|------|------|------|
| 功能完整度 | 计划/任务/统计/模板基础功能完整 | 缺少智能推荐、协作等高级功能 |
| AI 能力 | Langchain4j + DeepSeek 基础集成 | 双 Agent 重复，缺少个性化能力 |
| 数据库设计 | 4 张核心表 | 缺少知识库、用户画像等支撑表 |
| 测试覆盖 | 2 个测试类，覆盖率低 | 工程化不足 |
| 部署方式 | 本地运行 | 无容器化、无 CI/CD |

### 1.2 升级目标

**核心目标**：构建一个具备「学习-理解-推荐-优化」闭环的智能效率规划系统

```
┌─────────────────────────────────────────────────────────────────┐
│                        智能效率规划系统 v2.0                      │
├─────────────────────────────────────────────────────────────────┤
│  ┌──────────┐   ┌──────────┐   ┌──────────┐   ┌──────────┐     │
│  │ 数据采集  │ → │ 知识构建  │ → │ 智能推荐  │ → │ 效果反馈  │     │
│  └──────────┘   └──────────┘   └──────────┘   └──────────┘     │
│       ↓              ↓              ↓              ↓            │
│  用户行为数据    向量知识库      个性化推荐      持续优化         │
│  计划执行记录    用户画像        时间段建议      效果评估         │
│  任务完成情况    模板库          优先级排序      模型迭代         │
└─────────────────────────────────────────────────────────────────┘
```

### 1.3 技术亮点

| 亮点 | 描述 | 创新点 |
|------|------|--------|
| RAG 知识增强 | 基于用户历史数据的检索增强生成 | 个性化 AI 助手 |
| 智能推荐引擎 | 时间段推荐 + 任务优先级排序 | 效率优化算法 |
| 多模态 AI Agent | 统一的 Langchain4j Agent 架构 | 工具调用 + 知识检索 |
| 向量数据库 | 用户习惯和模板的向量化存储 | 语义检索 |
| 完善的工程化 | Docker + CI/CD + 监控 | 生产级部署 |

---

## 二、系统架构设计

### 2.1 整体架构

```
┌─────────────────────────────────────────────────────────────────────────┐
│                              前端层 (React + TypeScript)                 │
│  ┌─────────┐ ┌─────────┐ ┌─────────┐ ┌─────────┐ ┌─────────┐           │
│  │ 仪表盘  │ │计划管理 │ │任务管理 │ │AI 助手  │ │数据分析 │           │
│  └─────────┘ └─────────┘ └─────────┘ └─────────┘ └─────────┘           │
│  ┌─────────┐ ┌─────────┐ ┌─────────┐                                   │
│  │智能推荐 │ │知识中心 │ │个人设置 │                                   │
│  └─────────┘ └─────────┘ └─────────┘                                   │
└─────────────────────────────────────────────────────────────────────────┘
                                    │
                                    ▼
┌─────────────────────────────────────────────────────────────────────────┐
│                              网关层 (Spring Cloud Gateway)               │
│  ┌─────────────────┐  ┌─────────────────┐  ┌─────────────────┐         │
│  │ 认证过滤器      │  │ 限流过滤器      │  │ 日志过滤器      │         │
│  └─────────────────┘  └─────────────────┘  └─────────────────┘         │
└─────────────────────────────────────────────────────────────────────────┘
                                    │
                                    ▼
┌─────────────────────────────────────────────────────────────────────────┐
│                              服务层 (Spring Boot 3.2)                    │
│  ┌─────────────────────────────────────────────────────────────────┐   │
│  │                        核心业务服务                              │   │
│  │  ┌──────────┐ ┌──────────┐ ┌──────────┐ ┌──────────┐           │   │
│  │  │用户服务  │ │计划服务  │ │任务服务  │ │统计服务  │           │   │
│  │  └──────────┘ └──────────┘ └──────────┘ └──────────┘           │   │
│  └─────────────────────────────────────────────────────────────────┘   │
│  ┌─────────────────────────────────────────────────────────────────┐   │
│  │                        AI 智能服务                               │   │
│  │  ┌──────────┐ ┌──────────┐ ┌──────────┐ ┌──────────┐           │   │
│  │  │Agent服务 │ │RAG服务   │ │推荐服务  │ │知识服务  │           │   │
│  │  └──────────┘ └──────────┘ └──────────┘ └──────────┘           │   │
│  └─────────────────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────────────────┘
                                    │
                                    ▼
┌─────────────────────────────────────────────────────────────────────────┐
│                              数据层                                      │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐   │
│  │   MySQL     │  │   Redis     │  │ Milvus/     │  │  MinIO      │   │
│  │  (主数据库) │  │  (缓存)     │  │ Chroma      │  │ (文件存储)  │   │
│  │             │  │             │  │ (向量库)    │  │             │   │
│  └─────────────┘  └─────────────┘  └─────────────┘  └─────────────┘   │
└─────────────────────────────────────────────────────────────────────────┘
                                    │
                                    ▼
┌─────────────────────────────────────────────────────────────────────────┐
│                              基础设施层                                  │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐   │
│  │  DeepSeek   │  │ Prometheus  │  │   Grafana   │  │ ELK Stack   │   │
│  │  (LLM API)  │  │  (监控)     │  │  (可视化)   │  │  (日志)     │   │
│  └─────────────┘  └─────────────┘  └─────────────┘  └─────────────┘   │
└─────────────────────────────────────────────────────────────────────────┘
```

### 2.2 AI Agent 架构

```
┌─────────────────────────────────────────────────────────────────────────┐
│                        Langchain4j AI Agent                             │
├─────────────────────────────────────────────────────────────────────────┤
│                                                                         │
│  ┌─────────────────────────────────────────────────────────────────┐   │
│  │                      PlanningAssistant                          │   │
│  │  @AiService(                                                     │   │
│  │    model = "deepseek-chat",                                      │   │
│  │    tools = {PlanTools, TaskTools, DateTools,                     │   │
│  │             RecommendTools, KnowledgeTools},                     │   │
│  │    chatMemory = MessageWindowChatMemory(20)                      │   │
│  │  )                                                               │   │
│  └─────────────────────────────────────────────────────────────────┘   │
│                                    │                                    │
│                                    ▼                                    │
│  ┌─────────────────────────────────────────────────────────────────┐   │
│  │                        Tool Layer                               │   │
│  │  ┌────────────┐ ┌────────────┐ ┌────────────┐ ┌────────────┐   │   │
│  │  │PlanTools   │ │TaskTools   │ │Recommend   │ │Knowledge   │   │   │
│  │  │            │ │            │ │Tools       │ │Tools       │   │   │
│  │  │- createPlan│ │- createTask│ │- getTime   │ │- search    │   │   │
│  │  │- queryPlans│ │- queryTasks│ │  Recommend │ │  Knowledge │   │   │
│  │  │- updatePlan│ │- updateTask│ │- getTask   │ │- saveUser  │   │   │
│  │  │- deletePlan│ │- deleteTask│ │  Priority  │ │  Habit     │   │   │
│  │  └────────────┘ └────────────┘ └────────────┘ └────────────┘   │   │
│  └─────────────────────────────────────────────────────────────────┘   │
│                                    │                                    │
│                                    ▼                                    │
│  ┌─────────────────────────────────────────────────────────────────┐   │
│  │                      RAG Enhancement                            │   │
│  │  ┌────────────────┐  ┌────────────────┐  ┌────────────────┐    │   │
│  │  │ User Profile   │  │ Template Store │  │ History Store  │    │   │
│  │  │ Vector Store   │  │ Vector Store   │  │ Vector Store   │    │   │
│  │  └────────────────┘  └────────────────┘  └────────────────┘    │   │
│  │                          │                                      │   │
│  │                          ▼                                      │   │
│  │  ┌─────────────────────────────────────────────────────────┐   │   │
│  │  │              Context Retriever                           │   │   │
│  │  │  1. 用户画像检索 → 获取用户习惯和偏好                     │   │   │
│  │  │  2. 相似计划检索 → 获取历史相似计划                       │   │   │
│  │  │  3. 模板检索 → 获取相关计划模板                           │   │   │
│  │  │  4. 构建增强 Prompt → 注入上下文信息                      │   │   │
│  │  └─────────────────────────────────────────────────────────┘   │   │
│  └─────────────────────────────────────────────────────────────────┘   │
│                                                                         │
└─────────────────────────────────────────────────────────────────────────┘
```

### 2.3 推荐系统架构

```
┌─────────────────────────────────────────────────────────────────────────┐
│                          智能推荐引擎                                    │
├─────────────────────────────────────────────────────────────────────────┤
│                                                                         │
│  ┌─────────────────────────────────────────────────────────────────┐   │
│  │                    时间段推荐模块                                │   │
│  │                                                                  │   │
│  │  输入: 用户ID, 日期, 任务类型                                    │   │
│  │  输出: 推荐时间段列表 (按效率评分排序)                           │   │
│  │                                                                  │   │
│  │  算法流程:                                                       │   │
│  │  1. 获取用户历史完成数据 (最近30天)                              │   │
│  │  2. 按时间段聚合完成率和效率                                     │   │
│  │  3. 结合任务类型权重计算推荐分数                                 │   │
│  │  4. 过滤已占用时间段                                             │   │
│  │  5. 返回 Top-N 推荐结果                                         │   │
│  └─────────────────────────────────────────────────────────────────┘   │
│                                                                         │
│  ┌─────────────────────────────────────────────────────────────────┐   │
│  │                    任务优先级排序模块                            │   │
│  │                                                                  │   │
│  │  输入: 用户ID, 任务列表                                          │   │
│  │  输出: 排序后的任务列表                                          │   │
│  │                                                                  │   │
│  │  排序因子:                                                       │   │
│  │  - 截止日期紧急度 (权重: 0.3)                                    │   │
│  │  - 用户设定优先级 (权重: 0.25)                                   │   │
│  │  - 历史完成偏好 (权重: 0.2)                                      │   │
│  │  - 任务依赖关系 (权重: 0.15)                                     │   │
│  │  - 能量匹配度 (权重: 0.1)                                        │   │
│  └─────────────────────────────────────────────────────────────────┘   │
│                                                                         │
│  ┌─────────────────────────────────────────────────────────────────┐   │
│  │                    效率预测模块                                  │   │
│  │                                                                  │   │
│  │  输入: 用户ID, 计划信息                                          │   │
│  │  输出: 完成概率预估, 时间偏差预测                                │   │
│  │                                                                  │   │
│  │  预测模型:                                                       │   │
│  │  - 基于历史数据的线性回归                                        │   │
│  │  - 时间序列预测 (ARIMA)                                          │   │
│  │  - 特征: 任务数量、总时长、时间段分布、历史完成率                │   │
│  └─────────────────────────────────────────────────────────────────┘   │
│                                                                         │
└─────────────────────────────────────────────────────────────────────────┘
```

---

## 三、第一阶段：架构优化

### 3.1 目标

- 移除重复的 ReActAgentService，统一使用 Langchain4j
- 添加 Redis 缓存层
- 完善单元测试，覆盖率达到 60%+

### 3.2 任务清单

#### 3.2.1 移除 ReActAgentService

**当前问题**：
- `ReActAgentService.java` (256行) 与 `Langchain4jAgentService.java` (130行) 功能重复
- 两套系统维护成本高，行为不一致

**改造步骤**：

```
Step 1: 功能对比分析
├── 列出 ReActAgentService 的所有功能点
├── 确认 Langchain4jAgentService 是否覆盖
└── 标记需要迁移的功能

Step 2: 工具迁移
├── 分析 tool/impl 下的工具类
├── 迁移到 langchain/ 包下
└── 使用 @Tool 注解重新声明

Step 3: 接口迁移
├── 修改 AIController 调用 Langchain4jAgentService
├── 保持 API 接口不变
└── 验证功能一致性

Step 4: 代码清理
├── 删除 ReActAgentService.java
├── 删除 tool/ 包下的旧实现
└── 更新相关依赖
```

**代码变更**：

```java
// 删除文件
- src/main/java/com/efficiency/service/ReActAgentService.java
- src/main/java/com/efficiency/service/tool/AbstractTool.java
- src/main/java/com/efficiency/service/tool/Tool.java
- src/main/java/com/efficiency/service/tool/impl/*.java

// 新增文件
+ src/main/java/com/efficiency/service/langchain/RecommendTools.java
+ src/main/java/com/efficiency/service/langchain/KnowledgeTools.java
```

#### 3.2.2 Redis 缓存集成

**缓存策略设计**：

| 缓存类型 | Key 格式 | TTL | 说明 |
|----------|----------|-----|------|
| 用户会话 | `user:session:{userId}` | 24h | 用户基本信息缓存 |
| 计划列表 | `plan:user:{userId}:date:{date}` | 5min | 用户某日计划列表 |
| 任务列表 | `task:plan:{planId}` | 5min | 计划下任务列表 |
| 模板列表 | `template:public` | 1h | 公开模板列表 |
| 统计数据 | `stats:user:{userId}:overview` | 10min | 用户统计概览 |
| 推荐结果 | `recommend:user:{userId}:time` | 30min | 时间段推荐缓存 |

**依赖配置**：

```xml
<!-- pom.xml -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-redis</artifactId>
</dependency>
<dependency>
    <groupId>org.apache.commons</groupId>
    <artifactId>commons-pool2</artifactId>
</dependency>
```

**配置文件**：

```yaml
# application.yml
spring:
  data:
    redis:
      host: ${REDIS_HOST:localhost}
      port: ${REDIS_PORT:6379}
      password: ${REDIS_PASSWORD:}
      database: 0
      lettuce:
        pool:
          max-active: 8
          max-idle: 8
          min-idle: 0
          max-wait: -1ms
```

**缓存服务实现**：

```java
// CacheService.java
@Service
public class CacheService {
    
    @Autowired
    private StringRedisTemplate redisTemplate;
    
    private static final Duration DEFAULT_TTL = Duration.ofMinutes(5);
    
    public <T> T get(String key, Class<T> type) {
        String json = redisTemplate.opsForValue().get(key);
        if (json == null) {
            return null;
        }
        return JSON.parseObject(json, type);
    }
    
    public <T> void set(String key, T value, Duration ttl) {
        String json = JSON.toJSONString(value);
        redisTemplate.opsForValue().set(key, json, ttl);
    }
    
    public void delete(String key) {
        redisTemplate.delete(key);
    }
    
    public void deleteByPattern(String pattern) {
        Set<String> keys = redisTemplate.keys(pattern);
        if (keys != null && !keys.isEmpty()) {
            redisTemplate.delete(keys);
        }
    }
}
```

**缓存切面**：

```java
// CacheAspect.java
@Aspect
@Component
public class CacheAspect {
    
    @Autowired
    private CacheService cacheService;
    
    @Around("@annotation(cacheable)")
    public Object around(ProceedingJoinPoint point, Cacheable cacheable) throws Throwable {
        String key = generateKey(cacheable.key(), point.getArgs());
        
        Object cached = cacheService.get(key, cacheable.type());
        if (cached != null) {
            return cached;
        }
        
        Object result = point.proceed();
        cacheService.set(key, result, Duration.ofMinutes(cacheable.ttl()));
        
        return result;
    }
}
```

#### 3.2.3 单元测试完善

**测试覆盖目标**：

| 模块 | 目标覆盖率 | 优先级 |
|------|------------|--------|
| Service 层 | 80% | 高 |
| Controller 层 | 60% | 中 |
| 工具类 | 90% | 高 |
| AI 相关 | 50% | 中 |

**测试框架配置**：

```xml
<!-- pom.xml -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-test</artifactId>
    <scope>test</scope>
</dependency>
<dependency>
    <groupId>org.mockito</groupId>
    <artifactId>mockito-core</artifactId>
    <scope>test</scope>
</dependency>
<dependency>
    <groupId>org.testcontainers</groupId>
    <artifactId>testcontainers</artifactId>
    <version>1.19.3</version>
    <scope>test</scope>
</dependency>
<dependency>
    <groupId>org.testcontainers</groupId>
    <artifactId>mysql</artifactId>
    <version>1.19.3</version>
    <scope>test</scope>
</dependency>
```

**测试示例**：

```java
// PlanServiceTest.java
@SpringBootTest
@Testcontainers
class PlanServiceTest {
    
    @Container
    static MySQLContainer<?> mysql = new MySQLContainer<>("mysql:8.0")
        .withDatabaseName("test_db")
        .withUsername("test")
        .withPassword("test");
    
    @Autowired
    private PlanService planService;
    
    @MockBean
    private PermissionService permissionService;
    
    @Test
    @DisplayName("创建计划 - 成功")
    void testCreatePlan_Success() {
        PlanCreateRequest request = new PlanCreateRequest();
        request.setTitle("测试计划");
        request.setPlanType("STUDY");
        request.setPlanDate(LocalDate.now());
        
        when(permissionService.getCurrentUserId()).thenReturn("1");
        
        PlanResponse response = planService.createPlan(request);
        
        assertNotNull(response);
        assertEquals("测试计划", response.getTitle());
        assertEquals("STUDY", response.getPlanType());
    }
    
    @Test
    @DisplayName("创建计划 - 日期不能为空")
    void testCreatePlan_DateRequired() {
        PlanCreateRequest request = new PlanCreateRequest();
        request.setTitle("测试计划");
        request.setPlanType("STUDY");
        
        assertThrows(BusinessException.class, () -> {
            planService.createPlan(request);
        });
    }
}
```

### 3.3 验收标准

| 验收项 | 标准 | 验证方式 |
|--------|------|----------|
| ReActAgentService 移除 | 代码已删除，功能正常 | 功能测试 |
| Redis 缓存生效 | 缓存命中率 > 50% | 监控指标 |
| 单元测试覆盖率 | > 60% | JaCoCo 报告 |
| 所有 API 正常 | 接口测试通过 | Postman/集成测试 |

---

## 四、第二阶段：RAG 知识库

### 4.1 目标

- 集成向量数据库（Chroma/Milvus）
- 实现用户习惯知识库
- 实现计划模板向量检索
- 实现个性化 AI 推荐

### 4.2 技术选型

| 组件 | 选型 | 理由 |
|------|------|------|
| 向量数据库 | Chroma | 轻量级，易部署，Python 生态友好 |
| 备选方案 | Milvus | 高性能，适合大规模场景 |
| Embedding 模型 | text-embedding-3-small | OpenAI 兼容，DeepSeek 支持 |
| 向量维度 | 1536 | 标准维度，兼容性好 |

### 4.3 数据库设计

#### 4.3.1 新增表结构

```sql
-- 用户画像表
CREATE TABLE IF NOT EXISTS user_profiles (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '画像ID',
    user_id BIGINT NOT NULL UNIQUE COMMENT '用户ID',
    preferred_work_hours VARCHAR(100) COMMENT '偏好工作时段(JSON数组)',
    avg_focus_duration INT COMMENT '平均专注时长(分钟)',
    peak_performance_time VARCHAR(50) COMMENT '最佳表现时段',
    task_type_preferences TEXT COMMENT '任务类型偏好(JSON)',
    completion_rate_by_hour TEXT COMMENT '各时段完成率(JSON)',
    total_plans INT DEFAULT 0 COMMENT '总计划数',
    total_tasks INT DEFAULT 0 COMMENT '总任务数',
    total_completed_tasks INT DEFAULT 0 COMMENT '已完成任务数',
    avg_completion_rate DECIMAL(5,2) COMMENT '平均完成率',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id),
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户画像表';

-- 知识库文档表
CREATE TABLE IF NOT EXISTS knowledge_documents (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '文档ID',
    user_id BIGINT COMMENT '用户ID(空表示公共文档)',
    doc_type VARCHAR(50) NOT NULL COMMENT '文档类型(USER_HABIT/TEMPLATE/EXPERIENCE)',
    title VARCHAR(200) NOT NULL COMMENT '文档标题',
    content TEXT NOT NULL COMMENT '文档内容',
    metadata JSON COMMENT '元数据',
    vector_id VARCHAR(100) COMMENT '向量数据库ID',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id),
    INDEX idx_doc_type (doc_type),
    INDEX idx_vector_id (vector_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='知识库文档表';

-- 用户习惯记录表
CREATE TABLE IF NOT EXISTS user_habits (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '记录ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    habit_type VARCHAR(50) NOT NULL COMMENT '习惯类型',
    habit_key VARCHAR(100) NOT NULL COMMENT '习惯键',
    habit_value TEXT NOT NULL COMMENT '习惯值',
    confidence DECIMAL(5,4) DEFAULT 1.0 COMMENT '置信度',
    sample_count INT DEFAULT 1 COMMENT '样本数量',
    last_occurred_at DATETIME COMMENT '最后发生时间',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id),
    UNIQUE KEY uk_user_habit (user_id, habit_type, habit_key),
    INDEX idx_user_id (user_id),
    INDEX idx_habit_type (habit_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户习惯记录表';

-- 推荐记录表
CREATE TABLE IF NOT EXISTS recommendations (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '推荐ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    recommend_type VARCHAR(50) NOT NULL COMMENT '推荐类型',
    recommend_content JSON NOT NULL COMMENT '推荐内容',
    context JSON COMMENT '推荐上下文',
    is_accepted TINYINT DEFAULT 0 COMMENT '是否采纳',
    feedback_score INT COMMENT '反馈评分(1-5)',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id),
    INDEX idx_user_id (user_id),
    INDEX idx_recommend_type (recommend_type),
    INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='推荐记录表';
```

### 4.4 向量数据库集成

#### 4.4.1 Chroma 配置

```yaml
# application.yml
chroma:
  host: ${CHROMA_HOST:localhost}
  port: ${CHROMA_PORT:8000}
  
embedding:
  provider: deepseek
  model: text-embedding-3-small
  dimension: 1536
```

#### 4.4.2 向量服务实现

```java
// VectorStoreService.java
@Service
public class VectorStoreService {
    
    @Value("${chroma.host}")
    private String chromaHost;
    
    @Value("${chroma.port}")
    private int chromaPort;
    
    private ChromaClient chromaClient;
    
    @PostConstruct
    public void init() {
        this.chromaClient = new ChromaClient(chromaHost, chromaPort);
        createCollectionsIfNotExists();
    }
    
    private void createCollectionsIfNotExists() {
        String[] collections = {
            "user_habits",
            "plan_templates", 
            "plan_experiences",
            "task_patterns"
        };
        
        for (String collection : collections) {
            if (!chromaClient.collectionExists(collection)) {
                chromaClient.createCollection(collection, 1536);
            }
        }
    }
    
    public String store(String collection, String content, Map<String, Object> metadata) {
        float[] embedding = generateEmbedding(content);
        String id = UUID.randomUUID().toString();
        
        chromaClient.addEmbedding(collection, id, embedding, content, metadata);
        return id;
    }
    
    public List<SearchResult> search(String collection, String query, int topK) {
        float[] queryEmbedding = generateEmbedding(query);
        return chromaClient.search(collection, queryEmbedding, topK);
    }
    
    public List<SearchResult> searchWithFilter(
            String collection, 
            String query, 
            Map<String, Object> filter,
            int topK) {
        float[] queryEmbedding = generateEmbedding(query);
        return chromaClient.searchWithFilter(collection, queryEmbedding, filter, topK);
    }
    
    private float[] generateEmbedding(String text) {
        // 调用 DeepSeek Embedding API
        return deepSeekClient.generateEmbedding(text);
    }
}
```

#### 4.4.3 RAG 服务实现

```java
// RAGService.java
@Service
public class RAGService {
    
    @Autowired
    private VectorStoreService vectorStore;
    
    @Autowired
    private UserHabitMapper habitMapper;
    
    @Autowired
    private KnowledgeDocumentMapper docMapper;
    
    public String buildEnhancedContext(String userId, String userQuery) {
        StringBuilder context = new StringBuilder();
        
        context.append("## 用户画像\n");
        context.append(buildUserProfileContext(userId));
        
        context.append("\n## 历史经验\n");
        context.append(buildHistoryContext(userId, userQuery));
        
        context.append("\n## 相关模板\n");
        context.append(buildTemplateContext(userQuery));
        
        return context.toString();
    }
    
    private String buildUserProfileContext(String userId) {
        List<UserHabit> habits = habitMapper.selectByUserId(userId);
        
        Map<String, List<UserHabit>> groupedHabits = habits.stream()
            .collect(Collectors.groupingBy(UserHabit::getHabitType));
        
        StringBuilder sb = new StringBuilder();
        
        if (groupedHabits.containsKey("PREFERRED_TIME")) {
            sb.append("- 偏好工作时段: ");
            sb.append(groupedHabits.get("PREFERRED_TIME").stream()
                .map(h -> h.getHabitKey() + "(" + h.getConfidence() + ")")
                .collect(Collectors.joining(", ")));
            sb.append("\n");
        }
        
        if (groupedHabits.containsKey("TASK_TYPE_PREF")) {
            sb.append("- 任务类型偏好: ");
            sb.append(groupedHabits.get("TASK_TYPE_PREF").stream()
                .sorted((a, b) -> b.getConfidence().compareTo(a.getConfidence()))
                .limit(3)
                .map(h -> h.getHabitKey())
                .collect(Collectors.joining(" > ")));
            sb.append("\n");
        }
        
        return sb.toString();
    }
    
    private String buildHistoryContext(String userId, String query) {
        List<SearchResult> results = vectorStore.searchWithFilter(
            "plan_experiences",
            query,
            Map.of("user_id", userId),
            3
        );
        
        if (results.isEmpty()) {
            return "暂无相关历史经验";
        }
        
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < results.size(); i++) {
            SearchResult result = results.get(i);
            sb.append(String.format("%d. %s (相关度: %.2f)\n", 
                i + 1, result.getContent(), result.getScore()));
        }
        
        return sb.toString();
    }
    
    private String buildTemplateContext(String query) {
        List<SearchResult> results = vectorStore.search(
            "plan_templates",
            query,
            2
        );
        
        if (results.isEmpty()) {
            return "";
        }
        
        StringBuilder sb = new StringBuilder();
        for (SearchResult result : results) {
            sb.append("- ").append(result.getContent()).append("\n");
        }
        
        return sb.toString();
    }
}
```

### 4.5 用户习惯学习

#### 4.5.1 习惯分析服务

```java
// HabitLearningService.java
@Service
public class HabitLearningService {
    
    @Autowired
    private TaskMapper taskMapper;
    
    @Autowired
    private UserHabitMapper habitMapper;
    
    @Autowired
    private VectorStoreService vectorStore;
    
    @Scheduled(cron = "0 0 2 * * ?")
    public void analyzeUserHabits() {
        List<String> userIds = habitMapper.selectActiveUserIds();
        
        for (String userId : userIds) {
            analyzeUserHabit(userId);
        }
    }
    
    public void analyzeUserHabit(String userId) {
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusDays(30);
        
        List<Task> tasks = taskMapper.selectByUserIdAndDateRange(
            userId, startDate, endDate
        );
        
        if (tasks.isEmpty()) {
            return;
        }
        
        analyzePreferredTimeSlots(userId, tasks);
        analyzeTaskTypePreferences(userId, tasks);
        analyzeCompletionPatterns(userId, tasks);
        analyzeFocusDuration(userId, tasks);
        
        updateUserProfile(userId);
    }
    
    private void analyzePreferredTimeSlots(String userId, List<Task> tasks) {
        Map<Integer, TaskStats> hourlyStats = new HashMap<>();
        
        for (Task task : tasks) {
            if (task.getStartTime() == null || task.getActualMinutes() == null) {
                continue;
            }
            
            int hour = task.getStartTime().getHour();
            TaskStats stats = hourlyStats.computeIfAbsent(hour, k -> new TaskStats());
            stats.total++;
            if ("COMPLETED".equals(task.getStatus())) {
                stats.completed++;
                stats.totalMinutes += task.getActualMinutes();
            }
        }
        
        for (Map.Entry<Integer, TaskStats> entry : hourlyStats.entrySet()) {
            int hour = entry.getKey();
            TaskStats stats = entry.getValue();
            
            if (stats.total >= 3) {
                double completionRate = (double) stats.completed / stats.total;
                String habitKey = String.format("%02d:00-%02d:00", hour, hour + 1);
                
                saveOrUpdateHabit(userId, "PREFERRED_TIME", habitKey, 
                    String.format("%.2f", completionRate), completionRate, stats.total);
            }
        }
    }
    
    private void analyzeTaskTypePreferences(String userId, List<Task> tasks) {
        Map<String, TaskStats> typeStats = new HashMap<>();
        
        for (Task task : tasks) {
            String taskType = extractTaskType(task.getSubject());
            TaskStats stats = typeStats.computeIfAbsent(taskType, k -> new TaskStats());
            stats.total++;
            if ("COMPLETED".equals(task.getStatus())) {
                stats.completed++;
            }
        }
        
        for (Map.Entry<String, TaskStats> entry : typeStats.entrySet()) {
            String taskType = entry.getKey();
            TaskStats stats = entry.getValue();
            
            double preference = (double) stats.completed / stats.total;
            saveOrUpdateHabit(userId, "TASK_TYPE_PREF", taskType, 
                String.format("%.2f", preference), preference, stats.total);
        }
    }
    
    private void analyzeCompletionPatterns(String userId, List<Task> tasks) {
        List<Task> completedTasks = tasks.stream()
            .filter(t -> "COMPLETED".equals(t.getStatus()))
            .collect(Collectors.toList());
        
        if (completedTasks.size() < 5) {
            return;
        }
        
        String patternContent = buildPatternContent(completedTasks);
        String vectorId = vectorStore.store(
            "plan_experiences",
            patternContent,
            Map.of("user_id", userId, "type", "completion_pattern")
        );
        
        KnowledgeDocument doc = new KnowledgeDocument();
        doc.setUserId(Long.parseLong(userId));
        doc.setDocType("EXPERIENCE");
        doc.setTitle("用户完成模式 - " + LocalDate.now());
        doc.setContent(patternContent);
        doc.setVectorId(vectorId);
        docMapper.insert(doc);
    }
    
    private String buildPatternContent(List<Task> tasks) {
        StringBuilder sb = new StringBuilder();
        sb.append("用户任务完成模式分析:\n");
        
        Map<String, Long> typeCount = tasks.stream()
            .collect(Collectors.groupingBy(
                t -> extractTaskType(t.getSubject()),
                Collectors.counting()
            ));
        
        sb.append("常完成任务类型: ");
        sb.append(typeCount.entrySet().stream()
            .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
            .limit(3)
            .map(e -> e.getKey() + "(" + e.getValue() + "次)")
            .collect(Collectors.joining(", ")));
        sb.append("\n");
        
        DoubleSummaryStatistics durationStats = tasks.stream()
            .filter(t -> t.getActualMinutes() != null)
            .mapToInt(Task::getActualMinutes)
            .summaryStatistics();
        
        sb.append(String.format("平均完成时长: %.0f分钟\n", durationStats.getAverage()));
        
        return sb.toString();
    }
}
```

### 4.6 Knowledge Tools 集成

```java
// KnowledgeTools.java
@Component
public class KnowledgeTools {
    
    @Autowired
    private RAGService ragService;
    
    @Autowired
    private VectorStoreService vectorStore;
    
    @Tool("搜索用户知识库，获取相关的历史经验和习惯")
    public String searchKnowledge(String userId, String query) {
        String context = ragService.buildEnhancedContext(userId, query);
        return context;
    }
    
    @Tool("保存用户的计划经验到知识库")
    public String saveExperience(String userId, String planTitle, String experience) {
        String content = String.format("计划: %s\n经验: %s", planTitle, experience);
        
        String vectorId = vectorStore.store(
            "plan_experiences",
            content,
            Map.of("user_id", userId, "type", "user_experience")
        );
        
        return "经验已保存，ID: " + vectorId;
    }
    
    @Tool("获取用户在特定时段的历史表现")
    public String getTimeSlotPerformance(String userId, String timeSlot) {
        List<SearchResult> results = vectorStore.searchWithFilter(
            "user_habits",
            timeSlot + " 时段表现",
            Map.of("user_id", userId, "habit_type", "PREFERRED_TIME"),
            5
        );
        
        if (results.isEmpty()) {
            return "暂无该时段的历史数据";
        }
        
        return results.stream()
            .map(r -> r.getContent())
            .collect(Collectors.joining("\n"));
    }
}
```

### 4.7 验收标准

| 验收项 | 标准 | 验证方式 |
|--------|------|----------|
| 向量数据库集成 | Chroma 正常运行 | 容器健康检查 |
| 用户习惯学习 | 每日自动分析 | 定时任务日志 |
| RAG 检索生效 | 相关度 > 0.7 | 测试用例 |
| AI 推荐个性化 | 推荐准确率 > 60% | A/B 测试 |

---

## 五、第三阶段：智能推荐

### 5.1 目标

- 实现时间段推荐算法
- 实现任务优先级排序
- 实现效率预测模型
- 实现 AI 洞察报告

### 5.2 推荐服务实现

```java
// RecommendService.java
@Service
public class RecommendService {
    
    @Autowired
    private UserHabitMapper habitMapper;
    
    @Autowired
    private TaskMapper taskMapper;
    
    @Autowired
    private PlanMapper planMapper;
    
    @Autowired
    private CacheService cacheService;
    
    public List<TimeSlotRecommendation> recommendTimeSlots(
            String userId, 
            LocalDate date, 
            String taskType,
            int estimatedMinutes) {
        
        String cacheKey = String.format("recommend:time:%s:%s:%s", userId, date, taskType);
        List<TimeSlotRecommendation> cached = cacheService.get(cacheKey, List.class);
        if (cached != null) {
            return cached;
        }
        
        List<UserHabit> timeHabits = habitMapper.selectByUserIdAndType(
            userId, "PREFERRED_TIME"
        );
        
        List<Task> existingTasks = taskMapper.selectByUserIdAndDate(userId, date);
        Set<TimeSlot> occupiedSlots = extractOccupiedSlots(existingTasks);
        
        List<TimeSlotRecommendation> recommendations = new ArrayList<>();
        
        for (UserHabit habit : timeHabits) {
            TimeSlot slot = parseTimeSlot(habit.getHabitKey());
            
            if (!isOccupied(slot, occupiedSlots) && 
                slot.getDurationMinutes() >= estimatedMinutes) {
                
                TimeSlotRecommendation rec = new TimeSlotRecommendation();
                rec.setTimeSlot(slot);
                rec.setScore(habit.getConfidence().doubleValue());
                rec.setReason(buildReason(habit, taskType));
                recommendations.add(rec);
            }
        }
        
        recommendations.sort(Comparator.comparingDouble(
            TimeSlotRecommendation::getScore).reversed());
        
        cacheService.set(cacheKey, recommendations, Duration.ofMinutes(30));
        
        return recommendations.stream().limit(5).collect(Collectors.toList());
    }
    
    public List<TaskPriorityScore> rankTaskPriority(String userId, List<Task> tasks) {
        List<TaskPriorityScore> scoredTasks = new ArrayList<>();
        
        Map<String, Double> typePreferences = getTaskTypePreferences(userId);
        LocalDate today = LocalDate.now();
        
        for (Task task : tasks) {
            double score = 0.0;
            List<String> factors = new ArrayList<>();
            
            double urgencyScore = calculateUrgencyScore(task, today);
            score += urgencyScore * 0.3;
            if (urgencyScore > 0.7) {
                factors.add("紧急度高");
            }
            
            double priorityScore = task.getPriority() / 3.0;
            score += priorityScore * 0.25;
            if (priorityScore > 0.7) {
                factors.add("用户标记高优先级");
            }
            
            String taskType = extractTaskType(task.getSubject());
            Double typePref = typePreferences.getOrDefault(taskType, 0.5);
            score += typePref * 0.2;
            if (typePref > 0.7) {
                factors.add("符合你的偏好");
            }
            
            double energyScore = calculateEnergyMatch(task, LocalTime.now());
            score += energyScore * 0.1;
            
            TaskPriorityScore scoredTask = new TaskPriorityScore();
            scoredTask.setTask(task);
            scoredTask.setScore(score);
            scoredTask.setFactors(factors);
            scoredTasks.add(scoredTask);
        }
        
        scoredTasks.sort(Comparator.comparingDouble(
            TaskPriorityScore::getScore).reversed());
        
        return scoredTasks;
    }
    
    public EfficiencyPrediction predictEfficiency(String userId, Plan plan) {
        List<Task> tasks = taskMapper.selectByPlanId(plan.getId());
        
        if (tasks.isEmpty()) {
            return new EfficiencyPrediction(0.5, "新计划，暂无预测数据");
        }
        
        int totalEstimated = tasks.stream()
            .filter(t -> t.getEstimatedMinutes() != null)
            .mapToInt(Task::getEstimatedMinutes)
            .sum();
        
        double totalHours = totalEstimated / 60.0;
        
        List<UserHabit> habits = habitMapper.selectByUserIdAndType(
            userId, "FOCUS_DURATION"
        );
        double avgFocusDuration = habits.isEmpty() ? 45 : 
            habits.stream().mapToDouble(h -> Double.parseDouble(h.getHabitValue()))
                .average().orElse(45);
        
        int taskCount = tasks.size();
        double expectedBreaks = totalHours / (avgFocusDuration / 60.0);
        double adjustedHours = totalHours + expectedBreaks * 0.25;
        
        double completionProbability = calculateCompletionProbability(
            userId, taskCount, totalHours
        );
        
        String insight = generateInsight(
            completionProbability, 
            adjustedHours, 
            taskCount,
            avgFocusDuration
        );
        
        return new EfficiencyPrediction(completionProbability, insight);
    }
    
    private double calculateCompletionProbability(
            String userId, int taskCount, double totalHours) {
        
        List<Plan> recentPlans = planMapper.selectRecentByUserId(userId, 10);
        
        if (recentPlans.isEmpty()) {
            return 0.5;
        }
        
        int completed = 0;
        for (Plan plan : recentPlans) {
            if ("COMPLETED".equals(plan.getStatus())) {
                completed++;
            }
        }
        
        double baseRate = (double) completed / recentPlans.size();
        
        double taskCountFactor = taskCount > 8 ? 0.9 : 1.0;
        double hourFactor = totalHours > 8 ? 0.85 : 1.0;
        
        return Math.min(1.0, baseRate * taskCountFactor * hourFactor);
    }
}
```

### 5.3 Recommend Tools 集成

```java
// RecommendTools.java
@Component
public class RecommendTools {
    
    @Autowired
    private RecommendService recommendService;
    
    @Tool("获取用户今日最佳工作时间段推荐")
    public String getBestTimeSlots(String userId, String date, String taskType) {
        List<TimeSlotRecommendation> recommendations = 
            recommendService.recommendTimeSlots(
                userId, 
                LocalDate.parse(date), 
                taskType, 
                60
            );
        
        if (recommendations.isEmpty()) {
            return "暂无推荐时间段，建议根据个人习惯安排";
        }
        
        StringBuilder sb = new StringBuilder("推荐时间段:\n");
        for (int i = 0; i < recommendations.size(); i++) {
            TimeSlotRecommendation rec = recommendations.get(i);
            sb.append(String.format("%d. %s (推荐指数: %.0f%%)\n   原因: %s\n",
                i + 1,
                rec.getTimeSlot().toString(),
                rec.getScore() * 100,
                rec.getReason()
            ));
        }
        return sb.toString();
    }
    
    @Tool("获取任务优先级排序建议")
    public String getTaskPriorityRanking(String userId) {
        List<Task> pendingTasks = taskMapper.selectPendingByUserId(userId);
        
        if (pendingTasks.isEmpty()) {
            return "当前没有待处理的任务";
        }
        
        List<TaskPriorityScore> ranked = 
            recommendService.rankTaskPriority(userId, pendingTasks);
        
        StringBuilder sb = new StringBuilder("建议任务处理顺序:\n");
        for (int i = 0; i < Math.min(5, ranked.size()); i++) {
            TaskPriorityScore scored = ranked.get(i);
            sb.append(String.format("%d. %s (优先级分数: %.2f)\n   原因: %s\n",
                i + 1,
                scored.getTask().getSubject(),
                scored.getScore(),
                String.join(", ", scored.getFactors())
            ));
        }
        return sb.toString();
    }
    
    @Tool("预测计划完成效率")
    public String predictPlanEfficiency(String userId, String planId) {
        Plan plan = planMapper.selectById(planId);
        
        if (plan == null) {
            return "计划不存在";
        }
        
        EfficiencyPrediction prediction = 
            recommendService.predictEfficiency(userId, plan);
        
        return String.format("完成概率: %.0f%%\n分析: %s",
            prediction.getProbability() * 100,
            prediction.getInsight()
        );
    }
}
```

### 5.4 AI 洞察报告

```java
// InsightReportService.java
@Service
public class InsightReportService {
    
    @Autowired
    private StatisticsService statisticsService;
    
    @Autowired
    private RecommendService recommendService;
    
    @Autowired
    private DeepSeekClient deepSeekClient;
    
    public String generateWeeklyInsight(String userId) {
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusDays(7);
        
        Map<String, Object> stats = new HashMap<>();
        stats.put("overview", statisticsService.getOverview(userId));
        stats.put("weekly", statisticsService.getWeeklyStats(userId));
        stats.put("timeAllocation", statisticsService.getTimeAllocation(userId));
        
        String prompt = buildInsightPrompt(stats);
        String insight = deepSeekClient.chat(prompt);
        
        return insight;
    }
    
    private String buildInsightPrompt(Map<String, Object> stats) {
        return String.format("""
            请基于以下用户数据生成一份简洁的周度效率洞察报告:
            
            ## 本周数据
            %s
            
            ## 要求
            1. 分析用户的效率趋势
            2. 指出做得好的地方
            3. 提出改进建议
            4. 给出下周规划建议
            
            请用友好、鼓励的语气，控制在300字以内。
            """, JSON.toJSONString(stats, true));
    }
}
```

### 5.5 前端集成

```typescript
// src/api/recommend.ts
import client from './client'
import type { ApiResponse } from '../types'

export interface TimeSlotRecommendation {
  timeSlot: string
  score: number
  reason: string
}

export interface TaskPriorityScore {
  taskId: number
  taskSubject: string
  score: number
  factors: string[]
}

export interface EfficiencyPrediction {
  probability: number
  insight: string
}

export const recommendApi = {
  getTimeSlots: (date: string, taskType: string) =>
    client.get<ApiResponse<TimeSlotRecommendation[]>>(
      `/recommend/time-slots?date=${date}&taskType=${taskType}`
    ),

  getTaskPriority: () =>
    client.get<ApiResponse<TaskPriorityScore[]>>('/recommend/task-priority'),

  predictEfficiency: (planId: number) =>
    client.get<ApiResponse<EfficiencyPrediction>>(
      `/recommend/efficiency/${planId}`
    ),

  getWeeklyInsight: () =>
    client.get<ApiResponse<string>>('/recommend/weekly-insight'),
}
```

### 5.6 验收标准

| 验收项 | 标准 | 验证方式 |
|--------|------|----------|
| 时间段推荐准确率 | > 70% | 用户反馈 |
| 任务排序合理性 | Top-3 包含实际优先任务 | 测试用例 |
| 效率预测误差 | < 20% | 历史数据验证 |
| AI 洞察质量 | 用户满意度 > 4/5 | 问卷调查 |

---

## 六、第四阶段：工程化

### 6.1 Docker 容器化

#### 6.1.1 Dockerfile

```dockerfile
# Dockerfile - 后端
FROM eclipse-temurin:17-jre-alpine

WORKDIR /app

COPY target/efficiency-platform-*.jar app.jar

ENV TZ=Asia/Shanghai
ENV JAVA_OPTS="-Xms512m -Xmx1024m"

EXPOSE 8001

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
```

```dockerfile
# Dockerfile - 前端
FROM node:20-alpine AS builder

WORKDIR /app
COPY package*.json ./
RUN npm ci
COPY . .
RUN npm run build

FROM nginx:alpine
COPY --from=builder /app/dist /usr/share/nginx/html
COPY nginx.conf /etc/nginx/conf.d/default.conf
EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]
```

#### 6.1.2 Docker Compose

```yaml
# docker-compose.yml
version: '3.8'

services:
  mysql:
    image: mysql:8.0
    container_name: efficiency-mysql
    environment:
      MYSQL_ROOT_PASSWORD: ${MYSQL_ROOT_PASSWORD}
      MYSQL_DATABASE: efficiency
      TZ: Asia/Shanghai
    volumes:
      - mysql_data:/var/lib/mysql
      - ./backend/src/main/resources/db/init.sql:/docker-entrypoint-initdb.d/init.sql
    ports:
      - "3306:3306"
    healthcheck:
      test: ["CMD", "mysqladmin", "ping", "-h", "localhost"]
      interval: 10s
      timeout: 5s
      retries: 5

  redis:
    image: redis:7-alpine
    container_name: efficiency-redis
    ports:
      - "6379:6379"
    volumes:
      - redis_data:/data
    healthcheck:
      test: ["CMD", "redis-cli", "ping"]
      interval: 10s
      timeout: 5s
      retries: 5

  chroma:
    image: chromadb/chroma:latest
    container_name: efficiency-chroma
    ports:
      - "8000:8000"
    volumes:
      - chroma_data:/chroma/chroma
    environment:
      - CHROMA_SERVER_HOST=0.0.0.0
      - CHROMA_SERVER_HTTP_PORT=8000

  backend:
    build:
      context: ./backend
      dockerfile: Dockerfile
    container_name: efficiency-backend
    environment:
      SPRING_DATASOURCE_URL: jdbc:mysql://mysql:3306/efficiency
      SPRING_DATASOURCE_USERNAME: root
      SPRING_DATASOURCE_PASSWORD: ${MYSQL_ROOT_PASSWORD}
      SPRING_DATA_REDIS_HOST: redis
      CHROMA_HOST: chroma
      CHROMA_PORT: 8000
      DEEPSEEK_API_KEY: ${DEEPSEEK_API_KEY}
    ports:
      - "8001:8001"
    depends_on:
      mysql:
        condition: service_healthy
      redis:
        condition: service_healthy
      chroma:
        condition: service_started

  frontend:
    build:
      context: ./frontend
      dockerfile: Dockerfile
    container_name: efficiency-frontend
    ports:
      - "80:80"
    depends_on:
      - backend

volumes:
  mysql_data:
  redis_data:
  chroma_data:
```

### 6.2 CI/CD 配置

```yaml
# .github/workflows/ci.yml
name: CI/CD Pipeline

on:
  push:
    branches: [main, develop]
  pull_request:
    branches: [main]

jobs:
  test:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      
      - name: Set up JDK 17
        uses: actions/setup-java@v4
        with:
          java-version: '17'
          distribution: 'temurin'
          
      - name: Cache Maven packages
        uses: actions/cache@v3
        with:
          path: ~/.m2
          key: ${{ runner.os }}-m2-${{ hashFiles('**/pom.xml') }}
          
      - name: Run tests
        run: cd backend && mvn test
        
      - name: Generate coverage report
        run: cd backend && mvn jacoco:report
        
      - name: Upload coverage
        uses: codecov/codecov-action@v3
        with:
          files: backend/target/site/jacoco/jacoco.xml

  build:
    needs: test
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      
      - name: Build backend
        run: cd backend && mvn package -DskipTests
        
      - name: Build frontend
        run: |
          cd frontend
          npm ci
          npm run build
          
      - name: Build Docker images
        run: |
          docker-compose build
          
      - name: Push to registry
        if: github.ref == 'refs/heads/main'
        run: |
          echo ${{ secrets.DOCKER_PASSWORD }} | docker login -u ${{ secrets.DOCKER_USERNAME }} --password-stdin
          docker-compose push
```

### 6.3 监控配置

#### 6.3.1 Prometheus 配置

```yaml
# prometheus.yml
global:
  scrape_interval: 15s

scrape_configs:
  - job_name: 'efficiency-backend'
    metrics_path: '/actuator/prometheus'
    static_configs:
      - targets: ['backend:8001']
        
  - job_name: 'redis'
    static_configs:
      - targets: ['redis-exporter:9121']
        
  - job_name: 'mysql'
    static_configs:
      - targets: ['mysql-exporter:9104']
```

#### 6.3.2 Spring Boot Actuator

```yaml
# application.yml
management:
  endpoints:
    web:
      exposure:
        include: health,info,prometheus,metrics
  metrics:
    tags:
      application: efficiency-platform
    export:
      prometheus:
        enabled: true
```

### 6.4 验收标准

| 验收项 | 标准 | 验证方式 |
|--------|------|----------|
| Docker 部署 | 一键启动所有服务 | docker-compose up |
| CI/CD 流程 | 自动测试、构建、部署 | GitHub Actions |
| 监控告警 | 关键指标可视化 | Grafana Dashboard |
| 日志收集 | 集中化日志管理 | ELK Stack |

---

## 七、API 设计

### 7.1 新增 API 列表

| 模块 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 推荐 | GET | `/recommend/time-slots` | 时间段推荐 |
| 推荐 | GET | `/recommend/task-priority` | 任务优先级排序 |
| 推荐 | GET | `/recommend/efficiency/{planId}` | 效率预测 |
| 推荐 | GET | `/recommend/weekly-insight` | 周度洞察 |
| 知识 | GET | `/knowledge/search` | 知识库搜索 |
| 知识 | POST | `/knowledge/experience` | 保存经验 |
| 画像 | GET | `/profile/habits` | 获取用户习惯 |
| 画像 | GET | `/profile/stats` | 获取用户统计 |

### 7.2 API 详细设计

#### 7.2.1 时间段推荐

```
GET /api/recommend/time-slots

Request:
  Query Parameters:
    - date: string (required) - 日期，格式 YYYY-MM-DD
    - taskType: string (optional) - 任务类型
    - estimatedMinutes: int (optional) - 预估时长

Response:
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "timeSlot": "09:00-10:00",
      "score": 0.92,
      "reason": "该时段历史完成率92%，适合专注工作"
    },
    {
      "timeSlot": "14:00-15:30",
      "score": 0.85,
      "reason": "下午时段，适合处理复杂任务"
    }
  ]
}
```

#### 7.2.2 任务优先级排序

```
GET /api/recommend/task-priority

Response:
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "taskId": 123,
      "taskSubject": "完成毕业论文初稿",
      "score": 0.95,
      "factors": ["紧急度高", "用户标记高优先级", "符合你的偏好"]
    },
    {
      "taskId": 124,
      "taskSubject": "复习数据结构",
      "score": 0.78,
      "factors": ["截止日期临近"]
    }
  ]
}
```

---

## 八、时间规划

### 8.1 整体时间线

```
┌─────────────────────────────────────────────────────────────────────────┐
│                        项目升级时间线 (12周)                             │
├─────────────────────────────────────────────────────────────────────────┤
│                                                                         │
│  第1-2周: 第一阶段 - 架构优化                                           │
│  ├── 移除 ReActAgentService                                             │
│  ├── 集成 Redis 缓存                                                    │
│  └── 完善单元测试                                                       │
│                                                                         │
│  第3-5周: 第二阶段 - RAG 知识库                                         │
│  ├── 集成 Chroma 向量数据库                                             │
│  ├── 实现用户习惯学习                                                   │
│  ├── 实现 RAG 检索增强                                                  │
│  └── 集成 Knowledge Tools                                               │
│                                                                         │
│  第6-8周: 第三阶段 - 智能推荐                                           │
│  ├── 实现时间段推荐算法                                                 │
│  ├── 实现任务优先级排序                                                 │
│  ├── 实现效率预测模型                                                   │
│  └── 实现 AI 洞察报告                                                   │
│                                                                         │
│  第9-10周: 第四阶段 - 工程化                                            │
│  ├── Docker 容器化                                                      │
│  ├── CI/CD 流程                                                         │
│  └── 监控告警                                                           │
│                                                                         │
│  第11-12周: 测试与文档                                                  │
│  ├── 系统测试                                                           │
│  ├── 性能优化                                                           │
│  └── 论文撰写                                                           │
│                                                                         │
└─────────────────────────────────────────────────────────────────────────┘
```

### 8.2 详细任务分解

| 阶段 | 周次 | 任务 | 产出 |
|------|------|------|------|
| 一 | 1 | 移除 ReActAgentService，迁移工具类 | 代码重构完成 |
| 一 | 2 | Redis 缓存集成，单元测试 | 缓存服务、测试报告 |
| 二 | 3 | Chroma 集成，向量服务实现 | 向量数据库运行 |
| 二 | 4 | 用户习惯分析服务 | 习惯学习服务 |
| 二 | 5 | RAG 服务，Knowledge Tools | RAG 服务完成 |
| 三 | 6 | 时间段推荐算法 | 推荐算法实现 |
| 三 | 7 | 任务排序，效率预测 | 推荐服务完成 |
| 三 | 8 | AI 洞察，前端集成 | 功能完整 |
| 四 | 9 | Docker 化，docker-compose | 容器化完成 |
| 四 | 10 | CI/CD，监控配置 | 自动化流程 |
| 五 | 11 | 系统测试，性能优化 | 测试报告 |
| 五 | 12 | 文档整理，论文撰写 | 完整文档 |

---

## 九、验收标准

### 9.1 功能验收

| 功能模块 | 验收标准 | 测试方法 |
|----------|----------|----------|
| AI Agent | 统一使用 Langchain4j，工具调用正常 | 功能测试 |
| Redis 缓存 | 缓存命中率 > 50% | 监控指标 |
| RAG 检索 | 相关度 > 0.7，响应时间 < 500ms | 性能测试 |
| 时间段推荐 | 准确率 > 70% | 用户反馈 |
| 任务排序 | Top-3 包含实际优先任务 | 测试用例 |
| 效率预测 | 误差 < 20% | 历史验证 |
| Docker 部署 | 一键启动，服务正常 | 部署测试 |

### 9.2 质量验收

| 质量指标 | 目标 | 验证方式 |
|----------|------|----------|
| 单元测试覆盖率 | > 70% | JaCoCo 报告 |
| 代码规范 | 无严重问题 | SonarQube |
| API 文档 | 完整准确 | Knife4j |
| 部署文档 | 可复现 | 手动验证 |

### 9.3 论文素材

| 章节 | 内容 | 来源 |
|------|------|------|
| 绪论 | 背景意义、研究现状 | 文献调研 |
| 技术选型 | Spring Boot、Langchain4j、RAG | 技术文档 |
| 系统设计 | 架构设计、数据库设计 | 本文档 |
| 核心实现 | AI Agent、推荐算法、RAG | 代码实现 |
| 测试验证 | 功能测试、性能测试 | 测试报告 |
| 总结展望 | 创新点、不足与展望 | 项目总结 |

---

## 十、风险评估

| 风险 | 可能性 | 影响 | 应对措施 |
|------|--------|------|----------|
| DeepSeek API 不稳定 | 中 | 高 | 添加重试机制，准备备用模型 |
| 向量数据库性能问题 | 低 | 中 | 优化索引，限制向量维度 |
| 推荐算法效果不佳 | 中 | 中 | 收集用户反馈，迭代优化 |
| 时间不足 | 中 | 高 | 优先核心功能，预留缓冲时间 |

---

## 附录

### A. 技术栈清单

| 类别 | 技术 | 版本 |
|------|------|------|
| 后端框架 | Spring Boot | 3.2.0 |
| 认证授权 | Sa-Token | 1.37.0 |
| ORM | MyBatis-Plus | 3.5.5 |
| AI 框架 | Langchain4j | 0.36.2 |
| 向量数据库 | Chroma | latest |
| 缓存 | Redis | 7.x |
| 前端框架 | React | 19.0.0 |
| UI 组件 | Ant Design | 5.22.7 |
| 状态管理 | Zustand | 5.0.2 |
| 容器化 | Docker | 24.x |
| CI/CD | GitHub Actions | - |
| 监控 | Prometheus + Grafana | - |

### B. 参考资料

1. Langchain4j 官方文档: https://docs.langchain4j.dev/
2. Chroma 官方文档: https://docs.trychroma.com/
3. Spring Boot 官方文档: https://spring.io/projects/spring-boot
4. RAG 技术综述: Retrieval-Augmented Generation for Knowledge-Intensive NLP Tasks

---

**文档版本历史**

| 版本 | 日期 | 修改内容 | 作者 |
|------|------|----------|------|
| v1.0 | 2026-02-23 | 初始版本 | - |
