package me.tq.property_system.ai.prompt

import me.tq.property_system.ai.config.AiPromptConfigService
import org.springframework.stereotype.Component
import java.time.LocalDate

@Component
class PromptManager(
    private val promptConfigService: AiPromptConfigService,
) {

    fun resolve(variables: Map<String, String> = emptyMap()): String {
        val raw = promptConfigService.systemPrompt()

        val finalVariables = variables.toMutableMap()
        finalVariables.putIfAbsent("today", LocalDate.now().toString())

        return finalVariables.entries.fold(raw) { acc, (key, value) ->
            acc.replace("{{${key}}}", value)
        }
    }
}
