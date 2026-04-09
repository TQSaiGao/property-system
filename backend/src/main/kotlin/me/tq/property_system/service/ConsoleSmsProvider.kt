package me.tq.property_system.service

import org.slf4j.LoggerFactory

class ConsoleSmsProvider : SmsProvider {

    private val log = LoggerFactory.getLogger(ConsoleSmsProvider::class.java)

    override fun sendOtp(phone: String, code: String) {
        log.info("[SMS-CONSOLE] phone={} code={} (dev mode — not sent via real SMS)", phone, code)
    }
}
