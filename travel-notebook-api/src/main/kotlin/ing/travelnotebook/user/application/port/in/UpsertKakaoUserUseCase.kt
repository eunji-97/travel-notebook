package ing.travelnotebook.user.application.port.`in`

import ing.travelnotebook.user.domain.KakaoProfile
import ing.travelnotebook.user.domain.User

interface UpsertKakaoUserUseCase {
    fun execute(profile: KakaoProfile): User
}
