package ing.travelnotebook.user.application.port.`in`

import ing.travelnotebook.user.domain.User

interface LoginWithKakaoUseCase {
    fun execute(accessToken: String): User
}
