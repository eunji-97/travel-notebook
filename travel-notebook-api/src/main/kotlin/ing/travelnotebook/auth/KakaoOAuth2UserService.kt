package ing.travelnotebook.auth

import ing.travelnotebook.user.application.port.`in`.UpsertKakaoUserUseCase
import ing.travelnotebook.user.domain.KakaoProfile
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest
import org.springframework.security.oauth2.client.userinfo.OAuth2UserService
import org.springframework.security.oauth2.core.user.OAuth2User
import org.springframework.stereotype.Service

@Service
class KakaoOAuth2UserService(
    private val upsertKakaoUser: UpsertKakaoUserUseCase
) : OAuth2UserService<OAuth2UserRequest, OAuth2User> {
    private val delegate = DefaultOAuth2UserService()

    override fun loadUser(userRequest: OAuth2UserRequest): OAuth2User {
        val oauthUser = delegate.loadUser(userRequest)
        val kakaoId = oauthUser.attributes["id"]?.toString()
            ?: error("카카오 사용자 ID가 없습니다")
        val kakaoAccount = oauthUser.attributes["kakao_account"] as? Map<*, *>
        val profile = kakaoAccount?.get("profile") as? Map<*, *>
        val nickname = (profile?.get("nickname") as? String)?.takeIf { it.isNotBlank() }
            ?: "카카오 사용자"
        val avatarUrl = profile?.get("profile_image_url") as? String

        upsertKakaoUser.execute(KakaoProfile(kakaoId, nickname, avatarUrl))

        return oauthUser
    }
}
