package me.tq.property_system.exception

import me.tq.property_system.common.ErrorResponse
import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.authentication.BadCredentialsException
import org.springframework.security.core.AuthenticationException
import org.springframework.validation.FieldError
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

@RestControllerAdvice
class GlobalExceptionHandler {

    private val logger = LoggerFactory.getLogger(GlobalExceptionHandler::class.java)

    @ExceptionHandler(ResourceNotFoundException::class)
    fun handleResourceNotFound(
            ex: ResourceNotFoundException
    ): ResponseEntity<ErrorResponse> {
        logger.error("Resource not found: {}", ex.message)
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ErrorResponse(ex.message ?: "Resource not found"))
    }

    @ExceptionHandler(BadRequestException::class)
    fun handleBadRequest(ex: BadRequestException): ResponseEntity<ErrorResponse> {
        logger.error("Bad request: {}", ex.message)
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ErrorResponse(ex.message ?: "Request parameter error"))
    }

    @ExceptionHandler(UnauthorizedException::class)
    fun handleUnauthorized(ex: UnauthorizedException): ResponseEntity<ErrorResponse> {
        logger.error("Unauthorized: {}", ex.message)
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(ErrorResponse(ex.message ?: "Unauthorized"))
    }

    @ExceptionHandler(ForbiddenException::class)
    fun handleForbidden(ex: ForbiddenException): ResponseEntity<ErrorResponse> {
        logger.error("Forbidden: {}", ex.message)
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(ErrorResponse(ex.message ?: "Forbidden"))
    }

    @ExceptionHandler(ConflictException::class)
    fun handleConflict(ex: ConflictException): ResponseEntity<ErrorResponse> {
        logger.error("Conflict: {}", ex.message)
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(ErrorResponse(ex.message ?: "Resource conflict"))
    }

    @ExceptionHandler(BadCredentialsException::class)
    fun handleBadCredentials(ex: BadCredentialsException): ResponseEntity<ErrorResponse> {
        logger.error("Bad credentials: {}", ex.message)
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(ErrorResponse("Username or password error"))
    }

    @ExceptionHandler(AuthenticationException::class)
    fun handleAuthentication(ex: AuthenticationException): ResponseEntity<ErrorResponse> {
        logger.error("Authentication error: {}", ex.message)
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(ErrorResponse(ex.message ?: "Authentication failed"))
    }

    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun handleValidation(
            ex: MethodArgumentNotValidException
    ): ResponseEntity<ErrorResponse> {
        val errors =
                ex.bindingResult.allErrors.map { error ->
                    val fieldName = (error as? FieldError)?.field ?: "unknown"
                    val errorMessage = error.defaultMessage ?: "Validation failed"
                    "$fieldName: $errorMessage"
                }
        logger.error("Validation error: {}", errors)
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ErrorResponse("Validation failed", errors))
    }

    @ExceptionHandler(Exception::class)
    fun handleGeneral(ex: Exception): ResponseEntity<ErrorResponse> {
        logger.error("Internal server error", ex)
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ErrorResponse("Internal server error"))
    }
}
