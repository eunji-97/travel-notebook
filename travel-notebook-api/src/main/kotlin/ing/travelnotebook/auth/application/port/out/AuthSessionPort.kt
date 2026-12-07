package ing.travelnotebook.auth.application.port.out

interface AuthSessionPort {
    fun createSession(userId: Long, sessionId: String, refreshTokenHash: String, ttlSeconds: Long)
    fun rotate(refreshTokenHash: String, newRefreshTokenHash: String, ttlSeconds: Long): AuthSession?
    fun findUserIdBySessionId(sessionId: String): Long?
    fun revokeByRefreshTokenHash(refreshTokenHash: String): Boolean
    fun revokeAllForUser(userId: Long)
}

data class AuthSession(val userId: Long, val sessionId: String)
