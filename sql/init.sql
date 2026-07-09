CREATE DATABASE IF NOT EXISTS campus_beast DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE campus_beast;

-- ========== 用户体系 ==========
CREATE TABLE IF NOT EXISTS t_user (
    id BIGINT PRIMARY KEY COMMENT '用户ID',
    username VARCHAR(64) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(128) NOT NULL COMMENT '密码',
    nickname VARCHAR(64) COMMENT '昵称',
    avatar VARCHAR(512) COMMENT '头像',
    phone VARCHAR(32) COMMENT '手机号',
    user_type VARCHAR(32) COMMENT '用户类型: ADMIN/TEACHER/STUDENT/PARENT',
    status INT DEFAULT 1 COMMENT '状态：0禁用 1启用',
    tenant_id BIGINT DEFAULT 0 COMMENT '租户ID',
    create_time DATETIME COMMENT '创建时间',
    update_time DATETIME COMMENT '更新时间',
    deleted INT DEFAULT 0 COMMENT '逻辑删除：0未删除 1已删除',
    version INT DEFAULT 0 COMMENT '乐观锁版本号',
    INDEX idx_username (username),
    INDEX idx_user_type (user_type),
    INDEX idx_tenant_id (tenant_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

CREATE TABLE IF NOT EXISTS t_role (
    id BIGINT PRIMARY KEY COMMENT '角色ID',
    role_code VARCHAR(64) COMMENT '角色编码',
    role_name VARCHAR(64) COMMENT '角色名称',
    tenant_id BIGINT DEFAULT 0 COMMENT '租户ID',
    create_time DATETIME COMMENT '创建时间',
    update_time DATETIME COMMENT '更新时间',
    deleted INT DEFAULT 0 COMMENT '逻辑删除',
    version INT DEFAULT 0 COMMENT '乐观锁版本号'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

CREATE TABLE IF NOT EXISTS t_user_role (
    id BIGINT PRIMARY KEY COMMENT '用户角色ID',
    user_id BIGINT COMMENT '用户ID',
    role_id BIGINT COMMENT '角色ID',
    tenant_id BIGINT DEFAULT 0 COMMENT '租户ID',
    create_time DATETIME COMMENT '创建时间',
    update_time DATETIME COMMENT '更新时间',
    deleted INT DEFAULT 0 COMMENT '逻辑删除',
    version INT DEFAULT 0 COMMENT '乐观锁版本号'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关系表';

-- ========== 学校组织体系 ==========
CREATE TABLE IF NOT EXISTS t_school (
    id BIGINT PRIMARY KEY COMMENT '学校ID',
    school_name VARCHAR(128) NOT NULL COMMENT '学校名称',
    address VARCHAR(256) COMMENT '学校地址',
    logo VARCHAR(512) COMMENT '学校Logo',
    status INT DEFAULT 1 COMMENT '状态：0禁用 1启用',
    create_time DATETIME COMMENT '创建时间',
    update_time DATETIME COMMENT '更新时间',
    deleted INT DEFAULT 0 COMMENT '逻辑删除',
    version INT DEFAULT 0 COMMENT '乐观锁版本号',
    INDEX idx_school_name (school_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学校表';

CREATE TABLE IF NOT EXISTS t_grade (
    id BIGINT PRIMARY KEY COMMENT '年级ID',
    school_id BIGINT NOT NULL COMMENT '学校ID',
    grade_name VARCHAR(64) NOT NULL COMMENT '年级名称',
    tenant_id BIGINT DEFAULT 0 COMMENT '租户ID',
    create_time DATETIME COMMENT '创建时间',
    update_time DATETIME COMMENT '更新时间',
    deleted INT DEFAULT 0 COMMENT '逻辑删除',
    version INT DEFAULT 0 COMMENT '乐观锁版本号',
    INDEX idx_school_id (school_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='年级表';

CREATE TABLE IF NOT EXISTS t_class (
    id BIGINT PRIMARY KEY COMMENT '班级ID',
    school_id BIGINT NOT NULL COMMENT '学校ID',
    grade_id BIGINT NOT NULL COMMENT '年级ID',
    class_name VARCHAR(64) NOT NULL COMMENT '班级名称',
    teacher_id BIGINT COMMENT '班主任ID',
    beast_id BIGINT COMMENT '班级神兽ID',
    tenant_id BIGINT DEFAULT 0 COMMENT '租户ID',
    create_time DATETIME COMMENT '创建时间',
    update_time DATETIME COMMENT '更新时间',
    deleted INT DEFAULT 0 COMMENT '逻辑删除',
    version INT DEFAULT 0 COMMENT '乐观锁版本号',
    INDEX idx_school_id (school_id),
    INDEX idx_grade_id (grade_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='班级表';

CREATE TABLE IF NOT EXISTS t_student (
    id BIGINT PRIMARY KEY COMMENT '学生ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    class_id BIGINT NOT NULL COMMENT '班级ID',
    student_name VARCHAR(64) NOT NULL COMMENT '学生姓名',
    student_no VARCHAR(64) COMMENT '学号',
    score INT DEFAULT 0 COMMENT '积分',
    growth_value INT DEFAULT 0 COMMENT '成长值',
    tenant_id BIGINT DEFAULT 0 COMMENT '租户ID',
    create_time DATETIME COMMENT '创建时间',
    update_time DATETIME COMMENT '更新时间',
    deleted INT DEFAULT 0 COMMENT '逻辑删除',
    version INT DEFAULT 0 COMMENT '乐观锁版本号',
    INDEX idx_user_id (user_id),
    INDEX idx_class_id (class_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学生表';

-- ========== 神兽系统 ==========
CREATE TABLE IF NOT EXISTS t_beast (
    id BIGINT PRIMARY KEY COMMENT '神兽ID',
    class_id BIGINT NOT NULL COMMENT '班级ID',
    name VARCHAR(64) NOT NULL COMMENT '神兽名称',
    species VARCHAR(64) COMMENT '神兽种类',
    stage INT DEFAULT 1 COMMENT '成长阶段：1-6',
    level INT DEFAULT 1 COMMENT '等级',
    exp BIGINT DEFAULT 0 COMMENT '经验值',
    energy INT DEFAULT 100 COMMENT '精力值',
    health INT DEFAULT 100 COMMENT '健康值',
    happiness INT DEFAULT 100 COMMENT '快乐值',
    affinity INT DEFAULT 0 COMMENT '亲密度',
    avatar VARCHAR(512) COMMENT '神兽头像',
    tenant_id BIGINT DEFAULT 0 COMMENT '租户ID',
    create_time DATETIME COMMENT '创建时间',
    update_time DATETIME COMMENT '更新时间',
    deleted INT DEFAULT 0 COMMENT '逻辑删除',
    version INT DEFAULT 0 COMMENT '乐观锁版本号',
    INDEX idx_class_id (class_id),
    INDEX idx_stage (stage),
    INDEX idx_level (level)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='神兽表';

CREATE TABLE IF NOT EXISTS t_beast_growth_log (
    id BIGINT PRIMARY KEY COMMENT '日志ID',
    beast_id BIGINT NOT NULL COMMENT '神兽ID',
    change_type VARCHAR(64) NOT NULL COMMENT '变化类型：EXP/LEVEL_UP/EVOLVE',
    change_value INT COMMENT '变化值',
    before_value INT COMMENT '变化前值',
    after_value INT COMMENT '变化后值',
    source VARCHAR(128) COMMENT '来源',
    remark VARCHAR(512) COMMENT '备注',
    tenant_id BIGINT DEFAULT 0 COMMENT '租户ID',
    create_time DATETIME COMMENT '创建时间',
    update_time DATETIME COMMENT '更新时间',
    deleted INT DEFAULT 0 COMMENT '逻辑删除',
    version INT DEFAULT 0 COMMENT '乐观锁版本号',
    INDEX idx_beast_id (beast_id),
    INDEX idx_change_type (change_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='神兽成长日志表';

CREATE TABLE IF NOT EXISTS t_beast_evolution (
    id BIGINT PRIMARY KEY COMMENT '进化ID',
    species VARCHAR(64) NOT NULL COMMENT '神兽种类',
    from_stage INT NOT NULL COMMENT '进化前阶段',
    to_stage INT NOT NULL COMMENT '进化后阶段',
    require_level INT COMMENT '要求等级',
    require_exp BIGINT COMMENT '要求经验',
    condition_type VARCHAR(64) COMMENT '条件类型',
    condition_value VARCHAR(512) COMMENT '条件值',
    target_name VARCHAR(64) COMMENT '进化后名称',
    target_avatar VARCHAR(512) COMMENT '进化后头像',
    create_time DATETIME COMMENT '创建时间',
    update_time DATETIME COMMENT '更新时间',
    deleted INT DEFAULT 0 COMMENT '逻辑删除',
    version INT DEFAULT 0 COMMENT '乐观锁版本号',
    INDEX idx_species (species),
    INDEX idx_from_stage (from_stage)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='神兽进化表';

-- ========== 任务系统 ==========
CREATE TABLE IF NOT EXISTS t_task (
    id BIGINT PRIMARY KEY COMMENT '任务ID',
    task_name VARCHAR(128) NOT NULL COMMENT '任务名称',
    task_type VARCHAR(64) COMMENT '任务类型：DAILY/WEEKLY/ONCE',
    difficulty INT DEFAULT 1 COMMENT '难度：1简单 2中等 3困难',
    exp_reward INT DEFAULT 0 COMMENT '经验奖励',
    energy_reward INT DEFAULT 0 COMMENT '精力奖励',
    health_reward INT DEFAULT 0 COMMENT '健康奖励',
    happiness_reward INT DEFAULT 0 COMMENT '快乐奖励',
    affinity_reward INT DEFAULT 0 COMMENT '亲密度奖励',
    description VARCHAR(512) COMMENT '任务描述',
    icon VARCHAR(255) COMMENT '任务图标',
    status INT DEFAULT 1 COMMENT '状态：0禁用 1启用',
    repeat_type INT DEFAULT 0 COMMENT '重复类型：0不重复 1每日 2每周',
    max_count INT DEFAULT 1 COMMENT '最大完成次数',
    create_time DATETIME COMMENT '创建时间',
    update_time DATETIME COMMENT '更新时间',
    deleted INT DEFAULT 0 COMMENT '逻辑删除',
    version INT DEFAULT 0 COMMENT '乐观锁版本号',
    INDEX idx_task_type (task_type),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='任务表';

CREATE TABLE IF NOT EXISTS t_student_task (
    id BIGINT PRIMARY KEY COMMENT '学生任务ID',
    student_id BIGINT NOT NULL COMMENT '学生ID',
    task_id BIGINT NOT NULL COMMENT '任务ID',
    status INT DEFAULT 0 COMMENT '状态：0进行中 1已取消 2已完成',
    completed_count INT DEFAULT 0 COMMENT '已完成次数',
    completed_time VARCHAR(50) COMMENT '完成时间',
    tenant_id BIGINT DEFAULT 0 COMMENT '租户ID',
    create_time DATETIME COMMENT '创建时间',
    update_time DATETIME COMMENT '更新时间',
    deleted INT DEFAULT 0 COMMENT '逻辑删除',
    version INT DEFAULT 0 COMMENT '乐观锁版本号',
    INDEX idx_student_id (student_id),
    INDEX idx_task_id (task_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学生任务关联表';

-- ========== 积分系统 ==========
CREATE TABLE IF NOT EXISTS t_score_log (
    id BIGINT PRIMARY KEY COMMENT '积分流水ID',
    student_id BIGINT NOT NULL COMMENT '学生ID',
    score INT COMMENT '积分变化',
    source VARCHAR(128) COMMENT '来源',
    remark VARCHAR(512) COMMENT '备注',
    tenant_id BIGINT DEFAULT 0 COMMENT '租户ID',
    create_time DATETIME COMMENT '创建时间',
    update_time DATETIME COMMENT '更新时间',
    deleted INT DEFAULT 0 COMMENT '逻辑删除',
    version INT DEFAULT 0 COMMENT '乐观锁版本号',
    INDEX idx_student_id (student_id),
    INDEX idx_source (source)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='积分流水表';

-- ========== AI剧情系统 ==========
CREATE TABLE IF NOT EXISTS t_story_chapter (
    id BIGINT PRIMARY KEY COMMENT '章节ID',
    chapter_title VARCHAR(128) NOT NULL COMMENT '章节标题',
    chapter_content TEXT COMMENT '章节内容',
    chapter_order INT DEFAULT 0 COMMENT '章节顺序',
    beast_id BIGINT NOT NULL COMMENT '神兽ID',
    status INT DEFAULT 1 COMMENT '状态：0禁用 1启用',
    ai_generated_content TEXT COMMENT 'AI生成内容',
    tenant_id BIGINT DEFAULT 0 COMMENT '租户ID',
    create_time DATETIME COMMENT '创建时间',
    update_time DATETIME COMMENT '更新时间',
    deleted INT DEFAULT 0 COMMENT '逻辑删除',
    version INT DEFAULT 0 COMMENT '乐观锁版本号',
    INDEX idx_beast_id (beast_id),
    INDEX idx_chapter_order (chapter_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='剧情章节表';

CREATE TABLE IF NOT EXISTS t_story_interaction (
    id BIGINT PRIMARY KEY COMMENT '交互ID',
    chapter_id BIGINT NOT NULL COMMENT '章节ID',
    student_id BIGINT NOT NULL COMMENT '学生ID',
    student_input TEXT COMMENT '学生输入',
    ai_response TEXT COMMENT 'AI响应',
    emotion_type VARCHAR(20) COMMENT '情感类型',
    emotion_value INT COMMENT '情感值',
    tenant_id BIGINT DEFAULT 0 COMMENT '租户ID',
    create_time DATETIME COMMENT '创建时间',
    update_time DATETIME COMMENT '更新时间',
    deleted INT DEFAULT 0 COMMENT '逻辑删除',
    version INT DEFAULT 0 COMMENT '乐观锁版本号',
    INDEX idx_chapter_id (chapter_id),
    INDEX idx_student_id (student_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='剧情交互表';

-- ========== 成就系统 ==========
CREATE TABLE IF NOT EXISTS t_achievement (
    id BIGINT PRIMARY KEY COMMENT '成就ID',
    name VARCHAR(128) NOT NULL COMMENT '成就名称',
    description VARCHAR(512) COMMENT '成就描述',
    condition_type VARCHAR(64) COMMENT '条件类型：TASK_COUNT/LEVEL/SCORE/STREAK',
    condition_value INT COMMENT '条件值',
    reward_exp INT DEFAULT 0 COMMENT '奖励经验',
    icon VARCHAR(255) COMMENT '成就图标',
    create_time DATETIME COMMENT '创建时间',
    update_time DATETIME COMMENT '更新时间',
    deleted INT DEFAULT 0 COMMENT '逻辑删除',
    version INT DEFAULT 0 COMMENT '乐观锁版本号',
    INDEX idx_condition_type (condition_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='成就定义表';

CREATE TABLE IF NOT EXISTS t_user_achievement (
    id BIGINT PRIMARY KEY COMMENT '用户成就ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    achievement_id BIGINT NOT NULL COMMENT '成就ID',
    receive_time DATETIME COMMENT '领取时间',
    tenant_id BIGINT DEFAULT 0 COMMENT '租户ID',
    create_time DATETIME COMMENT '创建时间',
    update_time DATETIME COMMENT '更新时间',
    deleted INT DEFAULT 0 COMMENT '逻辑删除',
    version INT DEFAULT 0 COMMENT '乐观锁版本号',
    INDEX idx_user_id (user_id),
    INDEX idx_achievement_id (achievement_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户成就表';

-- ========== 神兽技能系统 ==========
CREATE TABLE IF NOT EXISTS t_beast_skill (
    id BIGINT PRIMARY KEY COMMENT '技能ID',
    beast_id BIGINT NOT NULL COMMENT '神兽ID',
    skill_name VARCHAR(64) NOT NULL COMMENT '技能名称',
    skill_desc VARCHAR(512) COMMENT '技能描述',
    level INT DEFAULT 1 COMMENT '技能等级',
    skill_type VARCHAR(32) COMMENT '技能类型：BUFF/ACTIVE/PASSIVE',
    effect_value INT DEFAULT 0 COMMENT '效果值',
    require_level INT DEFAULT 1 COMMENT '解锁要求等级',
    tenant_id BIGINT DEFAULT 0 COMMENT '租户ID',
    create_time DATETIME COMMENT '创建时间',
    update_time DATETIME COMMENT '更新时间',
    deleted INT DEFAULT 0 COMMENT '逻辑删除',
    version INT DEFAULT 0 COMMENT '乐观锁版本号',
    INDEX idx_beast_id (beast_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='神兽技能表';

-- ========== 学生成长记录 ==========
CREATE TABLE IF NOT EXISTS t_student_growth_log (
    id BIGINT PRIMARY KEY COMMENT '日志ID',
    student_id BIGINT NOT NULL COMMENT '学生ID',
    change_type VARCHAR(32) COMMENT '变化类型：SCORE/GROWTH',
    change_value INT COMMENT '变化值',
    before_value INT COMMENT '变化前值',
    after_value INT COMMENT '变化后值',
    source VARCHAR(128) COMMENT '来源',
    remark VARCHAR(512) COMMENT '备注',
    tenant_id BIGINT DEFAULT 0 COMMENT '租户ID',
    create_time DATETIME COMMENT '创建时间',
    update_time DATETIME COMMENT '更新时间',
    deleted INT DEFAULT 0 COMMENT '逻辑删除',
    version INT DEFAULT 0 COMMENT '乐观锁版本号',
    INDEX idx_student_id (student_id),
    INDEX idx_change_type (change_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学生成长日志表';

-- ========== 班级任务 ==========
CREATE TABLE IF NOT EXISTS t_class_task (
    id BIGINT PRIMARY KEY COMMENT '班级任务ID',
    class_id BIGINT NOT NULL COMMENT '班级ID',
    task_id BIGINT COMMENT '关联任务ID',
    title VARCHAR(128) NOT NULL COMMENT '任务标题',
    description VARCHAR(512) COMMENT '任务描述',
    target_count INT DEFAULT 0 COMMENT '目标完成人数',
    completed_count INT DEFAULT 0 COMMENT '已完成人数',
    status INT DEFAULT 1 COMMENT '状态：0禁用 1进行中 2已完成',
    bonus_exp INT DEFAULT 0 COMMENT '完成奖励经验',
    bonus_score INT DEFAULT 0 COMMENT '完成奖励积分',
    deadline VARCHAR(50) COMMENT '截止时间',
    tenant_id BIGINT DEFAULT 0 COMMENT '租户ID',
    create_time DATETIME COMMENT '创建时间',
    update_time DATETIME COMMENT '更新时间',
    deleted INT DEFAULT 0 COMMENT '逻辑删除',
    version INT DEFAULT 0 COMMENT '乐观锁版本号',
    INDEX idx_class_id (class_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='班级任务表';

-- ========== 初始数据 ==========
INSERT INTO t_user (id, username, password, nickname, user_type, status) VALUES
(1, 'admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '管理员', 'ADMIN', 1);

INSERT INTO t_school (id, school_name, address, status) VALUES
(1, '阳光小学', '北京市朝阳区阳光路100号', 1),
(2, '希望中学', '北京市海淀区希望大街88号', 1);

INSERT INTO t_grade (id, school_id, grade_name) VALUES
(1, 1, '一年级'),
(2, 1, '二年级'),
(3, 1, '三年级'),
(4, 2, '初一'),
(5, 2, '初二'),
(6, 2, '初三');

INSERT INTO t_class (id, school_id, grade_id, class_name) VALUES
(1, 1, 1, '一年级一班'),
(2, 1, 1, '一年级二班'),
(3, 1, 2, '二年级一班'),
(4, 2, 4, '初一一班'),
(5, 2, 4, '初一二班');

INSERT INTO t_task (id, task_name, task_type, difficulty, exp_reward, description, repeat_type, max_count) VALUES
(1, '每天签到', 'DAILY', 1, 10, '每天登录签到获得奖励', 1, 1),
(2, '完成作业', 'DAILY', 2, 20, '认真完成当天作业', 1, 1),
(3, '课堂发言', 'DAILY', 1, 15, '积极参与课堂讨论', 1, 3),
(4, '帮助同学', 'ONCE', 3, 50, '帮助遇到困难的同学', 0, 1),
(5, '每周阅读', 'WEEKLY', 2, 30, '每周阅读一本书', 2, 1);

INSERT INTO t_beast_evolution (id, species, from_stage, to_stage, require_level, require_exp, target_name) VALUES
(1, '麒麟', 1, 2, 10, 100, '幼麒麟'),
(2, '麒麟', 2, 3, 20, 325, '成长麒麟'),
(3, '麒麟', 3, 4, 30, 781, '成年麒麟'),
(4, '麒麟', 4, 5, 40, 1757, '圣兽麒麟'),
(5, '麒麟', 5, 6, 50, 3954, '神兽麒麟');

INSERT INTO t_achievement (id, name, description, condition_type, condition_value, reward_exp, icon) VALUES
(1, '初出茅庐', '完成第一个任务', 'TASK_COUNT', 1, 50, 'achievement_first_task.png'),
(2, '勤学不辍', '累计完成10个任务', 'TASK_COUNT', 10, 200, 'achievement_10_tasks.png'),
(3, '学霸之路', '累计完成50个任务', 'TASK_COUNT', 50, 500, 'achievement_50_tasks.png'),
(4, '阅读先锋', '累计完成5个阅读任务', 'TASK_COUNT', 5, 150, 'achievement_reading.png'),
(5, '团结之星', '帮助同学完成任务', 'TASK_COUNT', 1, 100, 'achievement_help.png'),
(6, '神兽伙伴', '神兽达到10级', 'BEAST_LEVEL', 10, 300, 'achievement_beast_lv10.png'),
(7, '积分达人', '累计获得500积分', 'SCORE', 500, 200, 'achievement_score_500.png');
