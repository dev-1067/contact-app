package com.internship.contactapp

import android.content.Intent
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import androidx.test.core.app.ApplicationProvider
import com.google.android.material.chip.Chip
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton
import com.google.android.material.textfield.TextInputLayout
import com.internship.contactapp.data.local.ContactDatabase
import com.internship.contactapp.data.model.Contact
import com.internship.contactapp.ui.AddEditContactActivity
import com.internship.contactapp.ui.ContactDetailActivity
import com.internship.contactapp.ui.MainActivity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.SQLiteMode
import org.robolectric.shadows.ShadowLooper

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
@SQLiteMode(SQLiteMode.Mode.NATIVE)
class ContactEndToEndRobolectricTest {

    @After
    fun cleanupDb() {
        ContactDatabase.resetInstanceForTesting()
    }

    @Test
    fun mainFabLaunchesAddContactActivity() {
        val activity = Robolectric.buildActivity(MainActivity::class.java).setup().get()
        activity.findViewById<ExtendedFloatingActionButton>(R.id.fabAddContact).performClick()

        val started = shadowOf(activity).nextStartedActivity
        assertNotNull(started)
        assertEquals(AddEditContactActivity::class.java.name, started.component?.className)
    }

    @Test
    fun addContactValidatesAndSavesToRoom() = runBlocking {
        val activity = Robolectric.buildActivity(AddEditContactActivity::class.java).setup().get()
        val saveBtn = activity.findViewById<Button>(R.id.btnSaveContact)

        // Blank fields show validation errors
        saveBtn.performClick()
        assertNotNull(activity.findViewById<TextInputLayout>(R.id.tilName).error)
        assertNotNull(activity.findViewById<TextInputLayout>(R.id.tilPhone).error)

        // Fill valid contact details
        activity.findViewById<EditText>(R.id.etName).setText("Vikram Rao")
        activity.findViewById<EditText>(R.id.etPhone).setText("+91 98111 22333")
        activity.findViewById<EditText>(R.id.etEmail).setText("vikram@example.com")
        activity.findViewById<EditText>(R.id.etCompany).setText("Mobile Team")
        activity.findViewById<Chip>(R.id.chipGroupWork).isChecked = true
        saveBtn.performClick()

        ShadowLooper.runUiThreadTasksIncludingDelayedTasks()
        Thread.sleep(400)

        val db = ContactDatabase.getDatabase(ApplicationProvider.getApplicationContext())
        val all = db.contactDao().getAllContactsFlow().first()
        assertTrue(all.any { it.name == "Vikram Rao" && it.groupName == "Work" })
    }

    @Test
    fun contactDetailLaunchesDialSmsEmailAndShareIntents() = runBlocking {
        val db = ContactDatabase.getDatabase(ApplicationProvider.getApplicationContext())
        val id = db.contactDao().insertContact(
            Contact(
                name = "Neha Kapoor",
                phone = "+91 98765 00001",
                email = "neha@example.com",
                company = "QA Lead",
                groupName = "Work"
            )
        )

        val intent = Intent(ApplicationProvider.getApplicationContext(), ContactDetailActivity::class.java)
            .putExtra(ContactDetailActivity.EXTRA_CONTACT_ID, id)
        val detail = Robolectric.buildActivity(ContactDetailActivity::class.java, intent).setup().get()
        ShadowLooper.runUiThreadTasksIncludingDelayedTasks()
        Thread.sleep(300)
        ShadowLooper.runUiThreadTasksIncludingDelayedTasks()

        // Dial intent
        detail.findViewById<Button>(R.id.btnDetailCall).performClick()
        val dialIntent = shadowOf(detail).nextStartedActivity
        assertEquals(Intent.ACTION_DIAL, dialIntent.action)
        assertEquals("tel:+919876500001", dialIntent.data.toString())

        // SMS intent
        detail.findViewById<Button>(R.id.btnDetailMessage).performClick()
        val smsIntent = shadowOf(detail).nextStartedActivity
        assertEquals(Intent.ACTION_SENDTO, smsIntent.action)
        assertEquals("smsto:+919876500001", smsIntent.data.toString())

        // Email intent
        detail.findViewById<ImageButton>(R.id.btnDetailEmail).performClick()
        val emailIntent = shadowOf(detail).nextStartedActivity
        assertEquals(Intent.ACTION_SENDTO, emailIntent.action)
        assertEquals("mailto:neha@example.com", emailIntent.data.toString())

        // Share intent
        detail.findViewById<Button>(R.id.btnDetailShare).performClick()
        val shareChooser = shadowOf(detail).nextStartedActivity
        assertEquals(Intent.ACTION_CHOOSER, shareChooser.action)
    }
}
