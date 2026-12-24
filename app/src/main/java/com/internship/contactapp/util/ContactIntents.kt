package com.internship.contactapp.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.view.View
import com.google.android.material.snackbar.Snackbar
import com.internship.contactapp.R
import com.internship.contactapp.data.model.Contact

object ContactIntents {

    fun dialNumber(context: Context, anchorView: View, phone: String) {
        val callIntent = Intent(Intent.ACTION_DIAL, Uri.parse(ContactUtils.buildTelUriString(phone)))
        try {
            context.startActivity(callIntent)
        } catch (_: ActivityNotFoundException) {
            Snackbar.make(anchorView, R.string.no_dialer_app, Snackbar.LENGTH_SHORT).show()
        }
    }

    fun sendSms(context: Context, anchorView: View, phone: String, defaultBody: String = "") {
        val smsIntent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse(ContactUtils.buildSmsUriString(phone))
            if (defaultBody.isNotBlank()) {
                putExtra("sms_body", defaultBody)
            }
        }
        try {
            context.startActivity(smsIntent)
        } catch (_: ActivityNotFoundException) {
            Snackbar.make(anchorView, R.string.no_sms_app, Snackbar.LENGTH_SHORT).show()
        }
    }

    fun sendEmail(context: Context, anchorView: View, email: String) {
        val emailIntent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("mailto:${email.trim()}")
        }
        try {
            context.startActivity(emailIntent)
        } catch (_: ActivityNotFoundException) {
            Snackbar.make(anchorView, R.string.no_email_app, Snackbar.LENGTH_SHORT).show()
        }
    }

    fun shareContact(context: Context, contact: Contact) {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, contact.name)
            putExtra(Intent.EXTRA_TEXT, ContactUtils.buildShareContactText(contact))
        }
        context.startActivity(Intent.createChooser(sendIntent, context.getString(R.string.share_contact_via)))
    }
}
