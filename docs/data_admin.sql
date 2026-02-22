-- =============================================
-- 관리자 계정 추가 (초기 1회 실행)
-- 비밀번호: 1234 (BCrypt 암호화)
-- =============================================

USE jsl26db;

INSERT INTO user (username, password, name, email, phone, role_type, enabled) 
VALUES (
    'admin',
    '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy',
    '관리자',
    'admin@test.com',
    '010-0000-0000',
    'ADMIN',
    1
);

-- 이미 admin이 있으면 에러. 중복 시 삭제 후 재실행:
-- DELETE FROM user WHERE username = 'admin';
