package ing.travelnotebook.user.adapter.out.persistence

import ing.travelnotebook.user.application.port.out.UserPersistencePort
import ing.travelnotebook.user.domain.User
import org.springframework.stereotype.Repository

@Repository
class UserPersistenceAdapter(
    private val repository: SpringDataUserRepository,
) : UserPersistencePort {

    override fun findByKakaoUserId(kakaoUserId: String): User? =
        repository.findByKakaoUserId(kakaoUserId)?.toDomain()

    override fun findById(id: Long): User? = repository.findById(id).orElse(null)?.toDomain()

    override fun save(user: User): User = repository.save(user.toEntity()).toDomain()

    private fun UserJpaEntity.toDomain() = User(
        id = requireNotNull(id),
        kakaoUserId = kakaoUserId,
        nickname = nickname,
        avatarUrl = avatarUrl,
        inviteCode = inviteCode,
    )

    private fun User.toEntity() = UserJpaEntity(
        id = id,
        kakaoUserId = kakaoUserId,
        nickname = nickname,
        avatarUrl = avatarUrl,
        inviteCode = inviteCode,
    )
}
