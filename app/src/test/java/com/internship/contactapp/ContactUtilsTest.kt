package com.internship.contactapp

import com.internship.contactapp.data.model.Contact
import com.internship.contactapp.util.ContactUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ContactUtilsTest {

    @Test
    fun `getInitials handles single and multi-word names`() {
        assertEquals("AS", ContactUtils.getInitials("Aarav Sharma"))
        assertEquals("MO", ContactUtils.getInitials("Mom"))
        assertEquals("?", ContactUtils.getInitials("   "))
    }

    @Test
    fun `validation rejects invalid phones and emails`() {
        assertFalse(ContactUtils.isValidName("  "))
        assertFalse(ContactUtils.isValidPhone("123"))
        assertTrue(ContactUtils.isValidPhone("+91 98765 43210"))
        assertFalse(ContactUtils.isValidEmail("bad-email"))
        assertTrue(ContactUtils.isValidEmail(""))
        assertTrue(ContactUtils.isValidEmail("test@example.com"))
    }

    @Test
    fun `tel and smsto URI builders strip spaces`() {
        assertEquals("tel:+919876543210", ContactUtils.buildTelUriString("+91 98765 43210"))
        assertEquals("smsto:+919876543210", ContactUtils.buildSmsUriString("+91 98765 43210"))
    }

    @Test
    fun `filterAndSort filters by query and favorites`() {
        val contacts = listOf(
            Contact(id = 1, name = "Zoe", phone = "1112223333", groupName = "Friends", isFavorite = false),
            Contact(id = 2, name = "Aarav", phone = "9876543210", groupName = "Work", isFavorite = true)
        )
        val favs = ContactUtils.filterAndSort(contacts, "", "Favorites")
        assertEquals(listOf(2L), favs.map { it.id })

        val phoneMatch = ContactUtils.filterAndSort(contacts, "3333", "All")
        assertEquals(listOf(1L), phoneMatch.map { it.id })
    }
}
