package ing.travelnotebook.auth.application.service

import ing.travelnotebook.auth.application.TokenPair
import ing.travelnotebook.auth.application.port.`in`.IssueTokenPairUseCase
import ing.travelnotebook.auth.application.port.`in`.LogoutUseCase
import ing.travelnotebook.auth.application.port.`in`.RefreshTokenUseCase
import ing.travelnotebook.auth.application.port.out.AuthSessionPort
import ing.travelnotebook.auth.application.port.out.TokenProviderPort
import org.springframework.stereotype.Service

@Service
class TokenApplicationService(
    private val tokenProvider: TokenProviderPort,
    private val authSessionPort: AuthSessionPort,
) : IssueTokenPairUseCase, RefreshTokenUseCase, LogoutUseCase {

    override fun issue(userId: Long): TokenPair = issuePair(userId)

    override fun refresh(refreshToken: String): TokenPair {
        require(refreshToken.isNotBlank()) { "리프레시 토큰이 필요합니다." }
        val replacementRefreshToken = tokenProvider.createRefreshToken()
        val session = authSessionPort.rotate(
            tokenProvider.hashRefreshToken(refreshToken),
            tokenProvider.hashRefreshToken(replacementRefreshToken),
            tokenProvider.refreshTokenTtlSeconds(),
        ) ?: throw IllegalArgumentException("유효하지 않거나 만료된 리프레시 토큰입니다.")
        return issuePair(session.userId, session.sessionId, replacementRefreshToken)
    }

    override fun logout(refreshToken: String) {
        if (refreshToken.isBlank()) return
        authSessionPort.revokeByRefreshTokenHash(tokenProvider.hashRefreshToken(refreshToken))
    }

    private fun issuePair(userId: Long): TokenPair =
        issuePair(userId, tokenProvider.createSessionId(), tokenProvider.createRefreshToken())

    private fun issuePair(userId: Long, sessionId: String, refreshToken: String): TokenPair {
        val accessToken = tokenProvider.createAccessToken(userId, sessionId)
        authSessionPort.createSession(
            userId, sessionId, tokenProvider.hashRefreshToken(refreshToken), tokenProvider.refreshTokenTtlSeconds(),
        )
        return TokenPair(
            accessToken = accessToken.value,
            refreshToken = refreshToken,
            expiresInSeconds = accessToken.expiresAt.epochSecond - java.time.Instant.now().epochSecond,
        )
    }

}
