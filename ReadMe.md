-- Admin@123
INSERT INTO users (user_code,username,email,password_hash,full_name,role,status,created_by,created_by_code,created_at)
VALUES ('ET-POWERUSER-2025-1','poweradmin','poweradmin@edutarget.com','$2a$10$7n4pvkAKekoHMm9ebTFIYeNojeU845fFAUu78OfuU0V8pzzGNmOfu',
'System Power Admin','POWERUSER','ACTIVE',NULL,NULL,NOW());


CREATE TABLE IF NOT EXISTS audit_log (
id BIGINT AUTO_INCREMENT PRIMARY KEY,
actor_user_id BIGINT NULL,
actor_user_code VARCHAR(100) NULL,
action VARCHAR(50) NOT NULL,
entity_name VARCHAR(100),
entity_id BIGINT,
entity_code VARCHAR(100),
payload_before JSON NULL,
payload_after JSON NULL,
ip_address VARCHAR(100),
created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE seq_generator (
seq_name VARCHAR(100) NOT NULL PRIMARY KEY,
lastvalue BIGINT NOT NULL
);