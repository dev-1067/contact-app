package com.internship.contactapp

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.internship.contactapp.data.local.ContactDao
import com.internship.contactapp.data.local.ContactDatabase
import com.internship.contactapp.data.model.Contact
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ContactDaoTest {

    private lateinit var db: ContactDatabase
    private lateinit var dao: ContactDao

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, ContactDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        dao = db.contactDao()
    }

    @After
    fun teardown() {
        db.close()
    }

    @Test
    fun insertUpdateDeleteContact() = runBlocking {
        val id = dao.insertContact(Contact(name = "Jane Doe", phone = "5551234567"))
        val loaded = dao.getContactById(id)!!
        assertEquals("Jane Doe", loaded.name)

        dao.updateContact(loaded.copy(isFavorite = true))
        val list = dao.getAllContactsFlow().first()
        assertEquals(1, list.size)
        assertEquals(true, list.first().isFavorite)

        dao.deleteContact(list.first())
        assertNull(dao.getContactById(id))
    }
}
