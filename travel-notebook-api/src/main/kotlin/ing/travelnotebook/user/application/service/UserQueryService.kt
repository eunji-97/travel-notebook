package ing.travelnotebook.user.application.service

import ing.travelnotebook.user.application.port.`in`.GetUserUseCase
import ing.travelnotebook.user.application.port.out.UserPersistencePort
import ing.travelnotebook.user.domain.User
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class UserQueryService(
    private val userPersistencePort: UserPersistencePort,
) : GetUserUseCase {

    @Transactional(readOnly = true)
    override fun getUserByKakaoUserId(kakaoUserId: String): User =
        userPersistencePort.findByKakaoUserId(kakaoUserId)
            ?: throw NoSuchElementException("사용자를 찾을 수 없습니다.")

    @Transactional(readOnly = true)
    override fun getUserById(id: Long): User =
        userPersistencePort.findById(id) ?: throw NoSuchElementException("사용자를 찾을 수 없습니다.")
}
