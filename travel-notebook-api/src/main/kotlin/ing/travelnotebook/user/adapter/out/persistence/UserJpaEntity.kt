package ing.travelnotebook.user.adapter.out.persistence

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table

@Entity
@Table(name = "users")
class UserJpaEntity(
    @Column(name = "kakao_user_id", nullable = false, unique = true, length = 64)
    var kakaoUserId: String,

    @Column(nullable = false, length = 100)
    var nickname: String,

    @Column(name = "avatar_url", columnDefinition = "TEXT")
    var avatarUrl: String? = null,

    @Column(name = "invite_code", nullable = false, unique = true, columnDefinition = "char(15)")
    var inviteCode: String,

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
)
