package com.xinistar.gamebar.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.xinistar.gamebar.data.local.db.entity.GameProfileEntity
import com.xinistar.gamebar.data.local.db.entity.SessionLogEntity

@Database(entities = [GameProfileEntity::class, SessionLogEntity::class], version = 1)
abstract class XinistarDatabase : RoomDatabase() {
    abstract fun gameProfileDao(): GameProfileDao
    abstract fun sessionLogDao(): SessionLogDao
}
