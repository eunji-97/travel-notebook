package ing.travelnotebook.user

import ing.travelnotebook.common.ApiPaths
import ing.travelnotebook.auth.AppUserPrincipal
import ing.travelnotebook.user.application.port.`in`.GetUserUseCase
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.core.Authentication
import org.springframework.security.oauth2.core.user.OAuth2User
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping(ApiPaths.API + "/users")
class UserController(
    private val getUser: GetUserUseCase,
) {
    @GetMapping("/me")
    fun me(authentication: Authentication): ResponseEntity<Any> {
        val user = try {
            when (val principal = authentication.principal) {
                is AppUserPrincipal -> getUser.getUserById(principal.userId)
                is OAuth2User -> {
                    val kakaoUserId = principal.attributes["id"]?.toString()
                        ?: return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                            .body(mapOf("message" to "인증된 사용자 정보를 확인할 수 없습니다."))
                    getUser.getUserByKakaoUserId(kakaoUserId)
                }
                else -> return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(mapOf("message" to "인증된 사용자 정보를 확인할 수 없습니다."))
            }
        } catch (_: NoSuchElementException) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(mapOf("message" to "사용자를 찾을 수 없습니다."))
        }

        val userId = user.id ?: return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(mapOf("message" to "사용자 정보가 올바르지 않습니다."))

        return ResponseEntity.ok(
            UserResponse(
                id = userId,
                nickname = user.nickname,
                avatarUrl = user.avatarUrl,
                inviteCode = user.inviteCode,
            )
        )
    }
}

data class UserResponse(
    val id: Long,
    val nickname: String,
    val avatarUrl: String?,
    val inviteCode: String,
)
