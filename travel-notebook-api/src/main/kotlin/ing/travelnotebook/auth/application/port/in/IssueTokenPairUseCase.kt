package ing.travelnotebook.auth.application.port.`in`

import ing.travelnotebook.auth.application.TokenPair

interface IssueTokenPairUseCase {
    fun issue(userId: Long): TokenPair
}
