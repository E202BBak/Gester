package com.buulgyeonE202.frontend.di

import android.content.Context
import android.content.SharedPreferences
import com.buulgyeonE202.frontend.data.api.AuthService
import com.buulgyeonE202.frontend.data.api.GestureService
import com.buulgyeonE202.frontend.data.manager.BluetoothManager
import com.buulgyeonE202.frontend.utils.Constants
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class) // 앱이 켜져있는 동안 계속 사용한다 선언
object AppModule {

    // 4. BluetoothManager (라즈베리파이 통신 매니저) [추가된 부분]
    @Provides
    @Singleton
    fun provideBluetoothManager(): BluetoothManager {
        return BluetoothManager()
    }

    @Provides
    @Singleton
    fun provideSharedPreferences(@ApplicationContext context: Context): SharedPreferences {
        return context.getSharedPreferences("gesture_prefs", Context.MODE_PRIVATE)
    }
}