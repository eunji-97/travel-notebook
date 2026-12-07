package ing.travelnotebook.auth.adapter.out.redis

import ing.travelnotebook.auth.application.port.out.AuthSession
import ing.travelnotebook.auth.application.port.out.AuthSessionPort
import org.springframework.data.redis.core.StringRedisTemplate
import org.springframework.data.redis.core.script.DefaultRedisScript
import org.springframework.stereotype.Repository

@Repository
class RedisAuthSessionAdapter(
    private val redis: StringRedisTemplate,
) : AuthSessionPort {
    override fun createSession(userId: Long, sessionId: String, refreshTokenHash: String, ttlSeconds: Long) {
        redis.execute(
            CREATE_SESSION,
            listOf(sessionKey(sessionId), refreshKey(refreshTokenHash), userSessionsKey(userId)),
            userId.toString(), refreshTokenHash, ttlSeconds.toString(), sessionId,
        )
    }

    override fun rotate(refreshTokenHash: String, newRefreshTokenHash: String, ttlSeconds: Long): AuthSession? {
        val result = redis.execute(
            ROTATE_SESSION,
            listOf(refreshKey(refreshTokenHash), refreshKey(newRefreshTokenHash)),
            refreshTokenHash, newRefreshTokenHash, ttlSeconds.toString(), SESSION_PREFIX, USER_SESSIONS_PREFIX,
        ) ?: return null
        val (userId, sessionId) = result.split('|', limit = 2).let { parts ->
            if (parts.size != 2) return null
            (parts[0].toLongOrNull() ?: return null) to parts[1]
        }
        return AuthSession(userId, sessionId)
    }

    override fun findUserIdBySessionId(sessionId: String): Long? =
        redis.opsForHash<String, String>().get(sessionKey(sessionId), "userId")?.toLongOrNull()

    override fun revokeByRefreshTokenHash(refreshTokenHash: String): Boolean =
        (redis.execute(REVOKE_SESSION, listOf(refreshKey(refreshTokenHash)), SESSION_PREFIX, USER_SESSIONS_PREFIX) ?: 0L) > 0

    override fun revokeAllForUser(userId: Long) {
        val sessionsKey = userSessionsKey(userId)
        val sessionIds = redis.opsForSet().members(sessionsKey).orEmpty()
        if (sessionIds.isEmpty()) return
        val keysToDelete = mutableListOf(sessionsKey)
        sessionIds.forEach { sessionId ->
            val key = sessionKey(sessionId)
            redis.opsForHash<String, String>().get(key, "refreshHash")?.let { keysToDelete += refreshKey(it) }
            keysToDelete += key
        }
        redis.delete(keysToDelete)
    }

    private fun sessionKey(sessionId: String) = "$SESSION_PREFIX$sessionId"
    private fun refreshKey(hash: String) = "$REFRESH_PREFIX$hash"
    private fun userSessionsKey(userId: Long) = "$USER_SESSIONS_PREFIX$userId"

    companion object {
        private const val SESSION_PREFIX = "travel-notebook:auth:session:"
        private const val REFRESH_PREFIX = "travel-notebook:auth:refresh:"
        private const val USER_SESSIONS_PREFIX = "travel-notebook:auth:user-sessions:"

        private val CREATE_SESSION = DefaultRedisScript(
            """
            redis.call('HSET', KEYS[1], 'userId', ARGV[1], 'refreshHash', ARGV[2])
            redis.call('EXPIRE', KEYS[1], ARGV[3])
            redis.call('SET', KEYS[2], ARGV[4], 'EX', ARGV[3])
            redis.call('SADD', KEYS[3], ARGV[4])
            redis.call('EXPIRE', KEYS[3], ARGV[3])
            return 1
            """.trimIndent(), Long::class.java,
        )

        private val ROTATE_SESSION = DefaultRedisScript(
            """
            local sid = redis.call('GET', KEYS[1])
            if not sid then return nil end
            local sessionKey = ARGV[4] .. sid
            if redis.call('HGET', sessionKey, 'refreshHash') ~= ARGV[1] then return nil end
            local userId = redis.call('HGET', sessionKey, 'userId')
            if not userId then return nil end
            redis.call('DEL', KEYS[1])
            redis.call('SET', KEYS[2], sid, 'EX', ARGV[3])
            redis.call('HSET', sessionKey, 'refreshHash', ARGV[2])
            redis.call('EXPIRE', sessionKey, ARGV[3])
            local userSessionsKey = ARGV[5] .. userId
            redis.call('SADD', userSessionsKey, sid)
            redis.call('EXPIRE', userSessionsKey, ARGV[3])
            return userId .. '|' .. sid
            """.trimIndent(), String::class.java,
        )

        private val REVOKE_SESSION = DefaultRedisScript(
            """
            local sid = redis.call('GET', KEYS[1])
            if not sid then return 0 end
            local sessionKey = ARGV[1] .. sid
            local userId = redis.call('HGET', sessionKey, 'userId')
            redis.call('DEL', KEYS[1], sessionKey)
            if userId then redis.call('SREM', ARGV[2] .. userId, sid) end
            return 1
            """.trimIndent(), Long::class.java,
        )
    }
}
