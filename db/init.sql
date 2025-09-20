-- Schema and triggers derived from sl.md

CREATE DATABASE IF NOT EXISTS lostfound DEFAULT CHARSET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE lostfound;

DROP TABLE IF EXISTS point_records;
DROP TABLE IF EXISTS claims;
DROP TABLE IF EXISTS lost_items;
DROP TABLE IF EXISTS users;

CREATE TABLE users (
  user_id      INT AUTO_INCREMENT PRIMARY KEY COMMENT '用户主键',
  username     VARCHAR(30) NOT NULL UNIQUE COMMENT '登录名',
  password_enc VARCHAR(255) NOT NULL COMMENT 'BCrypt密文',
  student_id   VARCHAR(20) UNIQUE COMMENT '学号/工号',
  mobile       VARCHAR(20) COMMENT '手机号',
  points       INT DEFAULT 0 COMMENT '当前积分',
  created_at   DATETIME DEFAULT CURRENT_TIMESTAMP,
  KEY idx_points (points DESC)
) ENGINE=InnoDB COMMENT='用户表';

CREATE TABLE lost_items (
  item_id      INT AUTO_INCREMENT PRIMARY KEY COMMENT '物品主键',
  name         VARCHAR(100) NOT NULL COMMENT '名称',
  description  TEXT COMMENT '详细描述',
  lost_time    DATETIME COMMENT '丢失时间',
  address      VARCHAR(255) COMMENT '丢失地点',
  status       ENUM('待认领','已认领','已过期') DEFAULT '待认领',
  publisher_id INT NOT NULL COMMENT '发布人',
  created_at   DATETIME DEFAULT CURRENT_TIMESTAMP,
  FULLTEXT KEY ft_name_desc (name,description) WITH PARSER ngram,
  FOREIGN KEY (publisher_id) REFERENCES users(user_id)
) ENGINE=InnoDB COMMENT='失物表';

CREATE TABLE claims (
  claim_id    INT AUTO_INCREMENT PRIMARY KEY,
  item_id     INT NOT NULL,
  claimer_id  INT NOT NULL,
  status      ENUM('待审核','已通过','已拒绝') DEFAULT '待审核',
  created_at  DATETIME DEFAULT CURRENT_TIMESTAMP,
  reviewed_at DATETIME NULL,
  reply       VARCHAR(500),
  FOREIGN KEY (item_id)    REFERENCES lost_items(item_id),
  FOREIGN KEY (claimer_id) REFERENCES users(user_id)
) ENGINE=InnoDB COMMENT='认领记录表';

CREATE TABLE point_records (
  record_id  BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id    INT NOT NULL,
  delta      INT NOT NULL COMMENT '可正可负',
  reason     VARCHAR(100),
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (user_id) REFERENCES users(user_id)
) ENGINE=InnoDB COMMENT='积分流水';

CREATE OR REPLACE VIEW v_rank AS
SELECT user_id, username, points,
       RANK() OVER (ORDER BY points DESC) AS rk
FROM users;

DELIMITER $$
CREATE TRIGGER trg_claim_after_update
AFTER UPDATE ON claims
FOR EACH ROW
BEGIN
  IF NEW.status='已通过' AND OLD.status!='已通过' THEN
     UPDATE lost_items SET status='已认领' WHERE item_id=NEW.item_id;
     UPDATE users SET points=points+5 WHERE user_id=(
         SELECT publisher_id FROM lost_items WHERE item_id=NEW.item_id);
     UPDATE users SET points=points+2 WHERE user_id=NEW.claimer_id;
     INSERT INTO point_records(user_id, delta, reason)
     VALUES ((SELECT publisher_id FROM lost_items WHERE item_id=NEW.item_id), 5, '归还失物');
     INSERT INTO point_records(user_id, delta, reason)
     VALUES (NEW.claimer_id, 2, '认领成功');
  END IF;
END$$
DELIMITER ;


