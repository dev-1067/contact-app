package com.internship.contactapp.ui.adapter

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.internship.contactapp.R
import com.internship.contactapp.data.model.Contact
import com.internship.contactapp.databinding.ItemContactBinding
import com.internship.contactapp.util.ContactUtils
import kotlin.math.abs

class ContactAdapter(
    private val onContactClick: (Contact) -> Unit,
    private val onStarToggle: (Contact) -> Unit,
    private val onCallClick: (Contact) -> Unit,
    private val onMessageClick: (Contact) -> Unit
) : ListAdapter<Contact, ContactAdapter.ContactViewHolder>(ContactDiffCallback()) {

    private val avatarColors = listOf(
        R.color.avatar_blue,
        R.color.avatar_teal,
        R.color.avatar_indigo,
        R.color.avatar_amber,
        R.color.avatar_rose,
        R.color.avatar_emerald
    )

    inner class ContactViewHolder(private val binding: ItemContactBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(contact: Contact) {
            val context = binding.root.context
            binding.tvAvatarInitials.text = ContactUtils.getInitials(contact.name)
            val colorIndex = abs(contact.name.hashCode()) % avatarColors.size
            binding.tvAvatarInitials.backgroundTintList = ColorStateList.valueOf(
                ContextCompat.getColor(context, avatarColors[colorIndex])
            )

            binding.tvContactName.text = contact.name
            binding.tvContactPhone.text = contact.phone
            binding.tvContactGroup.text = if (contact.company.isNotBlank()) {
                "${contact.groupName} • ${contact.company}"
            } else {
                contact.groupName
            }

            binding.btnQuickStar.setImageResource(
                if (contact.isFavorite) R.drawable.ic_star_filled else R.drawable.ic_star_border
            )
            val starTint = if (contact.isFavorite) {
                ContextCompat.getColor(context, R.color.star_active)
            } else {
                ContextCompat.getColor(context, R.color.md_theme_onSurfaceVariant)
            }
            binding.btnQuickStar.setColorFilter(starTint)

            binding.cardContact.setOnClickListener { onContactClick(contact) }
            binding.btnQuickStar.setOnClickListener { onStarToggle(contact) }
            binding.btnQuickCall.setOnClickListener { onCallClick(contact) }
            binding.btnQuickMessage.setOnClickListener { onMessageClick(contact) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ContactViewHolder {
        val binding = ItemContactBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ContactViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ContactViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class ContactDiffCallback : DiffUtil.ItemCallback<Contact>() {
        override fun areItemsTheSame(oldItem: Contact, newItem: Contact): Boolean =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: Contact, newItem: Contact): Boolean =
            oldItem == newItem
    }
}
