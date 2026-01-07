-- Create portfolio_items table
CREATE TABLE portfolio_items (
    id BIGSERIAL PRIMARY KEY,
    creator_id BIGINT NOT NULL,
    title VARCHAR(200) NOT NULL,
    description VARCHAR(2000),
    image_url VARCHAR(500),
    project_url VARCHAR(500),
    display_order INTEGER NOT NULL DEFAULT 0,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_portfolio_items_creator_id ON portfolio_items(creator_id);
CREATE INDEX idx_portfolio_items_active ON portfolio_items(active);
CREATE INDEX idx_portfolio_items_display_order ON portfolio_items(display_order);

COMMENT ON TABLE portfolio_items IS 'Creator portfolio items';
COMMENT ON COLUMN portfolio_items.creator_id IS 'Reference to creators.id';
