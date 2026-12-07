package ing.travelnotebook.user.application.port.out

import ing.travelnotebook.user.domain.KakaoProfile

interface KakaoProfilePort {
    fun getProfile(accessToken: String): KakaoProfile
}
