package me.tq.property_system.service

import com.aliyun.dysmsapi20170525.Client
import com.aliyun.dysmsapi20170525.models.SendSmsRequest
import com.aliyun.teaopenapi.models.Config
import me.tq.property_system.config.SmsProperties
import org.slf4j.LoggerFactory

class AliyunSmsProvider(private val props: SmsProperties.Aliyun) : SmsProvider {

    private val log = LoggerFactory.getLogger(AliyunSmsProvider::class.java)

    private val client: Client by lazy {
        val config = Config().apply {
            accessKeyId = props.accessKeyId
            accessKeySecret = props.accessKeySecret
            endpoint = "dysmsapi.aliyuncs.com"
        }
        Client(config)
    }

    override fun sendOtp(phone: String, code: String) {
        val request = SendSmsRequest().apply {
            phoneNumbers = phone
            signName = props.signName
            templateCode = props.templateCode
            templateParam = """{"code":"$code"}"""
        }
        val response = client.sendSms(request)
        if (response.body.code != "OK") {
            log.error("[SMS-ALIYUN] Failed to send OTP: phone={} message={}", phone, response.body.message)
            throw RuntimeException("SMS send failed: ${response.body.message}")
        }
        log.info("[SMS-ALIYUN] OTP sent: phone={} requestId={}", phone, response.body.requestId)
    }
}
