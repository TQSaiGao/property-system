package me.tq.property_system.ai.config

import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor
import java.util.concurrent.Executor

@Configuration
@EnableConfigurationProperties(AiProperties::class)
class AiConfig {

    @Bean("aiStreamExecutor")
    fun aiStreamExecutor(): Executor {
        val executor = ThreadPoolTaskExecutor()
        executor.corePoolSize = 4
        executor.maxPoolSize = 16
        executor.setThreadNamePrefix("ai-stream-")
        executor.initialize()
        return executor
    }
}
