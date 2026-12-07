package ing.travelnotebook.user.adapter.out.kakao

import ing.travelnotebook.user.application.port.out.KakaoProfilePort
import ing.travelnotebook.user.domain.KakaoProfile
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.stereotype.Component
import org.springframework.web.client.RestClient

@Component
class KakaoProfileAdapter : KakaoProfilePort {
    private val kakao = RestClient.create("https://kapi.kakao.com")

    override fun getProfile(accessToken: String): KakaoProfile {
        val attributes = kakao.get()
            .uri("/v2/user/me")
            .header(HttpHeaders.AUTHORIZATION, "Bearer $accessToken")
            .accept(MediaType.APPLICATION_JSON)
            .retrieve()
            .body(Map::class.java)
            ?: error("카카오 사용자 정보를 확인할 수 없습니다.")

        val kakaoId = attributes["id"]?.toString()
            ?: error("카카오 사용자 ID가 없습니다.")
        val account = attributes["kakao_account"] as? Map<*, *>
        val profile = account?.get("profile") as? Map<*, *>
        val nickname = (profile?.get("nickname") as? String)
            ?.takeIf(String::isNotBlank)
            ?: "카카오 사용자"

        return KakaoProfile(
            kakaoUserId = kakaoId,
            nickname = nickname,
            avatarUrl = profile?.get("profile_image_url") as? String,
        )
    }
}
