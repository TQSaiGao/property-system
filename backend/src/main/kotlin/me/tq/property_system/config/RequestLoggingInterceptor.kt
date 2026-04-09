package me.tq.property_system.config

import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import org.springframework.web.servlet.HandlerInterceptor

@Component
class RequestLoggingInterceptor : HandlerInterceptor {

    private val logger = LoggerFactory.getLogger(RequestLoggingInterceptor::class.java)

    override fun preHandle(
            request: HttpServletRequest,
            response: HttpServletResponse,
            handler: Any
    ): Boolean {
        val startTime = System.currentTimeMillis()
        request.setAttribute("startTime", startTime)

        if (logger.isDebugEnabled) {
            logger.debug(
                    "Request: {} {} from {}",
                    request.method,
                    request.requestURI,
                    request.remoteAddr
            )
        }

        return true
    }

    override fun afterCompletion(
            request: HttpServletRequest,
            response: HttpServletResponse,
            handler: Any,
            ex: Exception?
    ) {
        val startTime = request.getAttribute("startTime") as? Long ?: return
        val duration = System.currentTimeMillis() - startTime

        if (logger.isDebugEnabled) {
            logger.debug(
                    "Response: {} {} completed with status {} in {}ms",
                    request.method,
                    request.requestURI,
                    response.status,
                    duration
            )
        }

        if (ex != null) {
            logger.error("Request failed with exception", ex)
        }
    }
}
