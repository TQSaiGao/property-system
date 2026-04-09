package me.tq.property_system.controller

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import me.tq.property_system.dto.AiAdminConfigResponse
import me.tq.property_system.dto.AiPublicConfigResponse
import me.tq.property_system.dto.AppConfigResponse
import me.tq.property_system.dto.SetConfigRequest
import me.tq.property_system.service.AppConfigService
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.*

@Tag(name = "App Config", description = "Application configuration")
@RestController
@RequestMapping("/config")
class AppConfigController(private val configService: AppConfigService) {

    @Operation(summary = "Get app config", description = "Returns public application configuration")
    @GetMapping
    fun getConfig(): ResponseEntity<AppConfigResponse> =
            ResponseEntity.ok(configService.getAppConfig())

    @Operation(summary = "Get AI public config", description = "Returns user-facing AI configuration")
    @GetMapping("/ai")
    fun getAiPublicConfig(): ResponseEntity<AiPublicConfigResponse> =
            ResponseEntity.ok(configService.getAiPublicConfig())

    @Operation(summary = "Get AI admin config", description = "Returns AI runtime configuration (admin only)")
    @GetMapping("/ai/admin")
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    fun getAiAdminConfig(): ResponseEntity<AiAdminConfigResponse> =
            ResponseEntity.ok(configService.getAiAdminConfig())

    @Operation(summary = "Set config value", description = "Update a configuration key (admin only)")
    @PutMapping("/{key}")
    @PreAuthorize("hasRole('ADMIN')")
    fun setConfig(
            @PathVariable key: String,
            @RequestBody request: SetConfigRequest
    ): ResponseEntity<Void> {
        configService.setConfig(key, request.value)
        return ResponseEntity.noContent().build()
    }
}
