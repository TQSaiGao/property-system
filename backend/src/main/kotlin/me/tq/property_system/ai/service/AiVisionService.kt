package me.tq.property_system.ai.service

import com.fasterxml.jackson.databind.ObjectMapper
import me.tq.property_system.ai.config.AiRuntimeConfigService
import me.tq.property_system.repository.AppConfigRepository
import me.tq.property_system.service.AppConfigService
import org.slf4j.LoggerFactory
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.stereotype.Service
import org.springframework.web.client.RestClient
import java.net.URI
import java.util.Base64

@Service
class AiVisionService(
    private val appConfigRepository: AppConfigRepository,
    private val runtimeConfigService: AiRuntimeConfigService,
    private val objectMapper: ObjectMapper,
) {
    private val logger = LoggerFactory.getLogger(AiVisionService::class.java)

    data class VisionResult(val category: String, val priorityHint: String)

    /** 如果是本地地址，服务端下载图片并转为 base64 data URL，以便外部 AI 模型能访问。 */
    private fun resolveImageUrl(imageUrl: String): String {
        val uri = URI.create(imageUrl)
        val host = uri.host?.lowercase() ?: return imageUrl
        val isLocal = host == "localhost" || host == "127.0.0.1" || host.startsWith("192.168.") || host.startsWith("10.")
        if (!isLocal) return imageUrl

        val bytes = URI.create(imageUrl).toURL().readBytes()
        val ext = imageUrl.substringAfterLast('.', "").lowercase().take(5)
        val mimeType = when (ext) {
            "jpg", "jpeg" -> "image/jpeg"
            "png" -> "image/png"
            "gif" -> "image/gif"
            "webp" -> "image/webp"
            else -> "image/jpeg"
        }
        return "data:$mimeType;base64,${Base64.getEncoder().encodeToString(bytes)}"
    }

    fun analyzeImage(imageUrl: String): VisionResult? {
        val enabled = appConfigRepository.get(AppConfigService.KEY_AI_VISION_ENABLED)
            ?.trim()?.toBoolean() ?: true
        if (!enabled) return null

        return runCatching {
            doAnalyze(imageUrl)
        }.getOrElse { ex ->
            logger.warn("Vision analysis failed: imageUrl={}, error={}", imageUrl, ex.message)
            null
        }
    }

    /** Test 接口专用：会抛出异常以便调用方返回具体错误给前端。 */
    fun analyzeImageOrThrow(imageUrl: String): VisionResult? {
        val enabled = appConfigRepository.get(AppConfigService.KEY_AI_VISION_ENABLED)
            ?.trim()?.toBoolean() ?: true
        if (!enabled) return null
        return doAnalyze(imageUrl)
    }

    private fun doAnalyze(imageUrl: String): VisionResult? {
        val baseUrl = runtimeConfigService.baseUrl()
        val apiKey = runtimeConfigService.apiKey()
        val model = appConfigRepository.get(AppConfigService.KEY_AI_VISION_MODEL)
            ?.trim().orEmpty().ifBlank { "qwen3-vl-plus" }

        val resolvedUrl = resolveImageUrl(imageUrl)

        val payload = mapOf(
            "model" to model,
            "messages" to listOf(
                mapOf(
                    "role" to "user",
                    "content" to listOf(
                        mapOf("type" to "image_url", "image_url" to mapOf("url" to resolvedUrl)),
                        mapOf("type" to "text", "text" to VISION_PROMPT),
                    ),
                )
            ),
            "temperature" to 0.1,
        )

        val client = RestClient.builder()
            .baseUrl(baseUrl.removeSuffix("/"))
            .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer $apiKey")
            .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
            .build()

        val raw = client.post()
            .uri("/chat/completions")
            .body(payload)
            .retrieve()
            .body(String::class.java)
            ?: return null

        val content = objectMapper.readTree(raw)
            .path("choices").path(0).path("message").path("content").asText("")
            .trim()

        return parseVisionResult(content)
    }

    private fun parseVisionResult(content: String): VisionResult? {
        // Try to extract JSON block from content
        val jsonStr = content
            .let { Regex("""\{[\s\S]*\}""").find(it)?.value ?: it }
        return runCatching {
            val node = objectMapper.readTree(jsonStr)
            val category = node.path("category").asText("其他").trim().ifBlank { "其他" }
            val priority = node.path("priority").asText("NORMAL").trim().uppercase()
                .let { if (it in VALID_PRIORITIES) it else "NORMAL" }
            VisionResult(category = category, priorityHint = priority)
        }.getOrElse {
            // Fallback: content itself as category if it's a short string
            if (content.length <= 20 && content.isNotBlank()) VisionResult(category = content, priorityHint = "NORMAL")
            else null
        }
    }

    companion object {
        private val VALID_PRIORITIES = setOf("LOW", "NORMAL", "HIGH", "URGENT")

        private const val VISION_PROMPT = """请分析这张图片，识别图中显示的设施损坏情况。
以JSON格式返回以下字段，不要其他内容：
{"category":"水电维修|门窗维修|电梯故障|公共设施|其他","priority":"LOW|NORMAL|HIGH|URGENT","description":"简短描述"}
只从给定选项中选择，category和priority都必须是列表中的值。"""
    }
}
