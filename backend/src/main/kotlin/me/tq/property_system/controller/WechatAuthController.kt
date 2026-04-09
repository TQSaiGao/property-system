package me.tq.property_system.controller

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import me.tq.property_system.dto.AuthResponse
import me.tq.property_system.service.AuthServiceJooq
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@Tag(name = "Authentication", description = "Authentication related interfaces")
@RestController
@RequestMapping("/auth/wechat")
class WechatAuthController(private val authService: AuthServiceJooq) {

    @Operation(summary = "WeChat OAuth callback", description = "Exchange WeChat code for JWT token")
    @GetMapping("/callback")
    fun wechatCallback(
        @RequestParam code: String
    ): ResponseEntity<AuthResponse> {
        val response = authService.wechatLogin(code)
        return ResponseEntity.ok(response)
    }
}
