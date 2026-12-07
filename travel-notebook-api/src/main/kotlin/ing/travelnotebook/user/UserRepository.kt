package ing.travelnotebook.user.adapter.out.persistence

import org.springframework.data.jpa.repository.JpaRepository

interface SpringDataUserRepository : JpaRepository<UserJpaEntity, Long> {
    fun findByKakaoUserId(kakaoUserId: String): UserJpaEntity?
}
