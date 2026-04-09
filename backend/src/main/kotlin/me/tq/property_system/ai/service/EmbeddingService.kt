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

@Service
class EmbeddingService(
    private val appConfigRepository: AppConfigRepository,
    private val runtimeConfigService: AiRuntimeConfigService,
    private val objectMapper: ObjectMapper,
) {
    private val logger = LoggerFactory.getLogger(EmbeddingService::class.java)

    /** Returns the embedding vector for [text], or null if AI is not configured or call fails. */
    fun embed(text: String): List<Double>? {
        return runCatching {
            val baseUrl = runtimeConfigService.baseUrl()
            val apiKey = runtimeConfigService.apiKey()
            val model = appConfigRepository.get(AppConfigService.KEY_AI_EMBEDDING_MODEL)
                ?.trim().orEmpty().ifBlank { "text-embedding-v4" }

            val payload = mapOf("model" to model, "input" to text)

            val client = RestClient.builder()
                .baseUrl(baseUrl.removeSuffix("/"))
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer $apiKey")
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .build()

            val raw = client.post()
                .uri("/embeddings")
                .body(payload)
                .retrieve()
                .body(String::class.java)
                ?: return null

            val embeddingNode = objectMapper.readTree(raw)
                .path("data").path(0).path("embedding")

            if (!embeddingNode.isArray) return null
            embeddingNode.map { it.asDouble() }
        }.getOrElse { ex ->
            logger.warn("Embedding failed: text_len={}, error={}", text.length, ex.message)
            null
        }
    }
}
