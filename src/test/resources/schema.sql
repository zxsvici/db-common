-- 创建测试表
CREATE TABLE IF NOT EXISTS test_users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(100) NOT NULL,
    email VARCHAR(200),
    password VARCHAR(100),
    status INT DEFAULT 1,
    age INT,
    salary DECIMAL(10, 2),
    department_id BIGINT,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted BOOLEAN DEFAULT FALSE
);

-- 创建索引
CREATE INDEX IF NOT EXISTS idx_username ON test_users(username);
CREATE INDEX IF NOT EXISTS idx_status ON test_users(status);
CREATE INDEX IF NOT EXISTS idx_age ON test_users(age);
CREATE INDEX IF NOT EXISTS idx_department ON test_users(department_id);
CREATE INDEX IF NOT EXISTS idx_deleted ON test_users(deleted);
