package com.buulgyeonE202.frontend.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.buulgyeonE202.frontend.data.local.dao.MappingDao
import com.buulgyeonE202.frontend.data.local.dao.MasterDao
import com.buulgyeonE202.frontend.data.local.entity.ActionMasterEntity
import com.buulgyeonE202.frontend.data.local.entity.CurrentMappingEntity
import com.buulgyeonE202.frontend.data.local.entity.GestureMasterEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [CurrentMappingEntity::class, GestureMasterEntity::class, ActionMasterEntity::class],
    version = 3, // 🔥 테이블이 추가되었으니 버전을 올립니다.
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun mappingDao(): MappingDao
    abstract fun masterDao(): MasterDao // 추가

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "gesture_app_database"
                )
                    // 앱 처음 실행 시 데이터 자동 삽입 콜백
                    .addCallback(object : RoomDatabase.Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            CoroutineScope(Dispatchers.IO).launch {
                                fillInitialData(context)
                            }
                        }
                    })
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }

        // 초기 데이터 채워넣기 (이미지 기반)
        private suspend fun fillInitialData(context: Context) {
            val db = getDatabase(context)

            // 1. 제스처 사전 (서버 ID와 맞춰야 함!)
            val gestures = listOf(
                GestureMasterEntity(3, "HAND_RAISE", "손 들기"),
                GestureMasterEntity(4, "SWIPE_LEFT", "왼쪽 스와이프"),
                GestureMasterEntity(5, "SWIPE_RIGHT", "오른쪽 스와이프"),
                GestureMasterEntity(6, "FIST", "주먹 쥐기"),
                GestureMasterEntity(7, "OPEN_PALM", "손바닥 펴기"),
                GestureMasterEntity(8, "DOUBLE_HAND_RAISE", "양손 들기")
                // ... 나머지 제스처 추가
            )
            db.masterDao().insertGestures(gestures)

            // 2. 액션 사전 (HID 키값 매핑)
            val actions = listOf(
                ActionMasterEntity(3, "NEXT_SLIDE", "KEY_RIGHT", "다음 슬라이드"),
                ActionMasterEntity(4, "PREV_SLIDE", "KEY_LEFT", "이전 슬라이드"),
                ActionMasterEntity(5, "START_PRESENTATION", "KEY_F5", "발표 시작"),
                ActionMasterEntity(6, "END_PRESENTATION", "KEY_ESC", "발표 종료"),
                ActionMasterEntity(7, "MUTE_MIC", "KEY_MUTE", "마이크 음소거"),
                ActionMasterEntity(8, "UNMUTE_MIC", "KEY_UNMUTE", "마이크 음소거 해제")
                // ... 나머지 액션 추가
            )
            db.masterDao().insertActions(actions)
        }
    }
}