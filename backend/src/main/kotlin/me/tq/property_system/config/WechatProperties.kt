package me.tq.property_system.config

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties(prefix = "wechat")
data class WechatProperties(
    val appid: String = "",
    val secret: String = "",
    val redirectUri: String = "",
)
