package com.internship.contactapp.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.internship.contactapp.data.local.ContactDatabase
import com.internship.contactapp.data.model.Contact
import com.internship.contactapp.data.repository.ContactRepository
import com.internship.contactapp.util.ContactUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ContactViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ContactRepository(
        ContactDatabase.getDatabase(application).contactDao()
    )

    private val searchQuery = MutableStateFlow("")
    private val selectedFilter = MutableStateFlow("All")

    val contactsUiState: StateFlow<List<Contact>> = combine(
        repository.allContacts,
        searchQuery,
        selectedFilter
    ) { contacts, query, filter ->
        ContactUtils.filterAndSort(contacts, query, filter)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setSearchQuery(query: String) {
        searchQuery.value = query
    }

    fun setFilter(filter: String) {
        selectedFilter.value = filter
    }

    fun hasActiveFilters(): Boolean {
        return searchQuery.value.isNotBlank() || selectedFilter.value != "All"
    }

    fun toggleFavorite(contact: Contact) {
        viewModelScope.launch {
            repository.update(
                contact.copy(
                    isFavorite = !contact.isFavorite,
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
    }

    fun deleteContact(contact: Contact) {
        viewModelScope.launch {
            repository.delete(contact)
        }
    }

    fun restoreContact(contact: Contact) {
        viewModelScope.launch {
            repository.insert(contact)
        }
    }
}
