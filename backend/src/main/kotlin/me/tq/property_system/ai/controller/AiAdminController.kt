package me.tq.property_system.ai.controller

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import me.tq.property_system.ai.service.AiVisionService
import me.tq.property_system.ai.service.EmbeddingService
import me.tq.property_system.service.AnnouncementService
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@Tag(name = "AI Admin", description = "AI 调试与管理接口")
@RestController
@RequestMapping("/admin/ai")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('ADMIN')")
class AiAdminController(
    private val announcementService: AnnouncementService,
    private val embeddingService: EmbeddingService,
    private val aiVisionService: AiVisionService,
) {

    @Operation(
        summary = "Backfill Embeddings",
        description = "对所有公告重新生成 Embedding 向量（异步），返回提交数量"
    )
    @PostMapping("/embeddings/backfill")
    fun backfillEmbeddings(): ResponseEntity<EmbeddingBackfillResponse> {
        val submitted = announcementService.backfillEmbeddings()
        return ResponseEntity.ok(EmbeddingBackfillResponse(submitted = submitted))
    }

    @Operation(
        summary = "Test Embedding",
        description = "对给定文本生成 Embedding 向量，返回维度与前几个值用于调试"
    )
    @PostMapping("/embeddings/test")
    fun testEmbedding(@RequestBody req: EmbeddingTestRequest): ResponseEntity<EmbeddingTestResponse> {
        val vector = embeddingService.embed(req.text)
            ?: return ResponseEntity.ok(EmbeddingTestResponse(success = false, dimensions = 0, preview = emptyList(), error = "Embedding 返回 null，请检查 AI 配置"))
        return ResponseEntity.ok(
            EmbeddingTestResponse(
                success = true,
                dimensions = vector.size,
                preview = vector.take(8),
            )
        )
    }

    @Operation(
        summary = "Test Vision",
        description = "对给定图片 URL 调用视觉模型，返回识别结果用于调试"
    )
    @PostMapping("/vision/test")
    fun testVision(@RequestBody req: VisionTestRequest): ResponseEntity<VisionTestResponse> {
        return try {
            val result = aiVisionService.analyzeImageOrThrow(req.imageUrl)
                ?: return ResponseEntity.ok(VisionTestResponse(success = false, error = "视觉识别返回 null，请检查 AI Vision 配置（是否已启用、model/apiKey 是否正确）"))
            ResponseEntity.ok(
                VisionTestResponse(
                    success = true,
                    category = result.category,
                    priorityHint = result.priorityHint,
                )
            )
        } catch (ex: Exception) {
            ResponseEntity.ok(VisionTestResponse(success = false, error = "${ex.javaClass.simpleName}: ${ex.message}"))
        }
    }
}

data class EmbeddingBackfillResponse(val submitted: Int)

data class EmbeddingTestRequest(val text: String)
data class EmbeddingTestResponse(
    val success: Boolean,
    val dimensions: Int,
    val preview: List<Double>,
    val error: String? = null,
)

data class VisionTestRequest(val imageUrl: String)
data class VisionTestResponse(
    val success: Boolean,
    val category: String? = null,
    val priorityHint: String? = null,
    val error: String? = null,
)
