package com.vibe.space.shared.logging

import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.slf4j.LoggerFactory
import org.slf4j.MDC
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter
import org.springframework.web.util.ContentCachingRequestWrapper
import org.springframework.web.util.ContentCachingResponseWrapper
import java.util.*

/**
 * HTTP 요청/응답 로깅 필터
 */
@Component
class RequestLoggingFilter : OncePerRequestFilter() {

    private val log = LoggerFactory.getLogger(javaClass)

    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        filterChain: FilterChain
    ) {
        val requestId = UUID.randomUUID().toString().substring(0, 8)
        MDC.put("requestId", requestId)

        val wrappedRequest = ContentCachingRequestWrapper(request)
        val wrappedResponse = ContentCachingResponseWrapper(response)

        val startTime = System.currentTimeMillis()

        try {
            // 요청 로깅
            logRequest(wrappedRequest, requestId)

            // 필터 체인 계속 진행
            filterChain.doFilter(wrappedRequest, wrappedResponse)

            // 응답 로깅
            logResponse(wrappedResponse, requestId, System.currentTimeMillis() - startTime)

            wrappedResponse.copyBodyToResponse()
        } catch (ex: Exception) {
            log.error("Error during request processing [requestId: $requestId]", ex)
            throw ex
        } finally {
            MDC.clear()
        }
    }

    private fun logRequest(request: ContentCachingRequestWrapper, requestId: String) {
        val uri = request.requestURI
        val method = request.method
        val queryString = request.queryString?.let { "?$it" } ?: ""

        log.info(">>> [{}] {} {}{}", requestId, method, uri, queryString)

        // Authorization 헤더 확인 (보안을 위해 일부만 표시)
        val authHeader = request.getHeader("Authorization")
        if (authHeader != null) {
            val maskedToken = if (authHeader.length > 20) {
                "${authHeader.substring(0, 20)}...*** (length: ${authHeader.length})"
            } else {
                authHeader
            }
            log.info(">>> [{}] Authorization: {}", requestId, maskedToken)
        } else {
            log.info(">>> [{}] Authorization: NOT PROVIDED", requestId)
        }

        // 헤더 로깅 (필요시)
        if (log.isDebugEnabled) {
            request.headerNames.asIterator().forEach { headerName ->
                log.debug(">>> [{}] Header: {} = {}", requestId, headerName, request.getHeader(headerName))
            }
        }
    }

    private fun logResponse(response: ContentCachingResponseWrapper, requestId: String, duration: Long) {
        val status = response.status

        val logMessage = "<<< [$requestId] Status: $status, Duration: ${duration}ms"

        when {
            status >= 500 -> log.error(logMessage)
            status >= 400 -> log.warn(logMessage)
            else -> log.info(logMessage)
        }

        // 응답 본문 로깅 (필요시, 민감한 정보 주의)
        if (log.isDebugEnabled && response.contentSize > 0) {
            val content = String(response.contentAsByteArray)
            if (content.length <= 1000) { // 큰 응답은 로깅하지 않음
                log.debug("<<< [$requestId] Response: $content")
            }
        }
    }

    override fun shouldNotFilter(request: HttpServletRequest): Boolean {
        // actuator 엔드포인트는 로깅하지 않음
        val path = request.requestURI
        return path.startsWith("/actuator")
    }
}
