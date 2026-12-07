package ing.travelnotebook.auth

import ing.travelnotebook.common.ApiPaths
import ing.travelnotebook.auth.application.port.`in`.IssueTokenPairUseCase
import ing.travelnotebook.auth.application.port.`in`.LogoutUseCase
import ing.travelnotebook.auth.application.port.`in`.RefreshTokenUseCase
import ing.travelnotebook.user.application.port.`in`.LoginWithKakaoUseCase
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.client.RestClientResponseException

@RestController
@RequestMapping(ApiPaths.API + "/auth")
class KakaoNativeAuthController(
    private val loginWithKakao: LoginWithKakaoUseCase,
    private val issueTokenPair: IssueTokenPairUseCase,
    private val refreshToken: RefreshTokenUseCase,
    private val logoutToken: LogoutUseCase,
) {
    @PostMapping("/kakao")
    fun login(@RequestBody request: KakaoLoginRequest): ResponseEntity<Any> {
        if (request.accessToken.isBlank()) return ResponseEntity.badRequest().body(mapOf("message" to "카카오 토큰이 필요합니다."))
        val user = try {
            loginWithKakao.execute(request.accessToken)
        } catch (_: RestClientResponseException) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(mapOf("message" to "유효하지 않은 카카오 로그인입니다."))
        } catch (_: IllegalStateException) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(mapOf("message" to "카카오 사용자 정보를 확인할 수 없습니다."))
        }
        val userId = user.id ?: return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(mapOf("message" to "사용자 정보를 저장하지 못했습니다."))
        val tokens = issueTokenPair.issue(userId)
        return ResponseEntity.ok(AuthResponse(
            user = AuthenticatedUser(userId, user.nickname, user.avatarUrl, user.inviteCode),
            accessToken = tokens.accessToken,
            refreshToken = tokens.refreshToken,
            tokenType = "Bearer",
            expiresIn = tokens.expiresInSeconds,
        ))
    }

    @PostMapping("/refresh")
    fun refresh(@RequestBody request: RefreshTokenRequest): ResponseEntity<Any> {
        if (request.refreshToken.isBlank()) {
            return ResponseEntity.badRequest().body(mapOf("message" to "리프레시 토큰이 필요합니다."))
        }
        val tokens = try {
            refreshToken.refresh(request.refreshToken)
        } catch (_: IllegalArgumentException) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(mapOf("message" to "유효하지 않거나 만료된 리프레시 토큰입니다."))
        }
        return ResponseEntity.ok(TokenResponse(
            accessToken = tokens.accessToken,
            refreshToken = tokens.refreshToken,
            tokenType = "Bearer",
            expiresIn = tokens.expiresInSeconds,
        ))
    }

    @PostMapping("/logout")
    fun logout(@RequestBody(required = false) request: RefreshTokenRequest?): ResponseEntity<Void> {
        logoutToken.logout(request?.refreshToken.orEmpty())
        return ResponseEntity.noContent().build()
    }

}

data class KakaoLoginRequest(val accessToken: String)
data class RefreshTokenRequest(val refreshToken: String)
data class AuthResponse(
    val user: AuthenticatedUser,
    val accessToken: String,
    val refreshToken: String,
    val tokenType: String,
    val expiresIn: Long,
)
data class TokenResponse(
    val accessToken: String,
    val refreshToken: String,
    val tokenType: String,
    val expiresIn: Long,
)
data class AuthenticatedUser(val id: Long, val nickname: String, val avatarUrl: String?, val inviteCode: String)
