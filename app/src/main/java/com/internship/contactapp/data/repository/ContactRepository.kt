package com.internship.contactapp.data.repository

import com.internship.contactapp.data.local.ContactDao
import com.internship.contactapp.data.model.Contact
import kotlinx.coroutines.flow.Flow

class ContactRepository(private val contactDao: ContactDao) {

    val allContacts: Flow<List<Contact>> = contactDao.getAllContactsFlow()

    fun getContactByIdFlow(id: Long): Flow<Contact?> = contactDao.getContactByIdFlow(id)

    suspend fun getContactById(id: Long): Contact? = contactDao.getContactById(id)

    suspend fun insert(contact: Contact): Long = contactDao.insertContact(contact)

    suspend fun update(contact: Contact) = contactDao.updateContact(contact)

    suspend fun delete(contact: Contact) = contactDao.deleteContact(contact)
}
