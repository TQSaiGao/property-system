package me.tq.property_system.common

import com.fasterxml.jackson.annotation.JsonInclude

@JsonInclude(JsonInclude.Include.NON_NULL)
data class ErrorResponse(
        val message: String,
        val errors: List<String>? = null
)
