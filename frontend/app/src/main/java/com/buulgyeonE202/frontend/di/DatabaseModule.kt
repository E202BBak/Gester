package com.buulgyeonE202.frontend.di

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.buulgyeonE202.frontend.data.local.AppDatabase
import com.buulgyeonE202.frontend.data.local.GestureDao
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
            "gesture_database"
        )
            .fallbackToDestructiveMigration() // 버전 변경 시 초기화
            .addCallback(object : RoomDatabase.Callback() {
                // 🔥 DB가 처음 생성될 때 딱 한 번 실행되는 함수
                override fun onCreate(db: SupportSQLiteDatabase) {
                    super.onCreate(db)

                    // 더미 데이터 1: 발표 모드 (대표 제스처 설정: 1(true))
                    db.execSQL("""
                    INSERT INTO gesture_presets (name, iconName, description, orderIndex, isFavorite)
                    VALUES ('발표 모드', 'IconHand', 'PT 제어용', 0, 1)
                """.trimIndent())

                    // 더미 데이터 2: 유튜브 제어
                    db.execSQL("""
                    INSERT INTO gesture_presets (name, iconName, description, orderIndex, isFavorite)
                    VALUES ('유튜브 제어', 'IconPlay', '영상 재생/일시정지', 1, 0)
                """.trimIndent())

                    // 더미 데이터 3: 볼륨 조절
                    db.execSQL("""
                    INSERT INTO gesture_presets (name, iconName, description, orderIndex, isFavorite)
                    VALUES ('볼륨 조절', 'IconVolume', '소리 크기 조절', 2, 0)
                """.trimIndent())

                    // 더미 데이터 4: 스크린샷
                    db.execSQL("""
                    INSERT INTO gesture_presets (name, iconName, description, orderIndex, isFavorite)
                    VALUES ('스크린샷', 'IconCamera', '화면 캡쳐', 3, 0)
                """.trimIndent())
                }
            })
            .build()
    }

    @Provides
    fun provideGestureDao(database: AppDatabase): GestureDao {
        return database.gestureDao()
    }
}