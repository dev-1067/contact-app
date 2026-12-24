package com.internship.contactapp.util

import com.internship.contactapp.data.model.Contact
import java.util.Locale

object ContactUtils {

    private val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    fun getInitials(name: String): String {
        val parts = name.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
        return when {
            parts.isEmpty() -> "?"
            parts.size == 1 -> parts[0].take(2).uppercase(Locale.getDefault())
            else -> "${parts.first().first()}${parts.last().first()}".uppercase(Locale.getDefault())
        }
    }

    fun isValidName(name: String): Boolean = name.trim().isNotEmpty()

    fun isValidPhone(phone: String): Boolean {
        val digits = phone.count { it.isDigit() }
        return digits in 7..15
    }

    fun isValidEmail(email: String): Boolean {
        val clean = email.trim()
        return clean.isEmpty() || EMAIL_REGEX.matches(clean)
    }

    fun sanitizePhoneForUri(phone: String): String {
        return phone.trim().filter { it.isDigit() || it == '+' }
    }

    fun buildTelUriString(phone: String): String = "tel:${sanitizePhoneForUri(phone)}"

    fun buildSmsUriString(phone: String): String = "smsto:${sanitizePhoneForUri(phone)}"

    fun filterAndSort(
        contacts: List<Contact>,
        query: String,
        filter: String
    ): List<Contact> {
        val cleanQuery = query.trim().lowercase(Locale.getDefault())
        return contacts.filter { contact ->
            val matchesFilter = when (filter) {
                "All" -> true
                "Favorites" -> contact.isFavorite
                else -> contact.groupName.equals(filter, ignoreCase = true)
            }
            val matchesQuery = cleanQuery.isEmpty() ||
                contact.name.lowercase(Locale.getDefault()).contains(cleanQuery) ||
                contact.phone.lowercase(Locale.getDefault()).contains(cleanQuery) ||
                contact.email.lowercase(Locale.getDefault()).contains(cleanQuery) ||
                contact.company.lowercase(Locale.getDefault()).contains(cleanQuery)
            matchesFilter && matchesQuery
        }.sortedWith(
            compareByDescending<Contact> { it.isFavorite }
                .thenBy { it.name.lowercase(Locale.getDefault()) }
        )
    }

    fun buildShareContactText(contact: Contact): String {
        return buildString {
            append(contact.name)
            append("\nPhone: ").append(contact.phone)
            if (contact.email.isNotBlank()) {
                append("\nEmail: ").append(contact.email)
            }
            if (contact.company.isNotBlank()) {
                append("\nCompany: ").append(contact.company)
            }
        }
    }
}
