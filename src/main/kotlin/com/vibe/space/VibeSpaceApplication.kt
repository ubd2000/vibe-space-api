package com.vibe.space

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.modulith.Modulith
import org.springframework.scheduling.annotation.EnableScheduling

@Modulith(
    systemName = "Vibe Space"
)
@EnableScheduling  // Phase 5: Enable scheduled tasks for Outbox event publishing
@SpringBootApplication
class VibeSpaceApplication

fun main(args: Array<String>) {
    runApplication<VibeSpaceApplication>(*args)
}
