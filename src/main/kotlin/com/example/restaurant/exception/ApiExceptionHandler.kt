package com.example.restaurant.exception

import com.example.restaurant.domain.DomainRuleException
import org.springframework.http.HttpStatus
import org.springframework.http.ProblemDetail
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

@RestControllerAdvice
class ApiExceptionHandler {

    @ExceptionHandler(BusinessException::class)
    fun handleBusiness(ex: BusinessException): ProblemDetail =
        ProblemDetail.forStatusAndDetail(ex.kind.toHttpStatus(), ex.detail).also {
            it.title = ex.title
        }

    @ExceptionHandler(DomainRuleException::class)
    fun handleDomainRule(ex: DomainRuleException): ProblemDetail =
        ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.message ?: ex.title).also {
            it.title = ex.title
        }

    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun handleValidation(ex: MethodArgumentNotValidException): ProblemDetail {
        val detail = ex.bindingResult.fieldErrors.joinToString("; ") { "${it.field}: ${it.defaultMessage}" }
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, detail).also {
            it.title = "Validation failed"
        }
    }

    private fun ErrorKind.toHttpStatus(): HttpStatus = when (this) {
        ErrorKind.NOT_FOUND -> HttpStatus.NOT_FOUND
        ErrorKind.CONFLICT -> HttpStatus.CONFLICT
        ErrorKind.BAD_REQUEST -> HttpStatus.BAD_REQUEST
        ErrorKind.UNAUTHORIZED -> HttpStatus.UNAUTHORIZED
        ErrorKind.FORBIDDEN -> HttpStatus.FORBIDDEN
        ErrorKind.UNAVAILABLE -> HttpStatus.SERVICE_UNAVAILABLE
        ErrorKind.BAD_GATEWAY -> HttpStatus.BAD_GATEWAY
    }
}
