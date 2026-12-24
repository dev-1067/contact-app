package com.internship.contactapp

import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.closeSoftKeyboard
import androidx.test.espresso.action.ViewActions.typeText
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.internship.contactapp.ui.MainActivity
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ContactUiTest {

    @get:Rule
    val activityRule = ActivityScenarioRule(MainActivity::class.java)

    @Test
    fun addNewContactDisplaysInList() {
        onView(withId(R.id.fabAddContact)).perform(click())
        onView(withId(R.id.etName)).perform(typeText("Alex Morgan"), closeSoftKeyboard())
        onView(withId(R.id.etPhone)).perform(typeText("9876543210"), closeSoftKeyboard())
        onView(withId(R.id.btnSaveContact)).perform(click())
        onView(withText("Alex Morgan")).check(matches(isDisplayed()))
    }
}
