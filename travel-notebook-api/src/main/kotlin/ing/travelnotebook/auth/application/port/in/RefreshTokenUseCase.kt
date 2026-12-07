package ing.travelnotebook.auth.application.port.`in`

import ing.travelnotebook.auth.application.TokenPair

interface RefreshTokenUseCase {
    fun refresh(refreshToken: String): TokenPair
}
