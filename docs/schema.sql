-- =============================================
-- 당일인력채용 사이트 (급구 유사) DB 스키마
-- MySQL
-- =============================================

-- 사용할 DB 생성 (필요시)
-- CREATE DATABASE gubgoo_db DEFAULT CHARACTER SET utf8mb4;
-- USE gubgoo_db;

-- 1. user (회원)
CREATE TABLE IF NOT EXISTS user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    name VARCHAR(50) NOT NULL,
    email VARCHAR(100) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    role_type VARCHAR(20) NOT NULL DEFAULT 'WORKER',
    enabled TINYINT(1) NOT NULL DEFAULT 1,
    workplace_name VARCHAR(100),
    business_number VARCHAR(20),
    address VARCHAR(255),
    address_detail VARCHAR(100),
    bank_name VARCHAR(50),
    account_number VARCHAR(50),
    account_holder VARCHAR(50),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='회원(근로자/채용자/관리자)';

-- 2. user_file (회원 첨부파일)
CREATE TABLE IF NOT EXISTS user_file (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    file_type VARCHAR(20) NOT NULL,
    original_name VARCHAR(255) NOT NULL,
    stored_name VARCHAR(255) NOT NULL,
    file_path VARCHAR(500) NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES user(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='근로자 첨부파일(계약서,이력서)';

-- 3. job_post (채용 공고)
CREATE TABLE IF NOT EXISTS job_post (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    title VARCHAR(200) NOT NULL,
    workplace_name VARCHAR(100) NOT NULL,
    address VARCHAR(255) NOT NULL,
    address_detail VARCHAR(100),
    latitude DECIMAL(10,7),
    longitude DECIMAL(10,7),
    recruit_count INT NOT NULL,
    work_start_date DATE NOT NULL,
    work_end_date DATE NOT NULL,
    work_days VARCHAR(50),
    work_start_time TIME NOT NULL,
    work_end_time TIME NOT NULL,
    break_start_time TIME,
    break_end_time TIME,
    wage_type VARCHAR(10) NOT NULL,
    wage_amount INT NOT NULL,
    posting_start_date DATE NOT NULL,
    posting_end_date DATE NOT NULL,
    work_content TEXT,
    qualification TEXT,
    requirements TEXT,
    precautions TEXT,
    logo_path VARCHAR(500),
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES user(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='채용 공고';

CREATE INDEX idx_job_post_user ON job_post(user_id);
CREATE INDEX idx_job_post_dates ON job_post(work_start_date, work_end_date);
CREATE INDEX idx_job_post_status ON job_post(status);

-- 3-1. job_application (공고 지원)
CREATE TABLE IF NOT EXISTS job_application (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    job_post_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_job_user (job_post_id, user_id),
    FOREIGN KEY (job_post_id) REFERENCES job_post(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES user(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='공고 지원';

CREATE INDEX idx_job_application_job ON job_application(job_post_id);
CREATE INDEX idx_job_application_user ON job_application(user_id);

-- 4. job_task (공고별 해야할일)
CREATE TABLE IF NOT EXISTS job_task (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    job_post_id BIGINT NOT NULL,
    task_order INT NOT NULL,
    task_content VARCHAR(200) NOT NULL,
    FOREIGN KEY (job_post_id) REFERENCES job_post(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='공고별 업무 목록';

-- 5. blog (블로그)
CREATE TABLE IF NOT EXISTS blog (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    title VARCHAR(200) NOT NULL,
    content TEXT NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES user(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='블로그';

CREATE INDEX idx_blog_user ON blog(user_id);

-- 6. comment (댓글)
CREATE TABLE IF NOT EXISTS comment (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    blog_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    content TEXT NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (blog_id) REFERENCES blog(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES user(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='블로그 댓글';

CREATE INDEX idx_comment_blog ON comment(blog_id);

-- 7. community_post (커뮤니티 게시글 - 채용자/구직자 갤러리)
CREATE TABLE IF NOT EXISTS community_post (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    community_type VARCHAR(20) NOT NULL COMMENT 'EMPLOYER=채용자갤, WORKER=구직자갤',
    title VARCHAR(200) NOT NULL,
    content TEXT NOT NULL,
    view_count INT NOT NULL DEFAULT 0,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES user(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='커뮤니티 게시글';

CREATE INDEX idx_community_post_type ON community_post(community_type);
CREATE INDEX idx_community_post_created ON community_post(created_at DESC);

-- 8. community_comment (커뮤니티 댓글)
CREATE TABLE IF NOT EXISTS community_comment (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    community_post_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    content TEXT NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (community_post_id) REFERENCES community_post(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES user(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='커뮤니티 댓글';

CREATE INDEX idx_community_comment_post ON community_comment(community_post_id);
