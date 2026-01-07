-- Create follows table
CREATE TABLE follows (
    id BIGSERIAL PRIMARY KEY,
    follower_id BIGINT NOT NULL,
    creator_id BIGINT NOT NULL,
    followed_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT uk_follow_follower_creator UNIQUE (follower_id, creator_id)
);

CREATE INDEX idx_follows_follower_id ON follows(follower_id);
CREATE INDEX idx_follows_creator_id ON follows(creator_id);

COMMENT ON TABLE follows IS 'User-Creator follow relationships';
COMMENT ON COLUMN follows.follower_id IS 'User who follows (users.id)';
COMMENT ON COLUMN follows.creator_id IS 'Creator being followed (creators.id)';
