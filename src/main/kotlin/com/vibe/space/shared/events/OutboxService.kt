package com.vibe.space.shared.events

import com.fasterxml.jackson.databind.ObjectMapper
import org.slf4j.LoggerFactory
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.context.ApplicationEventPublisher
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

/**
 * Phase 5: Outbox Service
 * Transactional Outbox 패턴을 구현하여 이벤트 발행의 신뢰성을 보장합니다.
 *
 * 작동 방식:
 * 1. 이벤트를 즉시 발행하지 않고 Outbox 테이블에 저장
 * 2. 별도의 스케줄러가 주기적으로 미발행 이벤트를 처리
 * 3. 실패 시 재시도 메커니즘 제공
 *
 * Note: Enabled only in non-test profiles
 */
@Service
@ConditionalOnProperty(value = ["outbox.enabled"], havingValue = "true", matchIfMissing = false)
@Transactional(readOnly = true)
class OutboxService(
    private val outboxEventRepository: OutboxEventRepository,
    private val eventPublisher: ApplicationEventPublisher,
    private val objectMapper: ObjectMapper
) {
    private val logger = LoggerFactory.getLogger(OutboxService::class.java)

    companion object {
        private const val MAX_RETRIES = 5
    }

    /**
     * 이벤트를 Outbox에 저장
     */
    @Transactional
    fun saveEvent(
        aggregateType: String,
        aggregateId: String,
        event: Any,
        eventVersion: String = "1.0"
    ): OutboxEvent {
        val eventType = event::class.java.name
        val payload = objectMapper.writeValueAsString(event)

        val outboxEvent = OutboxEvent(
            aggregateType = aggregateType,
            aggregateId = aggregateId,
            eventType = eventType,
            eventVersion = eventVersion,
            payload = payload
        )

        val saved = outboxEventRepository.save(outboxEvent)
        logger.debug("Saved event to outbox: $eventType for $aggregateType:$aggregateId")

        return saved
    }

    /**
     * 미발행 이벤트를 주기적으로 발행
     * 매 10초마다 실행 (프로덕션에서는 조정 필요)
     */
    @Scheduled(fixedDelay = 10000, initialDelay = 5000)
    @Transactional
    fun publishPendingEvents() {
        val pendingEvents = outboxEventRepository.findUnpublishedEventsWithinRetryLimit(MAX_RETRIES)

        if (pendingEvents.isEmpty()) {
            return
        }

        logger.info("Found ${pendingEvents.size} pending events to publish")

        pendingEvents.forEach { outboxEvent ->
            try {
                // 이벤트 역직렬화 및 발행
                val eventClass = Class.forName(outboxEvent.eventType)
                val event = objectMapper.readValue(outboxEvent.payload, eventClass)

                eventPublisher.publishEvent(event)

                // 발행 성공 표시
                outboxEvent.markAsPublished()
                outboxEventRepository.save(outboxEvent)

                logger.debug("Successfully published event: ${outboxEvent.eventType}")
            } catch (e: Exception) {
                // 실패 기록
                outboxEvent.recordFailure(e.message ?: "Unknown error")
                outboxEventRepository.save(outboxEvent)

                logger.error("Failed to publish event ${outboxEvent.id}: ${e.message}", e)
            }
        }
    }

    /**
     * 발행된 오래된 이벤트 정리 (선택적)
     * 매일 새벽 3시에 실행
     */
    @Scheduled(cron = "0 0 3 * * *")
    @Transactional
    fun cleanupOldPublishedEvents() {
        val cutoffDate = java.time.LocalDateTime.now().minusDays(30)
        val oldEvents = outboxEventRepository.findByPublishedAtBefore(cutoffDate)

        if (oldEvents.isNotEmpty()) {
            outboxEventRepository.deleteAll(oldEvents)
            logger.info("Cleaned up ${oldEvents.size} old published events")
        }
    }

    /**
     * 미발행 이벤트 조회 (모니터링용)
     */
    fun getPendingEventsCount(): Long {
        return outboxEventRepository.findUnpublishedEvents().size.toLong()
    }
}
