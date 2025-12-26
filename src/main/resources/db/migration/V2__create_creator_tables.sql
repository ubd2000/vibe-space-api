-- Create creators table
CREATE TABLE creators (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE,
    display_name VARCHAR(200) NOT NULL,
    avatar_url VARCHAR(500),
    description VARCHAR(2000),
    followers INTEGER NOT NULL DEFAULT 0,
    total_sales INTEGER NOT NULL DEFAULT 0,
    rating NUMERIC(3, 2) NOT NULL DEFAULT 0.0,
    total_reviews INTEGER NOT NULL DEFAULT 0,
    verified BOOLEAN NOT NULL DEFAULT FALSE,
    verified_at TIMESTAMP,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_creators_rating CHECK (rating >= 0 AND rating <= 5),
    CONSTRAINT chk_creators_followers CHECK (followers >= 0),
    CONSTRAINT chk_creators_total_sales CHECK (total_sales >= 0)
);

-- Create indexes
CREATE INDEX idx_creators_user_id ON creators(user_id);
CREATE INDEX idx_creators_verified ON creators(verified);
CREATE INDEX idx_creators_rating ON creators(rating);

-- Add comments
COMMENT ON TABLE creators IS 'Creator profiles table';
COMMENT ON COLUMN creators.user_id IS 'Reference to users.id';
COMMENT ON COLUMN creators.verified IS 'Whether the creator is verified';
