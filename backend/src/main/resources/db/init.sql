CREATE DATABASE IF NOT EXISTS efficiency DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE efficiency;

CREATE TABLE IF NOT EXISTS users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    username VARCHAR(50) UNIQUE NOT NULL COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码',
    email VARCHAR(100) UNIQUE COMMENT '邮箱',
    nickname VARCHAR(50) COMMENT '昵称',
    avatar VARCHAR(500) COMMENT '头像URL',
    status TINYINT DEFAULT 1 COMMENT '状态 1-正常 0-禁用',
    role VARCHAR(50) DEFAULT 'user' COMMENT '角色',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_at DATETIME COMMENT '软删除时间',
    is_deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    INDEX idx_username (username),
    INDEX idx_email (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

CREATE TABLE IF NOT EXISTS plans (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '计划ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    title VARCHAR(200) COMMENT '计划标题',
    description TEXT COMMENT '计划描述',
    plan_type VARCHAR(50) NOT NULL COMMENT '计划类型(STUDY/WORK/FITNESS/READING)',
    plan_date DATE NOT NULL COMMENT '计划日期',
    total_hours DECIMAL(5,2) COMMENT '总计划时长',
    status VARCHAR(20) DEFAULT 'ACTIVE' COMMENT '状态',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_at DATETIME COMMENT '软删除时间',
    is_deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    FOREIGN KEY (user_id) REFERENCES users(id),
    INDEX idx_user_date (user_id, plan_date),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='计划表';

CREATE TABLE IF NOT EXISTS tasks (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '任务ID',
    plan_id BIGINT NOT NULL COMMENT '所属计划ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    subject VARCHAR(200) NOT NULL COMMENT '任务主题',
    content TEXT COMMENT '任务内容',
    start_time DATETIME COMMENT '开始时间',
    end_time DATETIME COMMENT '结束时间',
    priority INT DEFAULT 2 COMMENT '优先级',
    estimated_minutes INT COMMENT '预估时长',
    actual_minutes INT COMMENT '实际时长',
    status VARCHAR(20) DEFAULT 'PENDING' COMMENT '状态',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_at DATETIME COMMENT '软删除时间',
    is_deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    FOREIGN KEY (plan_id) REFERENCES plans(id),
    FOREIGN KEY (user_id) REFERENCES users(id),
    INDEX idx_plan_id (plan_id),
    INDEX idx_user_id (user_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='任务表';

CREATE TABLE IF NOT EXISTS plan_templates (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '模板ID',
    name VARCHAR(100) NOT NULL COMMENT '模板名称',
    description TEXT COMMENT '模板描述',
    task_type VARCHAR(50) NOT NULL COMMENT '任务类型',
    template_content TEXT NOT NULL COMMENT '模板内容JSON',
    is_public TINYINT DEFAULT 1 COMMENT '是否公开 1-公开 0-私有',
    creator_id BIGINT COMMENT '创建者ID',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    is_deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    INDEX idx_task_type (task_type),
    INDEX idx_is_public (is_public)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='计划模板表';

INSERT INTO plan_templates (name, description, task_type, template_content, is_public) VALUES
('每日学习计划模板', '适用于日常学习的计划模板，包含预习、复习、作业等环节', 'STUDY', '{"tasks":[{"subject":"预习新课","estimatedMinutes":30},{"subject":"复习旧知识","estimatedMinutes":30},{"subject":"完成作业","estimatedMinutes":60},{"subject":"整理笔记","estimatedMinutes":20}]}', 1),
('每日工作计划模板', '适用于日常工作的计划模板，包含会议、任务、总结等环节', 'WORK', '{"tasks":[{"subject":"晨会","estimatedMinutes":15},{"subject":"核心工作任务","estimatedMinutes":120},{"subject":"邮件处理","estimatedMinutes":30},{"subject":"工作总结","estimatedMinutes":15}]}', 1),
('健身计划模板', '适用于日常健身的计划模板', 'FITNESS', '{"tasks":[{"subject":"热身运动","estimatedMinutes":10},{"subject":"有氧运动","estimatedMinutes":30},{"subject":"力量训练","estimatedMinutes":30},{"subject":"拉伸放松","estimatedMinutes":10}]}', 1),
('阅读计划模板', '适用于阅读学习的计划模板', 'READING', '{"tasks":[{"subject":"阅读指定章节","estimatedMinutes":45},{"subject":"做读书笔记","estimatedMinutes":15},{"subject":"思考与总结","estimatedMinutes":10}]}', 1);

INSERT INTO users (username, password, email, nickname, status, role) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', 'admin@example.com', '管理员', 1, 'admin');
