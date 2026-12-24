package com.internship.contactapp.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.snackbar.Snackbar
import com.internship.contactapp.R
import com.internship.contactapp.data.model.Contact
import com.internship.contactapp.databinding.ActivityMainBinding
import com.internship.contactapp.ui.adapter.ContactAdapter
import com.internship.contactapp.util.ContactIntents
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: ContactViewModel by viewModels()
    private lateinit var contactAdapter: ContactAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        setupSearchAndFilters()
        setupFab()
        observeContacts()
    }

    private fun setupRecyclerView() {
        contactAdapter = ContactAdapter(
            onContactClick = { contact ->
                val intent = Intent(this, ContactDetailActivity::class.java).apply {
                    putExtra(ContactDetailActivity.EXTRA_CONTACT_ID, contact.id)
                }
                startActivity(intent)
            },
            onStarToggle = { contact -> viewModel.toggleFavorite(contact) },
            onCallClick = { contact ->
                ContactIntents.dialNumber(this, binding.rootCoordinator, contact.phone)
            },
            onMessageClick = { contact ->
                ContactIntents.sendSms(
                    this,
                    binding.rootCoordinator,
                    contact.phone,
                    "Hi ${contact.name},"
                )
            }
        )

        binding.recyclerViewContacts.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = contactAdapter
        }

        val swipeCallback = object : ItemTouchHelper.SimpleCallback(
            0,
            ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT
        ) {
            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean = false

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.bindingAdapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    deleteWithUndo(contactAdapter.currentList[position])
                }
            }
        }
        ItemTouchHelper(swipeCallback).attachToRecyclerView(binding.recyclerViewContacts)
    }

    private fun setupSearchAndFilters() {
        binding.etSearchContacts.doAfterTextChanged { text ->
            viewModel.setSearchQuery(text?.toString().orEmpty())
        }

        binding.chipGroupFilters.setOnCheckedStateChangeListener { _, checkedIds ->
            val filter = when (checkedIds.firstOrNull()) {
                R.id.chipFavorites -> getString(R.string.filter_favorites)
                R.id.chipFamily -> getString(R.string.filter_family)
                R.id.chipWork -> getString(R.string.filter_work)
                R.id.chipFriends -> getString(R.string.filter_friends)
                else -> getString(R.string.filter_all)
            }
            viewModel.setFilter(filter)
        }
    }

    private fun setupFab() {
        binding.fabAddContact.setOnClickListener {
            val intent = Intent(this, AddEditContactActivity::class.java)
            startActivity(intent)
        }
    }

    private fun observeContacts() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.contactsUiState.collect { contacts ->
                    contactAdapter.submitList(contacts)
                    updateEmptyState(contacts.isEmpty())
                }
            }
        }
    }

    private fun updateEmptyState(isEmpty: Boolean) {
        if (isEmpty) {
            binding.emptyStateLayout.visibility = View.VISIBLE
            binding.recyclerViewContacts.visibility = View.GONE
            if (viewModel.hasActiveFilters()) {
                binding.tvEmptyTitle.text = getString(R.string.empty_search_title)
                binding.tvEmptySubtitle.text = getString(R.string.empty_search_subtitle)
            } else {
                binding.tvEmptyTitle.text = getString(R.string.empty_contacts_title)
                binding.tvEmptySubtitle.text = getString(R.string.empty_contacts_subtitle)
            }
        } else {
            binding.emptyStateLayout.visibility = View.GONE
            binding.recyclerViewContacts.visibility = View.VISIBLE
        }
    }

    private fun deleteWithUndo(contact: Contact) {
        viewModel.deleteContact(contact)
        Snackbar.make(binding.rootCoordinator, R.string.contact_deleted, Snackbar.LENGTH_LONG)
            .setAnchorView(binding.fabAddContact)
            .setAction(R.string.undo) {
                viewModel.restoreContact(contact)
            }
            .show()
    }
}
