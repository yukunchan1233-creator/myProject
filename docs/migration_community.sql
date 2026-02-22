-- 커뮤니티 테이블 추가 (기존 DB에 적용)
-- MySQL: mysql -u jsl26 -p jsl26db < docs/migration_community.sql

-- 7. community_post (커뮤니티 게시글)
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
