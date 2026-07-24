-- ============================================================
-- 校园跑腿系统 - 数据库建表脚本
-- 自动删除旧表后重建
-- ============================================================

CREATE DATABASE IF NOT EXISTS nblg_apply DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE nblg_apply;

DROP TABLE IF EXISTS errand_grab_record;
DROP TABLE IF EXISTS errand_runner_profile;
DROP TABLE IF EXISTS errand_task;
DROP TABLE IF EXISTS runner_application;
DROP TABLE IF EXISTS sys_audit_log;
DROP TABLE IF EXISTS sys_admin_relation;
DROP TABLE IF EXISTS sys_user;

-- ----------------------------
-- 1. 统一用户表
-- ----------------------------
CREATE TABLE sys_user (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  account VARCHAR(32) NOT NULL,
  password_hash VARCHAR(100) NOT NULL,
  role VARCHAR(20) NOT NULL COMMENT 'STUDENT | RUNNER | ADMIN | SUPER_ADMIN',
  status TINYINT NOT NULL DEFAULT 1 COMMENT '1=正常 0=禁用',
  gmt_create DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  gmt_modify DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  is_deleted TINYINT NOT NULL DEFAULT 0,
  UNIQUE KEY uk_sys_user_account (account),
  KEY idx_sys_user_role (role),
  KEY idx_sys_user_status (status)
);

-- ----------------------------
-- 2. 管理员关系表
-- ----------------------------
CREATE TABLE sys_admin_relation (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  super_admin_id BIGINT NOT NULL,
  admin_id BIGINT NOT NULL,
  status VARCHAR(20) NOT NULL COMMENT 'ACTIVE | DISABLED',
  gmt_create DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  gmt_modify DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  is_deleted TINYINT NOT NULL DEFAULT 0,
  UNIQUE KEY uk_super_admin_admin (super_admin_id, admin_id),
  KEY idx_admin_relation_admin (admin_id)
);

-- ----------------------------
-- 3. 审计日志表
-- ----------------------------
CREATE TABLE sys_audit_log (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  actor_id BIGINT NOT NULL,
  action VARCHAR(64) NOT NULL,
  target_type VARCHAR(64) NOT NULL,
  target_id BIGINT DEFAULT NULL,
  detail VARCHAR(512) DEFAULT NULL,
  gmt_create DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY idx_audit_actor (actor_id),
  KEY idx_audit_action (action)
);

-- ----------------------------
-- 4. 跑手申请表
-- ----------------------------
CREATE TABLE runner_application (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  apply_status VARCHAR(20) NOT NULL COMMENT 'PENDING | APPROVED | REJECTED',
  apply_reason VARCHAR(255) DEFAULT NULL,
  reviewer_id BIGINT DEFAULT NULL,
  review_time DATETIME DEFAULT NULL,
  review_reason VARCHAR(255) DEFAULT NULL,
  gmt_create DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  gmt_modify DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  is_deleted TINYINT NOT NULL DEFAULT 0,
  KEY idx_runner_application_user_id (user_id),
  KEY idx_runner_application_status (apply_status)
);

-- ----------------------------
-- 5. 任务主表
-- ----------------------------
CREATE TABLE errand_task (
  task_id BIGINT PRIMARY KEY AUTO_INCREMENT,
  title VARCHAR(128) NOT NULL,
  description VARCHAR(1024) DEFAULT NULL,
  pickup_address VARCHAR(255) NOT NULL,
  delivery_address VARCHAR(255) NOT NULL,
  pickup_latitude DECIMAL(10, 6) NOT NULL,
  pickup_longitude DECIMAL(10, 6) NOT NULL,
  delivery_latitude DECIMAL(10, 6) NOT NULL,
  delivery_longitude DECIMAL(10, 6) NOT NULL,
  reward_amount_fen INT NOT NULL COMMENT '奖励金额（分）',
  publisher_id BIGINT NOT NULL,
  assigned_runner_id BIGINT DEFAULT NULL,
  status VARCHAR(32) NOT NULL COMMENT 'NEW | ASSIGNED | COMPLETED | REPUBLISHED | TIMEOUT | CANCELLED',
  accept_timeout_minutes INT NOT NULL,
  grabbed_at DATETIME DEFAULT NULL,
  expect_finish_at DATETIME DEFAULT NULL,
  republish_count INT NOT NULL DEFAULT 0,
  gmt_create DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  gmt_modify DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  is_deleted TINYINT NOT NULL DEFAULT 0,
  KEY idx_task_status_create (status, gmt_create),
  KEY idx_task_runner (assigned_runner_id),
  KEY idx_task_publisher (publisher_id)
);

-- ----------------------------
-- 6. 抢单记录表
-- ----------------------------
CREATE TABLE errand_grab_record (
  record_id BIGINT PRIMARY KEY AUTO_INCREMENT,
  task_id BIGINT NOT NULL,
  runner_id BIGINT NOT NULL,
  status VARCHAR(32) NOT NULL COMMENT 'ASSIGNED | COMPLETED | TIMEOUT',
  grab_at DATETIME NOT NULL,
  timeout_at DATETIME DEFAULT NULL,
  complete_at DATETIME DEFAULT NULL,
  fail_reason VARCHAR(255) DEFAULT NULL,
  gmt_create DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  gmt_modify DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  is_deleted TINYINT NOT NULL DEFAULT 0,
  KEY idx_record_task (task_id),
  KEY idx_record_runner (runner_id)
);

-- ----------------------------
-- 7. 跑手画像表
-- ----------------------------
CREATE TABLE errand_runner_profile (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  runner_id BIGINT NOT NULL,
  last_latitude DECIMAL(10, 6) DEFAULT NULL,
  last_longitude DECIMAL(10, 6) DEFAULT NULL,
  reputation_score INT NOT NULL DEFAULT 60,
  completed_count INT NOT NULL DEFAULT 0,
  timeout_count INT NOT NULL DEFAULT 0,
  gmt_create DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  gmt_modify DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_runner_profile (runner_id)
);
