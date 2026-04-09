package me.tq.property_system.service

interface SmsProvider {
    fun sendOtp(phone: String, code: String)
}
