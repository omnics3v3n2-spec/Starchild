package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        BranchStateEntity::class,
        GovernanceLedgerEntity::class,
        TrustStateEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class FairchildTrustDatabase : RoomDatabase() {
    abstract fun trustDao(): FairchildTrustDao

    companion object {
        @Volatile
        private var INSTANCE: FairchildTrustDatabase? = null

        fun getInstance(context: Context): FairchildTrustDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    FairchildTrustDatabase::class.java,
                    "fairchild_trust_vault.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
