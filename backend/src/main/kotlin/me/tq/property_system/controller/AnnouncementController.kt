package me.tq.property_system.controller

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import me.tq.property_system.dto.AnnouncementResponse
import me.tq.property_system.service.AnnouncementService
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.*
import java.time.LocalDateTime

@Tag(name = "Announcement Management", description = "公告通知管理接口")
@RestController
@RequestMapping("/announcements")
@SecurityRequirement(name = "bearerAuth")
class AnnouncementController(private val announcementService: AnnouncementService) {

    @Operation(summary = "Get All Announcements", description = "支持关键词搜索（keyword）和语义搜索（semantic=true）")
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    fun getAllAnnouncements(
        @RequestParam(required = false) keyword: String?,
        @RequestParam(required = false, defaultValue = "false") semantic: Boolean,
    ): ResponseEntity<List<AnnouncementResponse>> =
        ResponseEntity.ok(
            when {
                !keyword.isNullOrBlank() && semantic -> announcementService.semanticSearchAnnouncements(keyword)
                !keyword.isNullOrBlank() -> announcementService.searchAnnouncements(keyword)
                else -> announcementService.getAllAnnouncements()
            }
        )

    @Operation(summary = "Get Announcement by ID")
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    fun getAnnouncementById(@PathVariable id: Long): ResponseEntity<AnnouncementResponse> =
        ResponseEntity.ok(announcementService.getAnnouncementById(id))

    @Operation(summary = "Create Announcement")
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    fun createAnnouncement(@RequestBody req: CreateAnnouncementRequest): ResponseEntity<AnnouncementResponse> =
        ResponseEntity.ok(announcementService.createAnnouncement(req.title, req.content, req.type ?: "NOTICE", req.publishedAt, req.expiresAt, req.authorId))

    @Operation(summary = "Update Announcement")
    @PatchMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    fun updateAnnouncement(@PathVariable id: Long, @RequestBody req: UpdateAnnouncementRequest): ResponseEntity<AnnouncementResponse> =
        ResponseEntity.ok(announcementService.updateAnnouncement(id, req.title, req.content, req.type, req.publishedAt, req.expiresAt, req.authorId))

    @Operation(summary = "Delete Announcement")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    fun deleteAnnouncement(@PathVariable id: Long): ResponseEntity<Void> {
        announcementService.deleteAnnouncement(id)
        return ResponseEntity.noContent().build()
    }
}

data class CreateAnnouncementRequest(
    val title: String,
    val content: String,
    val type: String? = null,
    val publishedAt: LocalDateTime? = null,
    val expiresAt: LocalDateTime? = null,
    val authorId: Long? = null
)

data class UpdateAnnouncementRequest(
    val title: String? = null,
    val content: String? = null,
    val type: String? = null,
    val publishedAt: LocalDateTime? = null,
    val expiresAt: LocalDateTime? = null,
    val authorId: Long? = null
)
