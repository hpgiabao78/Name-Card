package com.example.myapplication1

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [UserEntity::class], version = 3)
@TypeConverters(Converters::class)
abstract class  AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "user_database"
                )
                .fallbackToDestructiveMigration() // Thêm để tự động cập nhật schema
                .addCallback(UserDatabaseCallback(context, scope))
                .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class UserDatabaseCallback(
        private val context: Context,
        private val scope: CoroutineScope
    ) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                scope.launch(Dispatchers.IO) {
                    populateDatabase(context, database.userDao())
                }
            }
        }

        suspend fun populateDatabase(context: Context, userDao: UserDao) {
            try {
                // Đọc dữ liệu từ file assets/users_data.json
                val jsonString = context.assets.open("users_data.json")
                    .bufferedReader().use { it.readText() }
                
                val userListType = object : TypeToken<List<UserEntity>>() {}.type
                val users: List<UserEntity> = Gson().fromJson(jsonString, userListType)
                
                // Import hàng loạt vào database
                userDao.insertAll(users)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
