package com.buulgyeonE202.frontend.di

import android.content.Context
import androidx.room.Room
import com.buulgyeonE202.frontend.data.local.AppDatabase
import com.buulgyeonE202.frontend.data.local.dao.MappingDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "gesture_app_database" // DB 파일 이름
        ).build()
    }

    @Provides
    @Singleton
    fun provideMappingDao(database: AppDatabase): MappingDao {
        return database.mappingDao()
    }
}