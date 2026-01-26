package com.buulgyeonE202.frontend.data.manager

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TokenManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val prefs = context.getSharedPreferences("auth_prefs", Context.MODE_PRIVATE)

    // 토큰 저장 (로그인 성공 시)
    fun saveTokens(accessToken: String, refreshToken: String) {
        prefs.edit().apply {
            putString("ACCESS_TOKEN", accessToken)
            putString("REFRESH_TOKEN", refreshToken)
            apply()
        }
    }

    // 액세스 토큰 가져오기 (API 요청할 때 사용)
    fun getAccessToken(): String? {
        return prefs.getString("ACCESS_TOKEN", null)
    }

    // 토큰 삭제 (로그아웃 시)
    fun clearTokens() {
        prefs.edit().clear().apply()
    }
}