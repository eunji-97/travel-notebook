package ing.travelnotebook

import ing.travelnotebook.auth.KakaoOAuth2UserService
import ing.travelnotebook.auth.OAuth2LoginSuccessHandler
import org.slf4j.LoggerFactory
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.web.authentication.HttpStatusEntryPoint
import org.springframework.security.web.SecurityFilterChain
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter
import org.springframework.http.HttpStatus
import org.springframework.security.web.util.matcher.RequestMatcher

@Configuration
class SecurityConfig(
    private val kakaoOAuth2UserService: KakaoOAuth2UserService,
    private val successHandler: OAuth2LoginSuccessHandler,
    private val appAccessTokenFilter: ing.travelnotebook.auth.AppAccessTokenFilter,
) {
    private val logger = LoggerFactory.getLogger(SecurityConfig::class.java)

    @Bean
    fun filterChain(http: HttpSecurity): SecurityFilterChain {
        http
            .csrf { it.ignoringRequestMatchers("/api/auth/kakao", "/api/auth/refresh", "/api/auth/logout") }
            .authorizeHttpRequests {
                it.requestMatchers(
                    "/api/health", "/api/auth/kakao", "/api/auth/refresh", "/api/auth/logout", "/oauth2/**",
                    "/login/oauth2/**", "/login", "/error"
                ).permitAll()
                    .anyRequest().authenticated()
            }
            .oauth2Login {
                it.userInfoEndpoint { userInfo ->
                    userInfo.userService(kakaoOAuth2UserService)
                }
                it.successHandler(successHandler)
                it.failureHandler { _, response, exception ->
                    logger.error("카카오 로그인 실패", exception)
                    response.status = 401
                    response.contentType = "text/plain;charset=UTF-8"
                    response.writer.write("카카오 로그인에 실패했습니다. 서버 로그에서 원인을 확인하세요.")
                }
            }
            .addFilterBefore(appAccessTokenFilter, UsernamePasswordAuthenticationFilter::class.java)
            .exceptionHandling {
                it.defaultAuthenticationEntryPointFor(
                    HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED),
                    RequestMatcher { request -> request.servletPath.startsWith("/api/") },
                )
            }

        return http.build()
    }
}
