-- User 테이블 컬럼명 변경
-- 프로필 화면 용어와 일치하도록 컬럼명을 변경합니다

-- Rename columns
ALTER TABLE users RENAME COLUMN full_name TO nickname;
ALTER TABLE users RENAME COLUMN avatar_url TO profile_image_url;
ALTER TABLE users RENAME COLUMN bio TO introduction;

-- Update column comments
COMMENT ON COLUMN users.nickname IS '화면 표시용 닉네임 (사용자가 자유롭게 변경 가능)';
COMMENT ON COLUMN users.profile_image_url IS '프로필 이미지 URL';
COMMENT ON COLUMN users.introduction IS '자기소개';
