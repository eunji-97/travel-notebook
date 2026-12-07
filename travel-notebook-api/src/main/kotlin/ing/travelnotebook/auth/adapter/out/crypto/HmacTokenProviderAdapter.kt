package ing.travelnotebook.auth.adapter.out.crypto

import ing.travelnotebook.auth.application.port.out.IssuedAccessToken
import ing.travelnotebook.auth.application.port.out.AccessTokenClaims
import ing.travelnotebook.auth.application.port.out.TokenProviderPort
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import java.security.SecureRandom
import java.time.Instant
import java.util.Base64
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

@Component
class HmacTokenProviderAdapter(
    @Value("\${auth.jwt.secret}") secret: String,
    @Value("\${auth.jwt.access-token-seconds:900}") private val accessTokenSeconds: Long,
    @Value("\${auth.jwt.refresh-token-days:30}") private val refreshTokenDays: Long,
) : TokenProviderPort {
    private val signingKey = secret.toByteArray(StandardCharsets.UTF_8).also {
        require(it.size >= 32) { "AUTH_JWT_SECRET must contain at least 32 UTF-8 bytes." }
    }
    private val random = SecureRandom()
    private val encoder = Base64.getUrlEncoder().withoutPadding()
    private val decoder = Base64.getUrlDecoder()
    private val header = encoder.encodeToString("""{"alg":"HS256","typ":"JWT"}""".toByteArray())

    override fun createAccessToken(userId: Long, sessionId: String): IssuedAccessToken {
        val now = Instant.now()
        val expiresAt = now.plusSeconds(accessTokenSeconds)
        val payload = """{"sub":$userId,"sid":"$sessionId","iat":${now.epochSecond},"exp":${expiresAt.epochSecond},"typ":"access"}"""
        val signingInput = "$header.${encoder.encodeToString(payload.toByteArray(StandardCharsets.UTF_8))}"
        val token = "$signingInput.${encoder.encodeToString(sign(signingInput))}"
        return IssuedAccessToken(token, expiresAt)
    }

    override fun createRefreshToken(): String = ByteArray(48).also(random::nextBytes).let(encoder::encodeToString)

    override fun createSessionId(): String = ByteArray(24).also(random::nextBytes).let(encoder::encodeToString)

    override fun hashRefreshToken(token: String): String =
        MessageDigest.getInstance("SHA-256").digest(token.toByteArray(StandardCharsets.UTF_8))
            .joinToString("") { "%02x".format(it) }

    override fun refreshTokenTtlSeconds(): Long = refreshTokenDays * 86_400

    override fun accessClaimsFromToken(token: String): AccessTokenClaims? {
        return try {
            val parts = token.split('.')
            if (parts.size != 3 || parts[0] != header) return null
            val signingInput = "${parts[0]}.${parts[1]}"
            if (!MessageDigest.isEqual(sign(signingInput), decoder.decode(parts[2]))) return null
            val payload = String(decoder.decode(parts[1]), StandardCharsets.UTF_8)
            val type = Regex("\"typ\":\"([^\"]+)\"").find(payload)?.groupValues?.get(1)
            val subject = Regex("\"sub\":(\\d+)").find(payload)?.groupValues?.get(1)?.toLongOrNull()
            val sessionId = Regex("\"sid\":\"([^\"]+)\"").find(payload)?.groupValues?.get(1)
            val expiresAt = Regex("\"exp\":(\\d+)").find(payload)?.groupValues?.get(1)?.toLongOrNull()
            if (type != "access" || expiresAt == null || expiresAt <= Instant.now().epochSecond || subject == null || sessionId == null) {
                null
            } else AccessTokenClaims(subject, sessionId)
        } catch (_: Exception) {
            null
        }
    }

    private fun sign(value: String): ByteArray {
        val mac = Mac.getInstance("HmacSHA256")
        mac.init(SecretKeySpec(signingKey, "HmacSHA256"))
        return mac.doFinal(value.toByteArray(StandardCharsets.UTF_8))
    }
}
