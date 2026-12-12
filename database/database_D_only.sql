-- 旅游行程规划与协作管理系统：D 负责的五张业务表
-- MySQL 8.0.16+；依赖 C 已创建的 users(user_id) 和 trips(trip_id)
-- 只创建 D 负责的五张表，不创建/覆盖 C 的公共表，不创建 operation_logs。
-- 执行前确认 users、trips 已存在，且主键均为 BIGINT。

CREATE DATABASE IF NOT EXISTS trip_planning
  CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE trip_planning;
SET NAMES utf8mb4;

-- 1. 旅行项目成员表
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

-- 2. 项目邀请表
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

-- 3. 费用记录表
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

-- 4. 费用分摊表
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

-- 5. 行程分享链接表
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

-- 建表后检查：仅列出 D 的五张业务表；公共表仍在同一数据库中。
SELECT TABLE_NAME FROM information_schema.TABLES WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME IN ('trip_members','trip_invites','expenses','expense_shares','share_links') ORDER BY TABLE_NAME;

-- 测试数据须使用 C 已创建的真实测试 user_id、trip_id。
-- 待取得 C 的测试账号和项目 ID 后，再插入成员、邀请、费用、分摊及分享记录。

