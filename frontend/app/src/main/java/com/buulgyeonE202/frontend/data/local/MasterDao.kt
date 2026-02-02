package com.buulgyeonE202.frontend.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.buulgyeonE202.frontend.data.local.entity.ActionMasterEntity
import com.buulgyeonE202.frontend.data.local.entity.GestureMasterEntity

@Dao
interface MasterDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGestures(gestures: List<GestureMasterEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertActions(actions: List<ActionMasterEntity>)

    // DB 강제 생성을 위한 단순 조회 쿼리
    @Query("SELECT COUNT(*) FROM action_master")
    suspend fun getActionCount(): Int
}