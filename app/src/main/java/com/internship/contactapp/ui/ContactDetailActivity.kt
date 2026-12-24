package com.internship.contactapp.ui

import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.internship.contactapp.R
import com.internship.contactapp.data.local.ContactDatabase
import com.internship.contactapp.data.model.Contact
import com.internship.contactapp.data.repository.ContactRepository
import com.internship.contactapp.databinding.ActivityContactDetailBinding
import com.internship.contactapp.util.ContactIntents
import com.internship.contactapp.util.ContactUtils
import kotlinx.coroutines.launch
import kotlin.math.abs

class ContactDetailActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_CONTACT_ID = "extra_contact_id"
    }

    private lateinit var binding: ActivityContactDetailBinding
    private lateinit var repository: ContactRepository
    private var contactId: Long = -1L
    private var currentContact: Contact? = null

    private val avatarColors = listOf(
        R.color.avatar_blue,
        R.color.avatar_teal,
        R.color.avatar_indigo,
        R.color.avatar_amber,
        R.color.avatar_rose,
        R.color.avatar_emerald
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityContactDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        repository = ContactRepository(ContactDatabase.getDatabase(this).contactDao())
        contactId = intent.getLongExtra(EXTRA_CONTACT_ID, -1L)
        if (contactId == -1L) {
            finish()
            return
        }

        setupToolbar()
        setupActionButtons()
        observeContact()
    }

    private fun setupToolbar() {
        binding.detailToolbar.setNavigationOnClickListener { finish() }
        binding.detailToolbar.setOnMenuItemClickListener { item ->
            val contact = currentContact ?: return@setOnMenuItemClickListener false
            when (item.itemId) {
                R.id.action_favorite -> {
                    lifecycleScope.launch {
                        repository.update(
                            contact.copy(
                                isFavorite = !contact.isFavorite,
                                updatedAt = System.currentTimeMillis()
                            )
                        )
                    }
                    true
                }
                R.id.action_edit -> {
                    val intent = Intent(this, AddEditContactActivity::class.java).apply {
                        putExtra(AddEditContactActivity.EXTRA_CONTACT_ID, contact.id)
                    }
                    startActivity(intent)
                    true
                }
                R.id.action_delete -> {
                    confirmDelete(contact)
                    true
                }
                else -> false
            }
        }
    }

    private fun setupActionButtons() {
        binding.btnDetailCall.setOnClickListener {
            val contact = currentContact ?: return@setOnClickListener
            ContactIntents.dialNumber(this, binding.detailRoot, contact.phone)
        }

        binding.btnDetailMessage.setOnClickListener {
            val contact = currentContact ?: return@setOnClickListener
            ContactIntents.sendSms(this, binding.detailRoot, contact.phone, "Hi ${contact.name},")
        }

        binding.btnDetailShare.setOnClickListener {
            val contact = currentContact ?: return@setOnClickListener
            ContactIntents.shareContact(this, contact)
        }

        binding.btnDetailEmail.setOnClickListener {
            val contact = currentContact ?: return@setOnClickListener
            if (contact.email.isNotBlank()) {
                ContactIntents.sendEmail(this, binding.detailRoot, contact.email)
            }
        }
    }

    private fun observeContact() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                repository.getContactByIdFlow(contactId).collect { contact ->
                    if (contact == null) {
                        if (currentContact != null) finish()
                        return@collect
                    }
                    currentContact = contact
                    bindContact(contact)
                }
            }
        }
    }

    private fun bindContact(contact: Contact) {
        binding.tvDetailAvatar.text = ContactUtils.getInitials(contact.name)
        val colorIndex = abs(contact.name.hashCode()) % avatarColors.size
        binding.tvDetailAvatar.backgroundTintList = ColorStateList.valueOf(
            ContextCompat.getColor(this, avatarColors[colorIndex])
        )

        binding.tvDetailName.text = contact.name
        binding.tvDetailSubtitle.text = if (contact.company.isNotBlank()) {
            "${contact.groupName} • ${contact.company}"
        } else {
            contact.groupName
        }

        binding.tvDetailPhone.text = contact.phone

        if (contact.email.isBlank()) {
            binding.dividerEmail.visibility = View.GONE
            binding.emailRow.visibility = View.GONE
        } else {
            binding.dividerEmail.visibility = View.VISIBLE
            binding.emailRow.visibility = View.VISIBLE
            binding.tvDetailEmail.text = contact.email
        }

        if (contact.notes.isBlank()) {
            binding.notesRow.visibility = View.GONE
        } else {
            binding.notesRow.visibility = View.VISIBLE
            binding.tvDetailNotes.text = contact.notes
        }

        val favItem = binding.detailToolbar.menu.findItem(R.id.action_favorite)
        favItem?.setIcon(
            if (contact.isFavorite) R.drawable.ic_star_filled else R.drawable.ic_star_border
        )
    }

    private fun confirmDelete(contact: Contact) {
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.delete_confirm_title)
            .setMessage(R.string.delete_confirm_message)
            .setPositiveButton(R.string.action_delete) { _, _ ->
                lifecycleScope.launch {
                    repository.delete(contact)
                    Toast.makeText(
                        this@ContactDetailActivity,
                        R.string.contact_deleted,
                        Toast.LENGTH_SHORT
                    ).show()
                    finish()
                }
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }
}
