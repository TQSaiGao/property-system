package me.tq.property_system.controller

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import java.time.LocalDateTime
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@Tag(name = "Health Check", description = "System health check interface")
@RestController
@RequestMapping
class HealthController {

    data class HealthStatus(
            val status: String,
            val timestamp: LocalDateTime,
            val application: String,
            val version: String
    )

    @Operation(summary = "Health Check", description = "Check if the system is running normally")
    @GetMapping("/health")
    fun health(): ResponseEntity<HealthStatus> {
        val healthStatus =
                HealthStatus(
                        status = "UP",
                        timestamp = LocalDateTime.now(),
                        application = "Property System",
                        version = "1.0.0"
                )
        return ResponseEntity.ok(healthStatus)
    }

    @Operation(summary = "API Information", description = "Get API basic information")
    @GetMapping
    fun info(): ResponseEntity<Map<String, String>> {
        val info =
                mapOf(
                        "application" to "Property System API",
                        "version" to "1.0.0",
                        "docs" to "/swagger-ui.html"
                )
        return ResponseEntity.ok(info)
    }
}
