package com.example.restaurant.security

import com.example.restaurant.exception.BusinessException
import com.example.restaurant.exception.ErrorKind
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.web.servlet.HandlerInterceptor

const val AUTH_USER_ATTRIBUTE = "authUser"
private const val BEARER_PREFIX = "Bearer "

class AuthInterceptor(private val tokenService: TokenService) : HandlerInterceptor {

    override fun preHandle(request: HttpServletRequest, response: HttpServletResponse, handler: Any): Boolean {
        if (isPublicGet(request)) {
            return true
        }

        val header = request.getHeader("Authorization")
        if (header == null || !header.startsWith(BEARER_PREFIX)) {
            throw BusinessException(ErrorKind.UNAUTHORIZED, "Unauthorized", "A valid token is required")
        }

        val authUser = try {
            tokenService.parse(header.removePrefix(BEARER_PREFIX).trim())
        } catch (ex: TokenException) {
            throw BusinessException(ErrorKind.UNAUTHORIZED, "Unauthorized", ex.message ?: "Invalid token")
        }

        request.setAttribute(AUTH_USER_ATTRIBUTE, authUser)
        return true
    }

    private fun isPublicGet(request: HttpServletRequest): Boolean =
        request.method == "GET" && request.requestURI.startsWith("/restaurants")
}
