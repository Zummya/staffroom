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
        CommentEntity::class,
        FormFieldEntity::class,
        EmployeeDataEntity::class,
        NewsReactionEntity::class
    ],
    version = 5,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun leaveDao(): LeaveDao
    abstract fun payrollDao(): PayrollDao
    abstract fun newsDao(): NewsDao
    abstract fun commentDao(): CommentDao
    abstract fun formFieldDao(): FormFieldDao
    abstract fun employeeDataDao(): EmployeeDataDao
    abstract fun newsReactionDao(): NewsReactionDao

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
                    .fallbackToDestructiveMigration()
                    .addCallback(SeedDatabaseCallback())
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class SeedDatabaseCallback : Callback() {
        override fun onOpen(db: SupportSQLiteDatabase) {
            super.onOpen(db)
            INSTANCE?.let { database ->
                CoroutineScope(Dispatchers.IO).launch {
                    val users = database.userDao().getAllOnce()
                    if (users.isEmpty()) {
                        seedDatabase(database)
                    }
                }
            }
        }

        private suspend fun seedDatabase(database: AppDatabase) {
            val userDao = database.userDao()
            val payrollDao = database.payrollDao()
            val newsDao = database.newsDao()
            val formFieldDao = database.formFieldDao()

            // ─── Seed users with names, departments, statuses ───
            userDao.insert(
                UserEntity(
                    userId = 1,
                    email = "employee@ims.com",
                    password = "password123",
                    role = Role.EMPLOYEE,
                    name = "Rahul Sharma",
                    department = "Computer Science",
                    researchLab = "PreCog",
                    cabinNumber = "SH-101",
                    employmentStatus = EmploymentStatus.ACTIVE
                )
            )
            userDao.insert(
                UserEntity(
                    userId = 2,
                    email = "hod@ims.com",
                    password = "password123",
                    role = Role.HOD,
                    name = "Dr. Priya Mehta",
                    department = "Computer Science",
                    researchLab = "SERC",
                    cabinNumber = "SH-102",
                    employmentStatus = EmploymentStatus.ACTIVE
                )
            )
            userDao.insert(
                UserEntity(
                    userId = 3,
                    email = "dean@ims.com",
                    password = "password123",
                    role = Role.DEAN,
                    name = "Prof. Anil Kumar",
                    department = "Administration",
                    researchLab = "N/A",
                    cabinNumber = "SH-103",
                    employmentStatus = EmploymentStatus.ACTIVE
                )
            )
            userDao.insert(
                UserEntity(
                    userId = 4,
                    email = "admin@ims.com",
                    password = "password123",
                    role = Role.ACADS_ADMIN,
                    name = "Sneha Gupta",
                    department = "Administration",
                    researchLab = "N/A",
                    cabinNumber = "SH-104",
                    employmentStatus = EmploymentStatus.ACTIVE
                )
            )
            // Extra employees for directory demo
            userDao.insert(
                UserEntity(
                    userId = 5,
                    email = "anita@ims.com",
                    password = "password123",
                    role = Role.EMPLOYEE,
                    name = "Anita Desai",
                    department = "Mathematics",
                    researchLab = "SERC",
                    cabinNumber = "SH-105",
                    employmentStatus = EmploymentStatus.ACTIVE
                )
            )
            userDao.insert(
                UserEntity(
                    userId = 6,
                    email = "vikram@ims.com",
                    password = "password123",
                    role = Role.EMPLOYEE,
                    name = "Vikram Patel",
                    department = "Physics",
                    researchLab = "PreCog",
                    cabinNumber = "SH-106",
                    employmentStatus = EmploymentStatus.SUSPENDED
                )
            )
            userDao.insert(
                UserEntity(
                    userId = 7,
                    email = "neha@ims.com",
                    password = "password123",
                    role = Role.EMPLOYEE,
                    name = "Neha Joshi",
                    department = "Computer Science",
                    researchLab = "SERC",
                    cabinNumber = "SH-107",
                    employmentStatus = EmploymentStatus.EXITED
                )
            )
            userDao.insert(
                UserEntity(
                    userId = 8,
                    email = "arjun@ims.com",
                    password = "password123",
                    role = Role.HOD,
                    name = "Dr. Arjun Reddy",
                    department = "Mathematics",
                    researchLab = "PreCog",
                    cabinNumber = "SH-108",
                    employmentStatus = EmploymentStatus.ACTIVE
                )
            )

            // ─── Seed payroll records ───
            payrollDao.insert(PayrollEntity(employeeId = 1, baseSalary = 50000.0, netSalary = 45000.0, month = "April 2026"))
            payrollDao.insert(PayrollEntity(employeeId = 2, baseSalary = 70000.0, netSalary = 63000.0, month = "April 2026"))
            payrollDao.insert(PayrollEntity(employeeId = 1, baseSalary = 50000.0, netSalary = 45000.0, month = "March 2026"))
            payrollDao.insert(PayrollEntity(employeeId = 4, baseSalary = 60000.0, netSalary = 54000.0, month = "April 2026"))
            payrollDao.insert(PayrollEntity(employeeId = 5, baseSalary = 55000.0, netSalary = 49500.0, month = "April 2026"))
            payrollDao.insert(PayrollEntity(employeeId = 6, baseSalary = 52000.0, netSalary = 46800.0, month = "March 2026"))

            // ─── Seed sample news ───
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

            // ─── Seed default Admission form fields ───
            formFieldDao.insert(FormFieldEntity(formType = FormType.ADMISSION, label = "Full Name",       inputType = InputType.TEXT,     isRequired = true,  displayOrder = 1))
            formFieldDao.insert(FormFieldEntity(formType = FormType.ADMISSION, label = "Date of Birth",   inputType = InputType.DATE,     isRequired = true,  displayOrder = 2))
            formFieldDao.insert(FormFieldEntity(formType = FormType.ADMISSION, label = "Department",      inputType = InputType.DROPDOWN, isRequired = true,  displayOrder = 3, dropdownOptions = "Computer Science,Mathematics,Physics,Administration"))
            formFieldDao.insert(FormFieldEntity(formType = FormType.ADMISSION, label = "Qualification",   inputType = InputType.TEXT,     isRequired = true,  displayOrder = 4))
            formFieldDao.insert(FormFieldEntity(formType = FormType.ADMISSION, label = "Years of Experience", inputType = InputType.NUMBER, isRequired = false, displayOrder = 5))
            formFieldDao.insert(FormFieldEntity(formType = FormType.ADMISSION, label = "Address",         inputType = InputType.TEXT,     isRequired = false, displayOrder = 6))

            // ─── Seed default Payroll form fields ───
            formFieldDao.insert(FormFieldEntity(formType = FormType.PAYROLL, label = "Bank Account Number", inputType = InputType.NUMBER, isRequired = true,  displayOrder = 1))
            formFieldDao.insert(FormFieldEntity(formType = FormType.PAYROLL, label = "IFSC Code",           inputType = InputType.TEXT,   isRequired = true,  displayOrder = 2))
            formFieldDao.insert(FormFieldEntity(formType = FormType.PAYROLL, label = "PAN Number",          inputType = InputType.TEXT,   isRequired = true,  displayOrder = 3))
            formFieldDao.insert(FormFieldEntity(formType = FormType.PAYROLL, label = "Tax Bracket",         inputType = InputType.DROPDOWN, isRequired = true, displayOrder = 4, dropdownOptions = "0%,5%,10%,20%,30%"))
        }
    }
}
