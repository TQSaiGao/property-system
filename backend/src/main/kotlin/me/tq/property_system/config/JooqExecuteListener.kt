package me.tq.property_system.config

import org.jooq.ExecuteContext
import org.jooq.ExecuteListener
import org.slf4j.LoggerFactory

class JooqExecuteListener : ExecuteListener {

    private val logger = LoggerFactory.getLogger(JooqExecuteListener::class.java)

    override fun executeStart(ctx: ExecuteContext) {
        logger.debug("Executing SQL: {}", ctx.sql())
    }

    override fun executeEnd(ctx: ExecuteContext) {
        logger.debug("SQL executed successfully")
    }

    override fun exception(ctx: ExecuteContext) {
        logger.error("SQL execution error: {}", ctx.sql(), ctx.exception())
    }
}
