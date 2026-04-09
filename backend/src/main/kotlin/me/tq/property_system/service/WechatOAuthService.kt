package me.tq.property_system.service

import me.tq.property_system.config.WechatProperties
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.web.client.RestTemplate
import org.springframework.web.util.UriComponentsBuilder

data class WechatTokenResponse(
    val access_token: String?,
    val openid: String?,
    val errcode: Int? = null,
    val errmsg: String? = null
)

@Service
class WechatOAuthService(private val props: WechatProperties) {

    private val log = LoggerFactory.getLogger(WechatOAuthService::class.java)
    private val restTemplate = RestTemplate()

    /** 用 code 换取 access_token + openid */
    fun getTokenByCode(code: String): WechatTokenResponse {
        val url = UriComponentsBuilder
            .fromUriString("https://api.weixin.qq.com/sns/oauth2/access_token")
            .queryParam("appid", props.appid)
            .queryParam("secret", props.secret)
            .queryParam("code", code)
            .queryParam("grant_type", "authorization_code")
            .toUriString()

        val response = restTemplate.getForObject(url, WechatTokenResponse::class.java)
            ?: throw RuntimeException("WeChat API returned null")

        if (response.errcode != null && response.errcode != 0) {
            log.error("[WECHAT] Token exchange failed: code={} errmsg={}", response.errcode, response.errmsg)
            throw RuntimeException("WeChat OAuth failed: ${response.errmsg}")
        }

        return response
    }

    /** 构造微信授权跳转 URL */
    fun buildAuthUrl(state: String = ""): String =
        "https://open.weixin.qq.com/connect/oauth2/authorize" +
            "?appid=${props.appid}" +
            "&redirect_uri=${props.redirectUri}" +
            "&response_type=code" +
            "&scope=snsapi_userinfo" +
            "&state=$state" +
            "#wechat_redirect"
}
