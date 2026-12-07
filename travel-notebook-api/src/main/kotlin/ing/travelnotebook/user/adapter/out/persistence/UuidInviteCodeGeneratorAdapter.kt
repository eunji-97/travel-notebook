package ing.travelnotebook.user.adapter.out.persistence

import ing.travelnotebook.user.application.port.out.InviteCodeGeneratorPort
import org.springframework.stereotype.Component
import java.util.Locale
import java.util.UUID

@Component
class UuidInviteCodeGeneratorAdapter : InviteCodeGeneratorPort {
    override fun generate(): String =
        UUID.randomUUID().toString().replace("-", "").take(15).uppercase(Locale.ROOT)
}
