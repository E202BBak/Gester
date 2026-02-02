package com.buulgyeonE202.frontend.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import com.buulgyeonE202.frontend.data.local.entity.ActionMasterEntity
import com.buulgyeonE202.frontend.data.local.entity.GestureMasterEntity

@Dao
interface MasterDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGestures(gestures: List<GestureMasterEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertActions(actions: List<ActionMasterEntity>)
}