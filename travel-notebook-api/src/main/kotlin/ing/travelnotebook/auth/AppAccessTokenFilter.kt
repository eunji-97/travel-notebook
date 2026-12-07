package ing.travelnotebook.auth

import ing.travelnotebook.auth.application.port.out.TokenProviderPort
import ing.travelnotebook.auth.application.port.out.AuthSessionPort
import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter

@Component
class AppAccessTokenFilter(
    private val tokenProvider: TokenProviderPort,
    private val authSessions: AuthSessionPort,
) : OncePerRequestFilter() {
    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        filterChain: FilterChain,
    ) {
        val authorization = request.getHeader("Authorization")
        if (authorization?.startsWith("Bearer ") == true) {
            val claims = tokenProvider.accessClaimsFromToken(authorization.removePrefix("Bearer ").trim())
            if (claims != null && authSessions.findUserIdBySessionId(claims.sessionId) == claims.userId) {
                val authentication = UsernamePasswordAuthenticationToken(
                    AppUserPrincipal(claims.userId, claims.sessionId), null, listOf(SimpleGrantedAuthority("ROLE_USER")),
                )
                SecurityContextHolder.getContext().authentication = authentication
            }
        }
        filterChain.doFilter(request, response)
    }
}
