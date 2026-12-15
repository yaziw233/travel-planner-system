-- 旅游行程规划与协作管理系统 | MySQL 8.0.16 及以上版本
-- 第一步：创建 trip_planning 和 11 张表。第二步：执行 02-data.sql 导入景点。
-- 本脚本供新库初始化使用。已有表仅跳过，不删除数据，也不改变已有表的字段、索引或约束。
-- 如果之前已创建 C 的测试成员表，请核对 trip_members 的角色、状态约束和成员索引。

CREATE DATABASE IF NOT EXISTS trip_planning
    CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE trip_planning;
SET NAMES utf8mb4;

-- 01. 用户（成员 C）
CREATE TABLE IF NOT EXISTS users (
    user_id BIGINT NOT NULL AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    nickname VARCHAR(50),
    email VARCHAR(254),
    phone VARCHAR(32),
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    system_role VARCHAR(20) NOT NULL DEFAULT 'USER',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (user_id),
    UNIQUE (username),
    UNIQUE (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 02. 旅行项目（成员 C）
CREATE TABLE IF NOT EXISTS trips (
    trip_id BIGINT NOT NULL AUTO_INCREMENT,
    creator_id BIGINT NOT NULL,
    name VARCHAR(100) NOT NULL,
    destination VARCHAR(100) NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    planned_people INT NOT NULL,
    description VARCHAR(500),
    cover_image VARCHAR(500) NULL COMMENT '旅行项目封面图片路径',
    budget DECIMAL(10,2),
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (trip_id),
    FOREIGN KEY (creator_id) REFERENCES users (user_id),
    CHECK (end_date >= start_date),
    CHECK (planned_people > 0),
    CHECK (budget >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 03. 景点（成员 C）
CREATE TABLE IF NOT EXISTS pois (
    poi_id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(150) NOT NULL,
    city VARCHAR(100) NOT NULL,
    category VARCHAR(50) NOT NULL,
    address VARCHAR(255),
    latitude DECIMAL(9,6),
    longitude DECIMAL(9,6),
    intro TEXT,
    suggested_duration INT,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    PRIMARY KEY (poi_id),
    INDEX idx_poi_city_category (city, category)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 04. 景点收藏（成员 C）
CREATE TABLE IF NOT EXISTS favorite_pois (
    user_id BIGINT NOT NULL,
    poi_id BIGINT NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (user_id, poi_id),
    FOREIGN KEY (user_id) REFERENCES users (user_id),
    FOREIGN KEY (poi_id) REFERENCES pois (poi_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 05. 行程活动（成员 C）
CREATE TABLE IF NOT EXISTS itinerary_items (
    item_id BIGINT NOT NULL AUTO_INCREMENT,
    trip_id BIGINT NOT NULL,
    activity_date DATE NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    name VARCHAR(100) NOT NULL,
    activity_type VARCHAR(30),
    poi_id BIGINT,
    location_name VARCHAR(150),
    location_address VARCHAR(255),
    notes VARCHAR(500),
    version INT NOT NULL DEFAULT 0,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (item_id),
    FOREIGN KEY (trip_id) REFERENCES trips (trip_id),
    FOREIGN KEY (poi_id) REFERENCES pois (poi_id),
    INDEX idx_itinerary_trip_date_start (trip_id, activity_date, start_time),
    CHECK (end_time > start_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 06. 操作日志（成员 C）
CREATE TABLE IF NOT EXISTS operation_logs (
    log_id BIGINT NOT NULL AUTO_INCREMENT,
    operator_id BIGINT NOT NULL,
    trip_id BIGINT,
    action_type VARCHAR(30) NOT NULL,
    target_type VARCHAR(30) NOT NULL,
    target_id BIGINT NOT NULL,
    before_data JSON,
    after_data JSON,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (log_id),
    FOREIGN KEY (operator_id) REFERENCES users (user_id),
    FOREIGN KEY (trip_id) REFERENCES trips (trip_id),
    INDEX idx_log_trip_time (trip_id, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 07. 项目成员与行程编辑权限（成员 D）
CREATE TABLE IF NOT EXISTS trip_members (
  member_id BIGINT NOT NULL AUTO_INCREMENT,
  trip_id BIGINT NOT NULL,
  user_id BIGINT NOT NULL,
  role VARCHAR(20) NOT NULL DEFAULT 'MEMBER',
  can_edit_itinerary BOOLEAN NOT NULL DEFAULT FALSE,
  status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
  joined_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (member_id),
  UNIQUE KEY uk_trip_members_trip_user (trip_id, user_id),
  KEY idx_trip_members_user_status (user_id, status),
  CONSTRAINT fk_trip_members_trip_id FOREIGN KEY (trip_id) REFERENCES trips(trip_id),
  CONSTRAINT fk_trip_members_user_id FOREIGN KEY (user_id) REFERENCES users(user_id),
  CONSTRAINT chk_trip_members_role CHECK (role IN ('OWNER', 'MEMBER')),
  CONSTRAINT chk_trip_members_status CHECK (status IN ('ACTIVE', 'REMOVED'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 08. 项目邀请（成员 D）
CREATE TABLE IF NOT EXISTS trip_invites (
  invite_id BIGINT NOT NULL AUTO_INCREMENT,
  trip_id BIGINT NOT NULL,
  creator_id BIGINT NOT NULL,
  token VARCHAR(128) NOT NULL,
  expires_at DATETIME NOT NULL,
  revoked_at DATETIME NULL,
  status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (invite_id),
  UNIQUE KEY uk_trip_invites_token (token),
  KEY idx_trip_invites_trip_status (trip_id, status),
  KEY idx_trip_invites_expires_at (expires_at),
  CONSTRAINT fk_trip_invites_trip_id FOREIGN KEY (trip_id) REFERENCES trips(trip_id),
  CONSTRAINT fk_trip_invites_creator_id FOREIGN KEY (creator_id) REFERENCES users(user_id),
  CONSTRAINT chk_trip_invites_status CHECK (status IN ('ACTIVE', 'REVOKED', 'EXPIRED'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 09. 费用记录（成员 D）
CREATE TABLE IF NOT EXISTS expenses (
  expense_id BIGINT NOT NULL AUTO_INCREMENT,
  trip_id BIGINT NOT NULL,
  recorder_id BIGINT NOT NULL,
  payer_id BIGINT NOT NULL,
  amount DECIMAL(10,2) NOT NULL,
  category VARCHAR(30) NOT NULL,
  expense_date DATE NOT NULL,
  notes VARCHAR(500) NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  deleted_at DATETIME NULL,
  PRIMARY KEY (expense_id),
  KEY idx_expenses_trip_date (trip_id, expense_date),
  KEY idx_expenses_trip_category (trip_id, category),
  KEY idx_expenses_recorder_id (recorder_id),
  KEY idx_expenses_payer_id (payer_id),
  CONSTRAINT fk_expenses_trip_id FOREIGN KEY (trip_id) REFERENCES trips(trip_id),
  CONSTRAINT fk_expenses_recorder_id FOREIGN KEY (recorder_id) REFERENCES users(user_id),
  CONSTRAINT fk_expenses_payer_id FOREIGN KEY (payer_id) REFERENCES users(user_id),
  CONSTRAINT chk_expenses_amount CHECK (amount > 0),
  CONSTRAINT chk_expenses_category CHECK (category IN ('交通', '住宿', '餐饮', '门票', '其他'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 10. 费用分摊（成员 D）
CREATE TABLE IF NOT EXISTS expense_shares (
  share_id BIGINT NOT NULL AUTO_INCREMENT,
  expense_id BIGINT NOT NULL,
  participant_id BIGINT NOT NULL,
  share_amount DECIMAL(10,2) NOT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (share_id),
  UNIQUE KEY uk_expense_shares_expense_participant (expense_id, participant_id),
  KEY idx_expense_shares_participant_id (participant_id),
  CONSTRAINT fk_expense_shares_expense_id FOREIGN KEY (expense_id) REFERENCES expenses(expense_id),
  CONSTRAINT fk_expense_shares_participant_id FOREIGN KEY (participant_id) REFERENCES users(user_id),
  CONSTRAINT chk_expense_shares_amount CHECK (share_amount >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 11. 行程分享链接（成员 D）
CREATE TABLE IF NOT EXISTS share_links (
  link_id BIGINT NOT NULL AUTO_INCREMENT,
  trip_id BIGINT NOT NULL,
  creator_id BIGINT NOT NULL,
  token VARCHAR(128) NOT NULL,
  expires_at DATETIME NOT NULL,
  revoked_at DATETIME NULL,
  status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (link_id),
  UNIQUE KEY uk_share_links_token (token),
  KEY idx_share_links_trip_status (trip_id, status),
  KEY idx_share_links_expires_at (expires_at),
  CONSTRAINT fk_share_links_trip_id FOREIGN KEY (trip_id) REFERENCES trips(trip_id),
  CONSTRAINT fk_share_links_creator_id FOREIGN KEY (creator_id) REFERENCES users(user_id),
  CONSTRAINT chk_share_links_status CHECK (status IN ('ACTIVE', 'REVOKED', 'EXPIRED'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 空库首次初始化后，以下查询应返回 11。
SELECT COUNT(*) AS project_table_count
FROM information_schema.tables
WHERE table_schema = DATABASE() AND table_type = 'BASE TABLE'
  AND table_name IN (
      'users', 'trips', 'pois', 'favorite_pois', 'itinerary_items', 'operation_logs',
      'trip_members', 'trip_invites', 'expenses', 'expense_shares', 'share_links'
  );
