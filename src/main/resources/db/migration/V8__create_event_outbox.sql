-- Phase 5: Outbox Pattern for Reliable Event Publishing
-- 이벤트 발행의 신뢰성을 보장하고 향후 MSA 전환 시 메시지 브로커 통합을 준비합니다.

CREATE TABLE event_outbox (
    id BIGSERIAL PRIMARY KEY,
    aggregate_type VARCHAR(100) NOT NULL,
    aggregate_id VARCHAR(100) NOT NULL,
    event_type VARCHAR(200) NOT NULL,
    event_version VARCHAR(20) NOT NULL DEFAULT '1.0',
    payload TEXT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    published_at TIMESTAMP,
    retry_count INTEGER NOT NULL DEFAULT 0,
    last_error TEXT,
    CONSTRAINT check_retry_count CHECK (retry_count >= 0)
);

-- 미발행 이벤트 조회용 인덱스 (H2 doesn't support partial indexes)
CREATE INDEX idx_event_outbox_published_at ON event_outbox(published_at);

-- 생성 시간 기준 정렬용 인덱스
CREATE INDEX idx_event_outbox_created_at ON event_outbox(created_at);

-- Aggregate 타입 및 ID로 조회용 인덱스
CREATE INDEX idx_event_outbox_aggregate ON event_outbox(aggregate_type, aggregate_id);
