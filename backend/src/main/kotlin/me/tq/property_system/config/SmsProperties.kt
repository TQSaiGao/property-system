package me.tq.property_system.config

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties(prefix = "sms")
data class SmsProperties(
    val provider: String = "console",
    val aliyun: Aliyun = Aliyun(),
) {
    data class Aliyun(
        val accessKeyId: String = "",
        val accessKeySecret: String = "",
        val signName: String = "",
        val templateCode: String = "",
    )
}
