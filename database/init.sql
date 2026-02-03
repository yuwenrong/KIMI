-- 营销活动平台数据库初始化脚本

-- 创建数据库
CREATE DATABASE IF NOT EXISTS marketing_db 
CHARACTER SET utf8mb4 
COLLATE utf8mb4_unicode_ci;

USE marketing_db;

-- 注意：表结构由 JPA 自动创建，以下仅供参考

-- 活动表
-- CREATE TABLE campaigns (
--     id BIGINT PRIMARY KEY AUTO_INCREMENT,
--     name VARCHAR(100) NOT NULL,
--     description VARCHAR(500),
--     type VARCHAR(20) NOT NULL,
--     status VARCHAR(20) DEFAULT 'DRAFT',
--     start_time DATETIME NOT NULL,
--     end_time DATETIME NOT NULL,
--     participation_limit INT DEFAULT 0,
--     total_stock INT DEFAULT -1,
--     used_stock INT DEFAULT 0,
--     created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
--     updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
-- );

-- 规则表
-- CREATE TABLE rules (
--     id BIGINT PRIMARY KEY AUTO_INCREMENT,
--     campaign_id BIGINT NOT NULL,
--     name VARCHAR(50) NOT NULL,
--     type VARCHAR(30) NOT NULL,
--     config TEXT,
--     priority INT DEFAULT 0,
--     enabled BOOLEAN DEFAULT TRUE,
--     FOREIGN KEY (campaign_id) REFERENCES campaigns(id) ON DELETE CASCADE
-- );

-- 用户表
-- CREATE TABLE users (
--     id BIGINT PRIMARY KEY AUTO_INCREMENT,
--     username VARCHAR(50) NOT NULL UNIQUE,
--     nickname VARCHAR(100),
--     user_type VARCHAR(20) DEFAULT 'NORMAL',
--     phone VARCHAR(20),
--     register_time DATETIME,
--     created_at DATETIME DEFAULT CURRENT_TIMESTAMP
-- );

-- 参与记录表
-- CREATE TABLE participations (
--     id BIGINT PRIMARY KEY AUTO_INCREMENT,
--     campaign_id BIGINT NOT NULL,
--     user_id BIGINT NOT NULL,
--     status VARCHAR(20) DEFAULT 'SUCCESS',
--     fail_reason VARCHAR(200),
--     order_amount DECIMAL(10,2),
--     discount_amount DECIMAL(10,2),
--     final_amount DECIMAL(10,2),
--     reward_content TEXT,
--     channel VARCHAR(20),
--     participate_time DATETIME,
--     created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
--     FOREIGN KEY (campaign_id) REFERENCES campaigns(id),
--     FOREIGN KEY (user_id) REFERENCES users(id)
-- );
