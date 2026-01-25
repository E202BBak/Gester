package com.buulgyeonE202.frontend.di

import com.buulgyeonE202.frontend.BuildConfig
import com.buulgyeonE202.frontend.data.api.AuthService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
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

    // 2. Retrofit 객체를 만듭니다. (서버와 통신하는 기계)
    @Provides
    @Singleton
    fun provideRetrofit(baseUrl: String): Retrofit {
        return Retrofit.Builder()
            .baseUrl(baseUrl) // 위에서 가져온 주소 사용
            .addConverterFactory(GsonConverterFactory.create()) // JSON을 코틀린 객체로 변환
            .build()
    }

    // 3. AuthService를 만듭니다. (실제 로그인/회원가입 요청을 날리는 애)
    @Provides
    @Singleton
    fun provideAuthService(retrofit: Retrofit): AuthService {
        return retrofit.create(AuthService::class.java)
    }
}