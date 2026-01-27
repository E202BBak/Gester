package com.buulgyeonE202.frontend.di

import com.buulgyeonE202.frontend.BuildConfig
import com.buulgyeonE202.frontend.data.api.AuthService
import com.buulgyeonE202.frontend.data.manager.TokenManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    // 1. local.properties에서 설정한 주소(BASE_URL)를 가져옵니다.
    @Provides
    @Singleton
    fun provideBaseUrl(): String {
        return BuildConfig.BASE_URL
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(tokenManager: TokenManager): OkHttpClient {

        // [1] 로그를 찍어주는 '인터셉터'
        val logging = okhttp3.logging.HttpLoggingInterceptor().apply {
            // Level.BODY로 설정하면 주고받는 모든 데이터(JSON)를 다 보여줍니다.
            level = okhttp3.logging.HttpLoggingInterceptor.Level.BODY
        }

        return OkHttpClient.Builder()
            .addInterceptor(logging)
            .addInterceptor { chain ->

                val request = chain.request()
                val path = request.url.encodedPath

                // 로그인/회원가입 등은 토큰 없이 진행
                if (path.contains("/auth/")) {
                    return@addInterceptor chain.proceed(request)
                }

                val token = tokenManager.getAccessToken()
                val newRequest = request.newBuilder()
                if (token != null) {
                    newRequest.addHeader("Authorization", "Bearer $token")
                }
                chain.proceed(newRequest.build())
            }
            .build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(baseUrl: String, okHttpClient: OkHttpClient): Retrofit { // okHttpClient 주입
        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(okHttpClient) // 이 줄이 핵심입니다!
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    // 3. AuthService를 만듭니다. (실제 로그인/회원가입 요청을 날리는 애)
    @Provides
    @Singleton
    fun provideAuthService(retrofit: Retrofit): AuthService {
        return retrofit.create(AuthService::class.java)
    }
}