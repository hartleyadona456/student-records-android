package com.example.studentrecords.data
import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase

import androidx.room.RoomDatabase
@Database(entities = [Student::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun studentDao(): StudentDao
    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null
        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "student_records.db"
                ).addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        db.execSQL("INSERT INTO students (name, course, yearLevel) VALUES ('Ana Cruz', 'BSIT', 1)")
                        db.execSQL("INSERT INTO students (name, course, yearLevel) VALUES ('Ben Santos', 'BSCS', 2)")
                        db.execSQL("INSERT INTO students (name, course, yearLevel) VALUES ('Carla Reyes', 'BSIT', 3)")
                        db.execSQL("INSERT INTO students (name, course, yearLevel) VALUES ('Diego Ramos', 'BSIS', 4)")
                        db.execSQL("INSERT INTO students (name, course, yearLevel) VALUES ('Ella Garcia', 'BSCS', 5)")
                    }
                }).build().also { INSTANCE = it }
            }
    }
}