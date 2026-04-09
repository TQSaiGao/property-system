package me.tq.property_system.controller

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.media.Schema
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import me.tq.property_system.exception.BadRequestException
import me.tq.property_system.exception.ResourceNotFoundException
import me.tq.property_system.repository.ImageRepository
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.*
import org.springframework.web.multipart.MultipartFile
import java.nio.file.Files
import java.nio.file.Paths
import java.nio.file.attribute.BasicFileAttributes
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.UUID

@Tag(name = "Upload", description = "文件上传接口")
@RestController
@SecurityRequirement(name = "bearerAuth")
class UploadController(private val imageRepository: ImageRepository) {

    @Value("\${app.upload.base-url:http://localhost:8080/api}")
    private lateinit var baseUrl: String

    companion object {
        private val UPLOAD_DIR = Paths.get("uploads/images")
        private val ALLOWED_TYPES = setOf("image/jpeg", "image/png", "image/gif", "image/webp")
        private const val MAX_SIZE = 5 * 1024 * 1024L
        private val DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss'Z'")
            .withZone(ZoneId.of("UTC"))
    }

    @Operation(summary = "Upload Image (Admin)")
    @ApiResponse(
        responseCode = "200",
        description = "Upload successful",
        content = [Content(
            mediaType = MediaType.APPLICATION_JSON_VALUE,
            schema = Schema(implementation = UploadImageResponse::class)
        )]
    )
    @PostMapping("/admin/upload/image", consumes = [MediaType.MULTIPART_FORM_DATA_VALUE])
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER')")
    fun uploadImageAdmin(
        @Parameter(description = "Image file (JPEG/PNG/GIF/WebP, max 5MB)", required = true)
        @RequestParam("file") file: MultipartFile,
    ): ResponseEntity<UploadImageResponse> = doUpload(file)

    @Operation(summary = "List Uploaded Images (Admin)", description = "获取所有已上传图片列表")
    @GetMapping("/admin/upload/images")
    @PreAuthorize("hasRole('ADMIN')")
    fun listImagesAdmin(): ResponseEntity<List<ImageInfoResponse>> {
        Files.createDirectories(UPLOAD_DIR)
        val images = Files.list(UPLOAD_DIR)
            .filter { Files.isRegularFile(it) }
            .map { path ->
                val attrs = Files.readAttributes(path, BasicFileAttributes::class.java)
                val filename = path.fileName.toString()
                ImageInfoResponse(
                    filename = filename,
                    url = "$baseUrl/uploads/images/$filename",
                    size = attrs.size(),
                    createdAt = DATE_FORMATTER.format(attrs.creationTime().toInstant()),
                )
            }
            .sorted(Comparator.comparing(ImageInfoResponse::createdAt).reversed())
            .toList()
        return ResponseEntity.ok(images)
    }

    @Operation(summary = "Delete Uploaded Image (Admin)", description = "删除指定图片")
    @DeleteMapping("/admin/upload/images/{filename}")
    @PreAuthorize("hasRole('ADMIN')")
    fun deleteImageAdmin(
        @PathVariable filename: String,
    ): ResponseEntity<Void> {
        // Prevent path traversal
        if (filename.contains("..") || filename.contains("/") || filename.contains("\\")) {
            throw BadRequestException("非法文件名")
        }
        val path = UPLOAD_DIR.resolve(filename)
        if (!Files.exists(path)) throw ResourceNotFoundException("图片不存在")
        Files.delete(path)
        return ResponseEntity.noContent().build()
    }

    @Operation(summary = "Upload Repair Image (User)", description = "业主上传报修图片，供 AI 图片识别使用")
    @ApiResponse(
        responseCode = "200",
        description = "Upload successful",
        content = [Content(
            mediaType = MediaType.APPLICATION_JSON_VALUE,
            schema = Schema(implementation = UploadImageResponse::class)
        )]
    )
    @PostMapping("/me/upload/image", consumes = [MediaType.MULTIPART_FORM_DATA_VALUE])
    fun uploadImageUser(
        @Parameter(description = "Image file (JPEG/PNG/GIF/WebP, max 5MB)", required = true)
        @RequestParam("file") file: MultipartFile,
    ): ResponseEntity<UploadImageResponse> = doUpload(file)

    private fun doUpload(file: MultipartFile): ResponseEntity<UploadImageResponse> {
        if (file.isEmpty) throw BadRequestException("文件不能为空")
        if (file.size > MAX_SIZE) throw BadRequestException("文件大小不能超过 5MB")
        val contentType = file.contentType ?: ""
        if (contentType !in ALLOWED_TYPES) throw BadRequestException("只支持 JPEG、PNG、GIF、WebP 格式")

        Files.createDirectories(UPLOAD_DIR)

        val ext = file.originalFilename?.substringAfterLast('.', "jpg")?.lowercase() ?: "jpg"
        val filename = "${UUID.randomUUID()}.$ext"
        file.transferTo(UPLOAD_DIR.resolve(filename))

        val url = "$baseUrl/uploads/images/$filename"
        val id = imageRepository.create(filename, url, file.size, contentType.ifBlank { null })
        return ResponseEntity.ok(UploadImageResponse(id = id, url = url))
    }
}

data class UploadImageResponse(val id: Long, val url: String)

data class ImageInfoResponse(
    val filename: String,
    val url: String,
    val size: Long,
    val createdAt: String,
)
