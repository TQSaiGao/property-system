package me.tq.property_system.repository

import me.tq.property_system.jooq.tables.AppConfig.Companion.APP_CONFIG
import org.jooq.DSLContext
import org.springframework.stereotype.Repository
import java.time.LocalDateTime

@Repository
class AppConfigRepository(private val dsl: DSLContext) {

    fun get(key: String): String? =
        dsl.select(APP_CONFIG.VALUE).from(APP_CONFIG).where(APP_CONFIG.KEY.eq(key)).fetchOne(APP_CONFIG.VALUE)

    fun getAll(): Map<String, String> =
        dsl.select(APP_CONFIG.KEY, APP_CONFIG.VALUE).from(APP_CONFIG).fetch().associate {
            (it.get(APP_CONFIG.KEY) ?: "") to (it.get(APP_CONFIG.VALUE) ?: "")
        }

    fun set(key: String, value: String): Boolean {
        dsl.insertInto(APP_CONFIG)
            .set(APP_CONFIG.KEY, key)
            .set(APP_CONFIG.VALUE, value)
            .set(APP_CONFIG.UPDATED_AT, LocalDateTime.now())
            .onConflict(APP_CONFIG.KEY)
            .doUpdate()
            .set(APP_CONFIG.VALUE, value)
            .set(APP_CONFIG.UPDATED_AT, LocalDateTime.now())
            .execute()
        return true
    }
}
