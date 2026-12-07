package ing.travelnotebook.user.application.service

import ing.travelnotebook.user.application.port.`in`.LoginWithKakaoUseCase
import ing.travelnotebook.user.application.port.`in`.UpsertKakaoUserUseCase
import ing.travelnotebook.user.application.port.out.InviteCodeGeneratorPort
import ing.travelnotebook.user.application.port.out.KakaoProfilePort
import ing.travelnotebook.user.application.port.out.UserPersistencePort
import ing.travelnotebook.user.domain.KakaoProfile
import ing.travelnotebook.user.domain.User
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional
class KakaoLoginApplicationService(
    private val kakaoProfilePort: KakaoProfilePort,
    private val userPersistencePort: UserPersistencePort,
    private val inviteCodeGeneratorPort: InviteCodeGeneratorPort,
) : LoginWithKakaoUseCase, UpsertKakaoUserUseCase {

    override fun execute(accessToken: String): User {
        require(accessToken.isNotBlank()) { "카카오 토큰이 필요합니다." }
        return upsert(kakaoProfilePort.getProfile(accessToken))
    }

    override fun execute(profile: KakaoProfile): User = upsert(profile)

    private fun upsert(profile: KakaoProfile): User {
        val existing = userPersistencePort.findByKakaoUserId(profile.kakaoUserId)
        val user = if (existing == null) {
            User(
                id = null,
                kakaoUserId = profile.kakaoUserId,
                nickname = profile.nickname,
                avatarUrl = profile.avatarUrl,
                inviteCode = inviteCodeGeneratorPort.generate(),
            )
        } else {
            existing.copy(nickname = profile.nickname, avatarUrl = profile.avatarUrl)
        }
        return userPersistencePort.save(user)
    }
}
