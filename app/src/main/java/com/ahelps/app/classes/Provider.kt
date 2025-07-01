package com.ahelps.app.classes

import android.app.Application
import com.ahelps.app.db.DataBase
import com.ahelps.app.db.DbDao
import com.ahelps.app.db.DbRepository
import com.ahelps.app.helpers.SharePref
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object Provider {

    @Singleton
    @Provides
    fun getRepository(): MainRepository {
        return MainRepository()
    }

    @Singleton
    @Provides
    fun getDb(context: Application): DataBase {
        return DataBase.getDB(context)
    }

    @Singleton
    @Provides
    fun getDbDao(dataBase: DataBase): DbDao {
        return dataBase.getDao()
    }

    @Singleton
    @Provides
    fun getDbRepository(dbDao: DbDao): DbRepository {
        return DbRepository(dbDao)
    }

    @Singleton
    @Provides
    fun getSharePref(context: Application): SharePref {
        return SharePref(context)
    }

}