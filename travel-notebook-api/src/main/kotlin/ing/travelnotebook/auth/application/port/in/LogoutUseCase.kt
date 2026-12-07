package ing.travelnotebook.auth.application.port.`in`

interface LogoutUseCase {
    fun logout(refreshToken: String)
}
