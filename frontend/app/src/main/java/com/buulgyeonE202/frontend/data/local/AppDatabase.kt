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
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun mappingDao(): MappingDao
    abstract fun masterDao(): MasterDao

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
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }

        // 초기 데이터 채워넣기 (SQL 데이터 기반)
        suspend fun fillInitialData(context: Context) {
            val db = getDatabase(context)

            // 1. 제스처 사전 (SQL gesture_master 테이블 데이터)
            val gestures = listOf(
                GestureMasterEntity(1, "Closed_Fist", "주먹 쥐기"),
                GestureMasterEntity(2, "Curve_Palm", "손바닥 펴기"), // 이미지 데이터 그대로 반영
                GestureMasterEntity(3, "ILoveYou", "사랑해(수화)"),
                GestureMasterEntity(4, "Okay", "오케이"),
                GestureMasterEntity(5, "Pinky_90", "새끼손가락 90도"),
                GestureMasterEntity(6, "Pointing_Up", "검지 올리기"),
                GestureMasterEntity(7, "Victory", "브이"),
                GestureMasterEntity(8, "Victory_90", "브이 90도"),
                GestureMasterEntity(9, "Call_Hand", "전화 모양"),
                GestureMasterEntity(10, "Dial_Turn", "다이얼 돌리기"),
                GestureMasterEntity(11, "Chopsticks_Vertical", "젓가락 세로"),
                GestureMasterEntity(12, "Chopsticks_Horizontal", "젓가락 가로"),
                GestureMasterEntity(13, "Number_11", "11자"),
                GestureMasterEntity(14, "Jamjam", "잼잼")
            )
            db.masterDao().insertGestures(gestures)

            // 2. 액션 사전 (SQL action_master 테이블 데이터)
            // action_code에 맞춰서 적절한 hidCommand(키보드 단축키)를 매핑했습니다.
            val actions = listOf(
                ActionMasterEntity(1, "START_PRESENTATION", "KEY_F5", "프레젠테이션 시작"),
                ActionMasterEntity(2, "NEXT_SLIDE", "KEY_RIGHT", "다음 슬라이드"),
                ActionMasterEntity(3, "PREV_SLIDE", "KEY_LEFT", "이전 슬라이드"),
                ActionMasterEntity(4, "GO_FIRST_SLIDE", "KEY_HOME", "첫 슬라이드로 이동"),
                ActionMasterEntity(5, "SCREEN_BLACK", "KEY_B", "화면 암전"),
                ActionMasterEntity(6, "SCREEN_WHITE", "KEY_W", "화면 백색"),
                ActionMasterEntity(7, "END_PRESENTATION", "KEY_ESC", "프레젠테이션 종료"),
                ActionMasterEntity(8, "MEDIA_TOGGLE", "KEY_ALT_P", "영상 재생/일시정지"),
                ActionMasterEntity(9, "DESKTOP_SWITCH", "KEY_WIN_RIGHT", "가상 데스크탑 전환"), // Win + Ctrl + Right
                ActionMasterEntity(10, "DESKTOP_SWITCH_BACK", "KEY_WIN_LEFT", "기본 데스크탑 전환") // Win + Ctrl + Left
            )
            db.masterDao().insertActions(actions)
        }
    }
}