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

        @Volatile
        private var INSTANCE: AppDatabase? = null

        // 초기 데이터 채워넣기 (SQL 데이터 기반)
        suspend fun fillInitialData(context: Context) {
            val db = getDatabase(context)

            // 1. 제스처 사전 (SQL gesture_master 테이블 데이터)
            val gestures = listOf(
                GestureMasterEntity(1, "ID_CLOSED_FIST", "주먹 포즈"),
                GestureMasterEntity(2, "ID_OPEN_PALM", "하이파이브 포즈"),
                GestureMasterEntity(3, "ID_CURVE_PALM", "어흥 포즈"),
                GestureMasterEntity(4, "ID_ILOVEYOU", "사랑해 수어 횡방향 포즈"),
                GestureMasterEntity(5, "ID_OKAY", "오케이 포즈"),
                GestureMasterEntity(6, "ID_PINKY_90", "새끼손가락 횡방향 포즈"),
                GestureMasterEntity(7, "ID_POINTING_UP", "숫자 1 포즈"),
                GestureMasterEntity(8, "ID_VICTORY", "브이 포즈"),
                GestureMasterEntity(9, "ID_VICTORY_90", "브이 횡방향 포즈"),
                GestureMasterEntity(10, "ID_CALL_HAND", "약속 포즈"),
                GestureMasterEntity(11, "ID_NIEUN_POSE", "니은 포즈"),
                GestureMasterEntity(12, "ID_NUMBER_4", "숫자 4 포즈"),
                GestureMasterEntity(13, "ID_RABBIT_POSE", "토끼 횡방향 포즈"),
                GestureMasterEntity(14, "ID_DIAL_TURN", "다이얼 회전 포즈"),
                GestureMasterEntity(15, "ID_CHOPSTICKS_VERTICAL", "숫자 2 포즈"),
                GestureMasterEntity(16, "ID_CHOPSTICKS_HORIZONTAL", "숫자 2 횡방향 포즈"),
                GestureMasterEntity(17, "ID_JAMJAM", "잼잼 포즈")
            )
            db.masterDao().insertGestures(gestures)

            // 2. 액션 사전 (SQL action_master 테이블 데이터)
            // action_code에 맞춰서 적절한 hidCommand(키보드 단축키)를 매핑했습니다.
            val actions = listOf(
                ActionMasterEntity(1, "PPT_START", "KEY_F5", "첫 슬라이드 시작"),
                ActionMasterEntity(2, "PPT_NEXT", "KEY_RIGHT", "다음 페이지 이동"),
                ActionMasterEntity(3, "PPT_PREV", "KEY_LEFT", "이전 페이지 이동"),
                ActionMasterEntity(4, "PPT_HOME", "KEY_HOME", "맨 처음으로 이동"),
                ActionMasterEntity(5, "PPT_BLACK", "KEY_B", "화면 암전 (Black)"),
                ActionMasterEntity(6, "PPT_WHITE", "KEY_W", "화면 백색 (White)"),
                ActionMasterEntity(7, "PPT_STOP", "KEY_ESC", "슬라이드 중단"),
                ActionMasterEntity(8, "MEDIA_PLAY", "KEY_ALT_P", "영상 시작/중지"),
                ActionMasterEntity(9, "WIN_LEFT", "KEY_WIN_LEFT", "가상윈도우 이동(왼쪽)"),
                ActionMasterEntity(10, "WIN_RIGHT", "KEY_WIN_RIGHT", "가상윈도우 이동(오른쪽)")

            )
            db.masterDao().insertActions(actions)
        }
    }
}