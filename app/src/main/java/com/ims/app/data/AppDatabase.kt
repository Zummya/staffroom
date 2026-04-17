package com.ims.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import com.ims.app.data.dao.*
import com.ims.app.data.model.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        UserEntity::class,
        LeaveRequestEntity::class,
        PayrollEntity::class,
        NewsEntity::class,
        CommentEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun leaveDao(): LeaveDao
    abstract fun payrollDao(): PayrollDao
    abstract fun newsDao(): NewsDao
    abstract fun commentDao(): CommentDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "ims_database"
                )
                    .addCallback(SeedDatabaseCallback())
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class SeedDatabaseCallback : Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                CoroutineScope(Dispatchers.IO).launch {
                    seedDatabase(database)
                }
            }
        }

        private suspend fun seedDatabase(database: AppDatabase) {
            val userDao = database.userDao()
            val payrollDao = database.payrollDao()

            // Seed users (one per role)
            userDao.insert(
                UserEntity(
                    userId = 1,
                    email = "employee@ims.com",
                    password = "password123",
                    role = Role.EMPLOYEE
                )
            )
            userDao.insert(
                UserEntity(
                    userId = 2,
                    email = "hod@ims.com",
                    password = "password123",
                    role = Role.HOD
                )
            )
            userDao.insert(
                UserEntity(
                    userId = 3,
                    email = "dean@ims.com",
                    password = "password123",
                    role = Role.DEAN
                )
            )
            userDao.insert(
                UserEntity(
                    userId = 4,
                    email = "admin@ims.com",
                    password = "password123",
                    role = Role.ACADS_ADMIN
                )
            )

            // Seed payroll records
            payrollDao.insert(
                PayrollEntity(
                    employeeId = 1,
                    baseSalary = 50000.0,
                    netSalary = 45000.0,
                    month = "April 2026"
                )
            )
            payrollDao.insert(
                PayrollEntity(
                    employeeId = 2,
                    baseSalary = 70000.0,
                    netSalary = 63000.0,
                    month = "April 2026"
                )
            )
            payrollDao.insert(
                PayrollEntity(
                    employeeId = 1,
                    baseSalary = 50000.0,
                    netSalary = 45000.0,
                    month = "March 2026"
                )
            )
            payrollDao.insert(
                PayrollEntity(
                    employeeId = 4,
                    baseSalary = 60000.0,
                    netSalary = 54000.0,
                    month = "April 2026"
                )
            )

            // Seed sample news
            val newsDao = database.newsDao()
            newsDao.insert(
                NewsEntity(
                    authorId = 4,
                    title = "Welcome to IMS",
                    body = "The Institute Management System is now live! All employees can access HR services and institutional news through this portal.\n\n## Key Features\n- Leave management with 2-level approval\n- Payroll tracking\n- News and announcements\n\nStay tuned for more updates.",
                    publishedOn = System.currentTimeMillis()
                )
            )
            newsDao.insert(
                NewsEntity(
                    authorId = 3,
                    title = "Academic Calendar Update",
                    body = "The academic calendar for the upcoming semester has been finalized. Please review the important dates:\n\n- **Registration**: May 1-5\n- **Classes Begin**: May 10\n- **Mid-term Exams**: June 15-20\n- **Final Exams**: August 1-10\n\nAll departments are requested to plan accordingly.",
                    publishedOn = System.currentTimeMillis() - 86400000
                )
            )
        }
    }
}
