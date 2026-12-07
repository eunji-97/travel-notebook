package ing.travelnotebook.auth.application.port.out

import java.time.Instant

data class IssuedAccessToken(val value: String, val expiresAt: Instant)

interface TokenProviderPort {
    fun createAccessToken(userId: Long, sessionId: String): IssuedAccessToken
    fun createRefreshToken(): String
    fun createSessionId(): String
    fun hashRefreshToken(token: String): String
    fun refreshTokenTtlSeconds(): Long
    fun accessClaimsFromToken(token: String): AccessTokenClaims?
}

data class AccessTokenClaims(val userId: Long, val sessionId: String)
