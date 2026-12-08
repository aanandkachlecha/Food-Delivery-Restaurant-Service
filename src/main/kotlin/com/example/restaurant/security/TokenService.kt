package com.example.restaurant.security

import com.example.restaurant.config.AppProperties
import org.springframework.stereotype.Service
import java.time.Instant
import java.util.Base64
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

class TokenException(message: String) : RuntimeException(message)

// Token = base64url(subject|role|expiresAt) + "." + HMAC-SHA256 signature, verifiable by any instance from the shared secret alone.
@Service
class TokenService(private val appProperties: AppProperties) {

    private val algorithm = "HmacSHA256"

    fun issue(subject: String, role: String): String {
        val expiresAt = Instant.now().plusSeconds(appProperties.token.ttlSeconds).epochSecond
        val payload = "$subject|$role|$expiresAt"
        val encodedPayload = encode(payload.toByteArray(Charsets.UTF_8))
        return "$encodedPayload.${sign(encodedPayload)}"
    }

    fun parse(token: String): AuthUser {
        val parts = token.split(".")
        if (parts.size != 2) throw TokenException("Malformed token")
        val (encodedPayload, signature) = parts
        if (sign(encodedPayload) != signature) throw TokenException("Bad token signature")

        val fields = String(decode(encodedPayload), Charsets.UTF_8).split("|")
        if (fields.size != 3) throw TokenException("Malformed token payload")
        val (subject, role, expiresAtRaw) = fields
        val expiresAt = expiresAtRaw.toLongOrNull() ?: throw TokenException("Malformed token expiry")
        if (Instant.now().epochSecond > expiresAt) throw TokenException("Token expired")
        return AuthUser(subject, role)
    }

    private fun sign(data: String): String {
        val mac = Mac.getInstance(algorithm)
        mac.init(SecretKeySpec(appProperties.token.secret.toByteArray(Charsets.UTF_8), algorithm))
        return encode(mac.doFinal(data.toByteArray(Charsets.UTF_8)))
    }

    private fun encode(bytes: ByteArray): String = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes)
    private fun decode(value: String): ByteArray = Base64.getUrlDecoder().decode(value)
}
