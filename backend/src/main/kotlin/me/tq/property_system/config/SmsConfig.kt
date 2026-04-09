package me.tq.property_system.config

import me.tq.property_system.service.AliyunSmsProvider
import me.tq.property_system.service.ConsoleSmsProvider
import me.tq.property_system.service.SmsProvider
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
@EnableConfigurationProperties(SmsProperties::class)
class SmsConfig {

    @Bean
    fun smsProvider(props: SmsProperties): SmsProvider = when (props.provider) {
        "aliyun" -> AliyunSmsProvider(props.aliyun)
        else -> ConsoleSmsProvider()
    }
}
