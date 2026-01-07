-- ============================================
-- Create event_publication tables for Spring Modulith
-- These tables are used by Spring Modulith's event publication registry
-- to track published events and ensure transactional consistency
-- ============================================

-- Active event publications table
CREATE TABLE event_publication (
    id UUID PRIMARY KEY,
    listener_id VARCHAR(512) NOT NULL,
    event_type VARCHAR(512) NOT NULL,
    serialized_event TEXT NOT NULL,
    publication_date TIMESTAMP NOT NULL,
    completion_date TIMESTAMP
);

-- Index for querying incomplete publications
-- Note: H2 doesn't support partial indexes (WHERE clause), so we create a regular index
CREATE INDEX idx_event_publication_completion_date
    ON event_publication(completion_date);

-- Index for publication date ordering
CREATE INDEX idx_event_publication_publication_date
    ON event_publication(publication_date);

-- Index for event type queries
CREATE INDEX idx_event_publication_event_type
    ON event_publication(event_type);

-- Archived event publications table (for completed events)
CREATE TABLE event_publication_archive (
    id UUID PRIMARY KEY,
    listener_id VARCHAR(512) NOT NULL,
    event_type VARCHAR(512) NOT NULL,
    serialized_event TEXT NOT NULL,
    publication_date TIMESTAMP NOT NULL,
    completion_date TIMESTAMP NOT NULL
);

-- Index for archived events by completion date
CREATE INDEX idx_event_publication_archive_completion_date
    ON event_publication_archive(completion_date);

-- Index for archived events by publication date
CREATE INDEX idx_event_publication_archive_publication_date
    ON event_publication_archive(publication_date);

-- Index for event type queries in archive
CREATE INDEX idx_event_publication_archive_event_type
    ON event_publication_archive(event_type);
