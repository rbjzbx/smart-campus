CREATE DATABASE IF NOT EXISTS smart_campus DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE smart_campus;

-- 用户 & 账号绑定
CREATE TABLE sc_user (
                         id BIGINT PRIMARY KEY AUTO_INCREMENT,
                         user_no VARCHAR(32) NOT NULL COMMENT '学号/工号',
                         role ENUM('STUDENT','TEACHER','ADMIN') NOT NULL DEFAULT 'STUDENT',
                         nickname VARCHAR(64) NOT NULL,
                         avatar VARCHAR(255),
                         college VARCHAR(64),
                         dept VARCHAR(64),
                         phone VARCHAR(20) UNIQUE,
                         password VARCHAR(200) NOT NULL,
                         status TINYINT NOT NULL DEFAULT 1,
                         last_login_at DATETIME,
                         created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                         updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                         UNIQUE KEY uk_userno(user_no)
);

CREATE TABLE sc_user_social (
                                id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                user_id BIGINT NOT NULL,
                                provider ENUM('DINGTALK','FEISHU') NOT NULL,
                                open_id VARCHAR(128) NOT NULL,
                                union_id VARCHAR(128),
                                created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                                UNIQUE KEY uk_provider_openid(provider, open_id),
                                INDEX idx_user(user_id)
);

-- 令牌黑名单（登出所有设备）
CREATE TABLE sc_token_blacklist (
                                    id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                    jti VARCHAR(64) NOT NULL,
                                    expired_at DATETIME NOT NULL,
                                    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                                    UNIQUE KEY uk_jti(jti)
);

-- 会话 & 消息
CREATE TABLE sc_chat_session (
                                 id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                 user_id BIGINT NOT NULL,
                                 title VARCHAR(100) NOT NULL,
                                 pinned TINYINT DEFAULT 0,
                                 archived TINYINT DEFAULT 0,
                                 last_msg_preview VARCHAR(255),
                                 unread INT DEFAULT 0,
                                 updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                                 created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                                 INDEX idx_user_time(user_id, updated_at)
);

CREATE TABLE sc_chat_message (
                                 id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                 session_id BIGINT NOT NULL,
                                 role ENUM('USER','ASSISTANT','SYSTEM') NOT NULL,
                                 msg_type ENUM('TEXT','IMAGE','AUDIO','FILE') NOT NULL,
                                 content MEDIUMTEXT,
                                 extra JSON,
                                 created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                                 INDEX idx_sess_time(session_id, created_at)
);

-- 文件
CREATE TABLE sc_file (
                         id BIGINT PRIMARY KEY AUTO_INCREMENT,
                         user_id BIGINT,
                         file_name VARCHAR(255),
                         file_type VARCHAR(64),
                         size BIGINT,
                         url VARCHAR(255),
                         sha256 CHAR(64),
                         created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                         INDEX idx_user(user_id)
);

-- 校园服务（Mock）
CREATE TABLE sc_timetable (
                              id BIGINT PRIMARY KEY AUTO_INCREMENT,
                              user_id BIGINT NOT NULL,
                              week INT NOT NULL,
                              weekday TINYINT NOT NULL,
                              section VARCHAR(20) NOT NULL,
                              course VARCHAR(64) NOT NULL,
                              teacher VARCHAR(64),
                              room VARCHAR(64)
);

CREATE TABLE sc_grade (
                          id BIGINT PRIMARY KEY AUTO_INCREMENT,
                          user_id BIGINT NOT NULL,
                          term VARCHAR(20) NOT NULL,
                          course VARCHAR(64) NOT NULL,
                          credit DECIMAL(3,1) NOT NULL,
                          score DECIMAL(5,2) NOT NULL
);

CREATE TABLE sc_repair (
                           id BIGINT PRIMARY KEY AUTO_INCREMENT,
                           user_id BIGINT NOT NULL,
                           type ENUM('WATER_POWER','FURNITURE','NETWORK') NOT NULL,
                           dorm VARCHAR(20) NOT NULL,
                           desc_text VARCHAR(255),
                           image_url VARCHAR(255),
                           status ENUM('PENDING','PROCESSING','DONE') DEFAULT 'PENDING',
                           created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                           updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE sc_card (
                         id BIGINT PRIMARY KEY AUTO_INCREMENT,
                         user_id BIGINT NOT NULL,
                         balance DECIMAL(10,2) DEFAULT 0,
                         lost TINYINT DEFAULT 0,
                         updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE sc_card_txn (
                             id BIGINT PRIMARY KEY AUTO_INCREMENT,
                             user_id BIGINT NOT NULL,
                             amount DECIMAL(10,2) NOT NULL,
                             type ENUM('CANTEEN','SUPERMARKET') NOT NULL,
                             created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                             INDEX idx_user_time(user_id, created_at)
);

CREATE TABLE sc_notice (
                           id BIGINT PRIMARY KEY AUTO_INCREMENT,
                           type ENUM('IMPORTANT','COLLEGE','EVENT') NOT NULL,
                           title VARCHAR(100) NOT NULL,
                           content TEXT NOT NULL,
                           created_at DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- RAG（可选）
CREATE TABLE sc_knowledge_doc (
                                  id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                  name VARCHAR(200) NOT NULL,
                                  tags VARCHAR(200),
                                  created_at DATETIME DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE sc_knowledge_chunk (
                                    id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                    doc_id BIGINT NOT NULL,
                                    content TEXT NOT NULL,
                                    vector BLOB,
                                    ord INT
);
CREATE TABLE IF NOT EXISTS sc_rag_doc (
                                          id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                          title VARCHAR(255) NOT NULL,
    tags VARCHAR(255),
    source_url VARCHAR(512)
    );


CREATE TABLE IF NOT EXISTS sc_rag_chunk (
                                            id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                            doc_id BIGINT NOT NULL,
                                            ord INT NOT NULL,
                                            content TEXT NOT NULL,
                                            vector_json MEDIUMTEXT,
                                            INDEX idx_doc (doc_id)
    );
CREATE TABLE IF NOT EXISTS sc_admin_oplog (
                                              id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                              operator VARCHAR(64),
    action VARCHAR(255),
    ip VARCHAR(64),
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP
    );


CREATE TABLE IF NOT EXISTS sc_sys_config (
                                             id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                             cfg_key VARCHAR(128) UNIQUE,
    cfg_val TEXT
    );

-- Mock 数据
INSERT INTO sc_user(user_no,role,nickname,password,phone) VALUES
    ('20250001','STUDENT','小林','$2a$10$2qEo0f0w9G1bXv2m0rS9uO3xj4y1xkQv4bYq1lJXKQOjSYy6v3tq2','13800000001');
INSERT INTO sc_card(user_id,balance,lost) VALUES (1, 128.50, 0);