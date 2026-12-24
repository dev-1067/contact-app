package com.internship.contactapp.ui

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.internship.contactapp.R
import com.internship.contactapp.data.local.ContactDatabase
import com.internship.contactapp.data.model.Contact
import com.internship.contactapp.data.repository.ContactRepository
import com.internship.contactapp.databinding.ActivityAddEditContactBinding
import com.internship.contactapp.util.ContactUtils
import kotlinx.coroutines.launch

class AddEditContactActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_CONTACT_ID = "extra_contact_id"
        private const val NEW_CONTACT_ID = -1L
    }

    private lateinit var binding: ActivityAddEditContactBinding
    private lateinit var repository: ContactRepository
    private var existingContact: Contact? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddEditContactBinding.inflate(layoutInflater)
        setContentView(binding.root)

        repository = ContactRepository(ContactDatabase.getDatabase(this).contactDao())
        binding.editToolbar.setNavigationOnClickListener { finish() }

        val contactId = intent.getLongExtra(EXTRA_CONTACT_ID, NEW_CONTACT_ID)
        if (contactId != NEW_CONTACT_ID) {
            binding.editToolbar.title = getString(R.string.edit_contact)
            loadContact(contactId)
        } else {
            binding.editToolbar.title = getString(R.string.add_contact)
        }

        binding.btnSaveContact.setOnClickListener {
            validateAndSave()
        }
    }

    private fun loadContact(contactId: Long) {
        lifecycleScope.launch {
            val contact = repository.getContactById(contactId) ?: run {
                finish()
                return@launch
            }
            existingContact = contact
            binding.etName.setText(contact.name)
            binding.etPhone.setText(contact.phone)
            binding.etEmail.setText(contact.email)
            binding.etCompany.setText(contact.company)
            binding.etNotes.setText(contact.notes)
            binding.switchFavorite.isChecked = contact.isFavorite

            when (contact.groupName) {
                getString(R.string.filter_family) -> binding.chipGroupFamily.isChecked = true
                getString(R.string.filter_work) -> binding.chipGroupWork.isChecked = true
                getString(R.string.group_other) -> binding.chipGroupOther.isChecked = true
                else -> binding.chipGroupFriends.isChecked = true
            }
        }
    }

    private fun validateAndSave() {
        val name = binding.etName.text?.toString().orEmpty().trim()
        val phone = binding.etPhone.text?.toString().orEmpty().trim()
        val email = binding.etEmail.text?.toString().orEmpty().trim()
        val company = binding.etCompany.text?.toString().orEmpty().trim()
        val notes = binding.etNotes.text?.toString().orEmpty().trim()

        var valid = true
        if (!ContactUtils.isValidName(name)) {
            binding.tilName.error = getString(R.string.error_invalid_name)
            valid = false
        } else {
            binding.tilName.error = null
        }

        if (!ContactUtils.isValidPhone(phone)) {
            binding.tilPhone.error = getString(R.string.error_invalid_phone)
            valid = false
        } else {
            binding.tilPhone.error = null
        }

        if (!ContactUtils.isValidEmail(email)) {
            binding.tilEmail.error = getString(R.string.error_invalid_email)
            valid = false
        } else {
            binding.tilEmail.error = null
        }

        if (!valid) return

        val groupName = when (binding.chipGroupEditGroup.checkedChipId) {
            R.id.chipGroupFamily -> getString(R.string.filter_family)
            R.id.chipGroupWork -> getString(R.string.filter_work)
            R.id.chipGroupOther -> getString(R.string.group_other)
            else -> getString(R.string.filter_friends)
        }
        val isFav = binding.switchFavorite.isChecked
        val now = System.currentTimeMillis()

        lifecycleScope.launch {
            val current = existingContact
            if (current == null) {
                repository.insert(
                    Contact(
                        name = name,
                        phone = phone,
                        email = email,
                        company = company,
                        groupName = groupName,
                        notes = notes,
                        isFavorite = isFav,
                        createdAt = now,
                        updatedAt = now
                    )
                )
            } else {
                repository.update(
                    current.copy(
                        name = name,
                        phone = phone,
                        email = email,
                        company = company,
                        groupName = groupName,
                        notes = notes,
                        isFavorite = isFav,
                        updatedAt = now
                    )
                )
            }
            Toast.makeText(this@AddEditContactActivity, R.string.contact_saved, Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}
