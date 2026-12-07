package ing.travelnotebook.user.application.port.`in`

import ing.travelnotebook.user.domain.User

interface GetUserUseCase {
    fun getUserByKakaoUserId(kakaoUserId: String): User
    fun getUserById(id: Long): User
}
