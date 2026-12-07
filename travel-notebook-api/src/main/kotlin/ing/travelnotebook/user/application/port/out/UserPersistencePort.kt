package ing.travelnotebook.user.application.port.out

import ing.travelnotebook.user.domain.User

interface UserPersistencePort {
    fun findByKakaoUserId(kakaoUserId: String): User?
    fun findById(id: Long): User?
    fun save(user: User): User
}
