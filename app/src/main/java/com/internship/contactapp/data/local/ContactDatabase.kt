package com.internship.contactapp.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.internship.contactapp.data.model.Contact
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [Contact::class], version = 1, exportSchema = false)
abstract class ContactDatabase : RoomDatabase() {

    abstract fun contactDao(): ContactDao

    companion object {
        @Volatile
        private var INSTANCE: ContactDatabase? = null

        fun getDatabase(context: Context): ContactDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    ContactDatabase::class.java,
                    "contacts_database"
                )
                    .addCallback(SeedCallback())
                    .build()
                INSTANCE = instance
                instance
            }
        }

        internal fun resetInstanceForTesting() {
            INSTANCE?.close()
            INSTANCE = null
        }

        private class SeedCallback : Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    CoroutineScope(Dispatchers.IO).launch {
                        val dao = database.contactDao()
                        val now = System.currentTimeMillis()
                        dao.insertContact(
                            Contact(
                                name = "Aarav Sharma",
                                phone = "+91 98765 43210",
                                email = "aarav.sharma@example.com",
                                company = "Android Mentor",
                                groupName = "Work",
                                notes = "Week 2 internship project reviewer.",
                                isFavorite = true,
                                createdAt = now,
                                updatedAt = now
                            )
                        )
                        dao.insertContact(
                            Contact(
                                name = "Priya Patel",
                                phone = "+91 91234 56789",
                                email = "priya.patel@example.com",
                                company = "UI/UX Designer",
                                groupName = "Friends",
                                notes = "Collaborating on Material 3 layouts.",
                                isFavorite = true,
                                createdAt = now,
                                updatedAt = now
                            )
                        )
                        dao.insertContact(
                            Contact(
                                name = "Mom",
                                phone = "+91 99887 76655",
                                email = "",
                                company = "",
                                groupName = "Family",
                                notes = "Call on weekends.",
                                isFavorite = false,
                                createdAt = now,
                                updatedAt = now
                            )
                        )
                        dao.insertContact(
                            Contact(
                                name = "Rohan Verma",
                                phone = "+91 90123 45678",
                                email = "rohan.v@example.com",
                                company = "Backend Engineer",
                                groupName = "Work",
                                notes = "",
                                isFavorite = false,
                                createdAt = now,
                                updatedAt = now
                            )
                        )
                    }
                }
            }
        }
    }
}
