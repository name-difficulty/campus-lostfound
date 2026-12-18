CREATE DATABASE IF NOT EXISTS campus_lostfound DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE campus_lostfound;

CREATE TABLE IF NOT EXISTS sys_user (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  username VARCHAR(50) NOT NULL UNIQUE COMMENT '登录账号',
  password VARCHAR(100) NOT NULL COMMENT 'BCrypt加密',
  real_name VARCHAR(50),
  phone VARCHAR(20),
  role VARCHAR(10) NOT NULL DEFAULT 'user' COMMENT 'admin/user',
  status TINYINT NOT NULL DEFAULT 1 COMMENT '1启用 0禁用',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS item_category (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(50) NOT NULL UNIQUE,
  sort INT DEFAULT 0,
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS lost_found_item (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  title VARCHAR(100) NOT NULL,
  type VARCHAR(10) NOT NULL COMMENT 'lost/found',
  category_id BIGINT,
  location VARCHAR(100),
  happen_time DATETIME,
  description TEXT,
  image_url VARCHAR(255),
  user_id BIGINT NOT NULL,
  status VARCHAR(15) NOT NULL DEFAULT 'online' COMMENT 'online/offline/claimed',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (category_id) REFERENCES item_category(id),
  FOREIGN KEY (user_id) REFERENCES sys_user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS claim_apply (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  item_id BIGINT NOT NULL,
  claimant_id BIGINT NOT NULL,
  feature_desc VARCHAR(500) COMMENT '认领凭证描述',
  contact_info VARCHAR(100),
  status VARCHAR(15) NOT NULL DEFAULT 'pending' COMMENT 'pending/querying/approved/rejected',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (item_id) REFERENCES lost_found_item(id),
  FOREIGN KEY (claimant_id) REFERENCES sys_user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS audit_record (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  claim_id BIGINT NOT NULL,
  auditor_id BIGINT NOT NULL,
  result VARCHAR(15) NOT NULL COMMENT 'approved/rejected',
  opinion VARCHAR(500),
  audit_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (claim_id) REFERENCES claim_apply(id),
  FOREIGN KEY (auditor_id) REFERENCES sys_user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS claim_followup (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  claim_id BIGINT NOT NULL,
  auditor_id BIGINT NOT NULL,
  question VARCHAR(500) NOT NULL COMMENT '审核者追问内容',
  reply VARCHAR(500) COMMENT '申请人回复',
  reply_time DATETIME,
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (claim_id) REFERENCES claim_apply(id),
  FOREIGN KEY (auditor_id) REFERENCES sys_user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS message (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  title VARCHAR(100),
  content VARCHAR(500),
  is_read TINYINT DEFAULT 0,
  related_id BIGINT,
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (user_id) REFERENCES sys_user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
