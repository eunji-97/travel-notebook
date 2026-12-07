package com.eunji.travelnotebook

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kakao.sdk.user.UserApiClient
import kotlinx.coroutines.launch
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var user by remember { mutableStateOf<AuthenticatedUser?>(null) }
            var loading by remember { mutableStateOf(false) }
            var message by remember { mutableStateOf<String?>(null) }
            val scope = rememberCoroutineScope()

            MaterialTheme {
                if (user != null) {
                    MainScreen(user = user!!)
                } else {
                    LoginScreen(
                        user = user,
                        loading = loading,
                        message = message,
                        onKakaoLogin = {
                            message = null

                            if (BuildConfig.KAKAO_NATIVE_APP_KEY.isBlank()) {
                                message = "local.properties에 kakao.nativeAppKey를 설정해 주세요."
                            } else {
                                loading = true
                                scope.launch {
                                    try {
                                        val token = kakaoAccessToken()
                                        user = Api.service
                                            .loginWithKakao(KakaoLoginRequest(token))
                                            .user
                                    } catch (e: Exception) {
                                        message = e.message ?: "로그인에 실패했어요."
                                    } finally {
                                        loading = false
                                    }
                                }
                            }
                        }
                    )
                }
            }
        }
    }

    private suspend fun kakaoAccessToken(): String = suspendCoroutine { continuation ->
        val callback: (com.kakao.sdk.auth.model.OAuthToken?, Throwable?) -> Unit = { token, error ->
            when {
                error != null -> continuation.resumeWith(Result.failure(error))
                token != null -> continuation.resume(token.accessToken)
                else -> continuation.resumeWith(Result.failure(IllegalStateException("카카오 인증 토큰을 받지 못했습니다.")))
            }
        }
        if (UserApiClient.instance.isKakaoTalkLoginAvailable(this)) {
            UserApiClient.instance.loginWithKakaoTalk(this, callback = callback)
        } else {
            UserApiClient.instance.loginWithKakaoAccount(this, callback = callback)
        }
    }
}
