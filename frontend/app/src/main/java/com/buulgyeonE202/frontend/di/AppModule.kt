package com.buulgyeonE202.frontend.di

import com.buulgyeonE202.frontend.data.api.AuthService
import com.buulgyeonE202.frontend.data.manager.BluetoothManager
import com.buulgyeonE202.frontend.utils.Constants
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class) // 앱이 켜져있는 동안 계속 사용한다 선언
object AppModule {

    // 1. 서버 주소 설정
    @Provides
    @Singleton
    fun provideBaseUrl() = Constants.BASE_URL

    // 2. Retrofit (통신 기계)
    @Provides
    @Singleton
    fun provideRetrofit(baseUrl: String): Retrofit {
        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .addConverterFactory(GsonConverterFactory.create()) // JSON을 코틀린 객체로 변환
            .build()
    }

    // 3. AuthService (로그인/회원가입 API)
    @Provides
    @Singleton
    fun provideAuthService(retrofit: Retrofit): AuthService {
        return retrofit.create(AuthService::class.java)
    }

    // 4. BluetoothManager (라즈베리파이 통신 매니저) [추가된 부분]
    @Provides
    @Singleton
    fun provideBluetoothManager(): BluetoothManager {
        return BluetoothManager()
    }
}