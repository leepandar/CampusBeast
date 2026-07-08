CREATE DATABASE IF NOT EXISTS campus_beast DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE campus_beast;

CREATE TABLE IF NOT EXISTS t_user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '用户ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码',
    nickname VARCHAR(50) COMMENT '昵称',
    avatar VARCHAR(255) COMMENT '头像',
    email VARCHAR(100) COMMENT '邮箱',
    phone VARCHAR(20) COMMENT '手机号',
    role VARCHAR(20) DEFAULT 'STUDENT' COMMENT '角色：TEACHER/STUDENT/ADMIN',
    status INT DEFAULT 1 COMMENT '状态：0禁用 1启用',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted INT DEFAULT 0 COMMENT '逻辑删除：0未删除 1已删除',
    version INT DEFAULT 0 COMMENT '乐观锁版本号',
    INDEX idx_username (username),
    INDEX idx_role (role)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

CREATE TABLE IF NOT EXISTS t_school (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '学校ID',
    school_name VARCHAR(100) NOT NULL COMMENT '学校名称',
    address VARCHAR(255) COMMENT '学校地址',
    logo VARCHAR(255) COMMENT '学校Logo',
    status INT DEFAULT 1 COMMENT '状态：0禁用 1启用',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted INT DEFAULT 0 COMMENT '逻辑删除：0未删除 1已删除',
    version INT DEFAULT 0 COMMENT '乐观锁版本号',
    INDEX idx_school_name (school_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学校表';

CREATE TABLE IF NOT EXISTS t_grade (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '年级ID',
    school_id BIGINT NOT NULL COMMENT '学校ID',
    grade_name VARCHAR(50) NOT NULL COMMENT '年级名称',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted INT DEFAULT 0 COMMENT '逻辑删除：0未删除 1已删除',
    version INT DEFAULT 0 COMMENT '乐观锁版本号',
    INDEX idx_school_id (school_id),
    INDEX idx_grade_name (grade_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='年级表';

CREATE TABLE IF NOT EXISTS t_class (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '班级ID',
    school_id BIGINT NOT NULL COMMENT '学校ID',
    grade_id BIGINT NOT NULL COMMENT '年级ID',
    class_name VARCHAR(50) NOT NULL COMMENT '班级名称',
    teacher_id BIGINT COMMENT '班主任ID',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted INT DEFAULT 0 COMMENT '逻辑删除：0未删除 1已删除',
    version INT DEFAULT 0 COMMENT '乐观锁版本号',
    INDEX idx_school_id (school_id),
    INDEX idx_grade_id (grade_id),
    INDEX idx_teacher_id (teacher_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='班级表';

CREATE TABLE IF NOT EXISTS t_student (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '学生ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    class_id BIGINT NOT NULL COMMENT '班级ID',
    student_name VARCHAR(50) NOT NULL COMMENT '学生姓名',
    student_no VARCHAR(20) COMMENT '学号',
    score INT DEFAULT 0 COMMENT '积分',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted INT DEFAULT 0 COMMENT '逻辑删除：0未删除 1已删除',
    version INT DEFAULT 0 COMMENT '乐观锁版本号',
    INDEX idx_user_id (user_id),
    INDEX idx_class_id (class_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学生表';

CREATE TABLE IF NOT EXISTS t_beast (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '神兽ID',
    class_id BIGINT NOT NULL COMMENT '班级ID',
    name VARCHAR(50) NOT NULL COMMENT '神兽名称',
    species VARCHAR(50) COMMENT '神兽种类',
    stage INT DEFAULT 1 COMMENT '成长阶段：1-6',
    level INT DEFAULT 1 COMMENT '等级',
    exp BIGINT DEFAULT 0 COMMENT '经验值',
    energy INT DEFAULT 100 COMMENT '精力值',
    health INT DEFAULT 100 COMMENT '健康值',
    happiness INT DEFAULT 100 COMMENT '快乐值',
    affinity INT DEFAULT 0 COMMENT '亲密度',
    avatar VARCHAR(255) COMMENT '神兽头像',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted INT DEFAULT 0 COMMENT '逻辑删除：0未删除 1已删除',
    version INT DEFAULT 0 COMMENT '乐观锁版本号',
    INDEX idx_class_id (class_id),
    INDEX idx_stage (stage),
    INDEX idx_level (level)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='神兽表';

CREATE TABLE IF NOT EXISTS t_beast_growth_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '日志ID',
    beast_id BIGINT NOT NULL COMMENT '神兽ID',
    change_type VARCHAR(20) NOT NULL COMMENT '变化类型：EXP/LEVEL_UP/EVOLVE',
    change_value INT COMMENT '变化值',
    before_value INT COMMENT '变化前值',
    after_value INT COMMENT '变化后值',
    source VARCHAR(50) COMMENT '来源',
    remark VARCHAR(255) COMMENT '备注',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_beast_id (beast_id),
    INDEX idx_change_type (change_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='神兽成长日志表';

CREATE TABLE IF NOT EXISTS t_beast_evolution (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '进化ID',
    species VARCHAR(50) NOT NULL COMMENT '神兽种类',
    from_stage INT NOT NULL COMMENT '进化前阶段',
    to_stage INT NOT NULL COMMENT '进化后阶段',
    require_level INT COMMENT '要求等级',
    require_exp BIGINT COMMENT '要求经验',
    condition_type VARCHAR(20) COMMENT '条件类型',
    condition_value VARCHAR(255) COMMENT '条件值',
    target_name VARCHAR(50) COMMENT '进化后名称',
    target_avatar VARCHAR(255) COMMENT '进化后头像',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_species (species),
    INDEX idx_from_stage (from_stage)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='神兽进化表';

CREATE TABLE IF NOT EXISTS t_task (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '任务ID',
    task_name VARCHAR(100) NOT NULL COMMENT '任务名称',
    task_type VARCHAR(20) COMMENT '任务类型：DAILY/WEEKLY/ONCE',
    difficulty INT DEFAULT 1 COMMENT '难度：1简单 2中等 3困难',
    exp_reward INT DEFAULT 0 COMMENT '经验奖励',
    energy_reward INT DEFAULT 0 COMMENT '精力奖励',
    health_reward INT DEFAULT 0 COMMENT '健康奖励',
    happiness_reward INT DEFAULT 0 COMMENT '快乐奖励',
    affinity_reward INT DEFAULT 0 COMMENT '亲密度奖励',
    description VARCHAR(500) COMMENT '任务描述',
    icon VARCHAR(255) COMMENT '任务图标',
    status INT DEFAULT 1 COMMENT '状态：0禁用 1启用',
    repeat_type INT DEFAULT 0 COMMENT '重复类型：0不重复 1每日 2每周',
    max_count INT DEFAULT 1 COMMENT '最大完成次数',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted INT DEFAULT 0 COMMENT '逻辑删除：0未删除 1已删除',
    version INT DEFAULT 0 COMMENT '乐观锁版本号',
    INDEX idx_task_type (task_type),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='任务表';

CREATE TABLE IF NOT EXISTS t_student_task (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '学生任务ID',
    student_id BIGINT NOT NULL COMMENT '学生ID',
    task_id BIGINT NOT NULL COMMENT '任务ID',
    status INT DEFAULT 0 COMMENT '状态：0进行中 1已取消 2已完成',
    completed_count INT DEFAULT 0 COMMENT '已完成次数',
    completed_time VARCHAR(50) COMMENT '完成时间',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_student_id (student_id),
    INDEX idx_task_id (task_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学生任务关联表';

CREATE TABLE IF NOT EXISTS t_story_chapter (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '章节ID',
    chapter_title VARCHAR(100) NOT NULL COMMENT '章节标题',
    chapter_content TEXT COMMENT '章节内容',
    chapter_order INT DEFAULT 0 COMMENT '章节顺序',
    beast_id BIGINT NOT NULL COMMENT '神兽ID',
    status INT DEFAULT 1 COMMENT '状态：0禁用 1启用',
    ai_generated_content TEXT COMMENT 'AI生成内容',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted INT DEFAULT 0 COMMENT '逻辑删除：0未删除 1已删除',
    version INT DEFAULT 0 COMMENT '乐观锁版本号',
    INDEX idx_beast_id (beast_id),
    INDEX idx_chapter_order (chapter_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='剧情章节表';

CREATE TABLE IF NOT EXISTS t_story_interaction (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '交互ID',
    chapter_id BIGINT NOT NULL COMMENT '章节ID',
    student_id BIGINT NOT NULL COMMENT '学生ID',
    student_input TEXT COMMENT '学生输入',
    ai_response TEXT COMMENT 'AI响应',
    emotion_type VARCHAR(20) COMMENT '情感类型',
    emotion_value INT COMMENT '情感值',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_chapter_id (chapter_id),
    INDEX idx_student_id (student_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='剧情交互表';

INSERT INTO t_user (username, password, nickname, role, status) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '管理员', 'ADMIN', 1);

INSERT INTO t_school (school_name, address, status) VALUES
('阳光小学', '北京市朝阳区阳光路100号', 1),
('希望中学', '北京市海淀区希望大街88号', 1);

INSERT INTO t_grade (school_id, grade_name) VALUES
(1, '一年级'),
(1, '二年级'),
(1, '三年级'),
(2, '初一'),
(2, '初二'),
(2, '初三');

INSERT INTO t_class (school_id, grade_id, class_name) VALUES
(1, 1, '一年级一班'),
(1, 1, '一年级二班'),
(1, 2, '二年级一班'),
(2, 4, '初一一班'),
(2, 4, '初一二班');

INSERT INTO t_task (task_name, task_type, difficulty, exp_reward, description, repeat_type, max_count) VALUES
('每天签到', 'DAILY', 1, 10, '每天登录签到获得奖励', 1, 1),
('完成作业', 'DAILY', 2, 20, '认真完成当天作业', 1, 1),
('课堂发言', 'DAILY', 1, 15, '积极参与课堂讨论', 1, 3),
('帮助同学', 'ONCE', 3, 50, '帮助遇到困难的同学', 0, 1),
('每周阅读', 'WEEKLY', 2, 30, '每周阅读一本书', 2, 1);

INSERT INTO t_beast_evolution (species, from_stage, to_stage, require_level, require_exp, target_name) VALUES
('麒麟', 1, 2, 10, 100, '幼麒麟'),
('麒麟', 2, 3, 20, 325, '成长麒麟'),
('麒麟', 3, 4, 30, 781, '成年麒麟'),
('麒麟', 4, 5, 40, 1757, '圣兽麒麟'),
('麒麟', 5, 6, 50, 3954, '神兽麒麟');