package ing.travelnotebook.user.domain

/** 애플리케이션의 사용자 도메인 모델. 영속성 프레임워크에 의존하지 않습니다. */
data class User(
    val id: Long?,
    val kakaoUserId: String,
    val nickname: String,
    val avatarUrl: String?,
    val inviteCode: String,
)

data class KakaoProfile(
    val kakaoUserId: String,
    val nickname: String,
    val avatarUrl: String?,
)
