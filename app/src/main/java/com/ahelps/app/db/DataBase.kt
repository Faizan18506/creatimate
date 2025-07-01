package com.ahelps.app.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.ahelps.app.db.entity.Histories
import com.ahelps.app.db.entity.HistoryChat
import com.ahelps.app.db.entity.ImageTable

@Database(entities = [Histories::class, HistoryChat::class, ImageTable::class], version = 4, exportSchema = true)
abstract class DataBase : RoomDatabase() {

    abstract fun getDao(): DbDao

    companion object {
        private var dbINSTANCE: DataBase? = null

        fun getDB(context: Context): DataBase {
            if (dbINSTANCE == null) {
                dbINSTANCE = Room.databaseBuilder(
                    context, DataBase::class.java, "DataBaseCreatimate"
                ).allowMainThreadQueries().fallbackToDestructiveMigration().build()
            }
            return dbINSTANCE!!
        }

//        private val MIGRATION_2_3 = object : Migration(2, 3) {
//            override fun migrate(database: SupportSQLiteDatabase) {
//                database.execSQL("ALTER TABLE histories ADD COLUMN friend TEXT DEFAULT null")
//            }
//        }
    }

}