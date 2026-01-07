package com.vibe.space.shared.config

import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Configuration
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer

@Configuration
class WebConfig(
    @Value("\${file.upload.directory:uploads}")
    private val uploadDirectory: String
) : WebMvcConfigurer {

    override fun addResourceHandlers(registry: ResourceHandlerRegistry) {
        // 업로드된 파일에 접근 가능하도록 리소스 핸들러 추가
        // URL: http://localhost:8081/uploads/** -> file:uploads/**
        registry.addResourceHandler("/uploads/**")
            .addResourceLocations("file:$uploadDirectory/")
    }
}
