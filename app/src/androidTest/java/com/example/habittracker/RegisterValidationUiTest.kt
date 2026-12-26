package com.example.habittracker

import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.typeText
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.rule.ActivityTestRule
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RegisterValidationUiTest {

    @get:Rule
    val activityRule = ActivityTestRule(RegisterActivity::class.java)

    @Test
    fun emptyFields_showValidationError() {
        onView(withId(R.id.btnRegister)).perform(click())
        onView(withId(R.id.etRegUsername)).check { view, _ ->
            if (!view.isShown) throw AssertionError("Экран регистрации закрылся при пустых полях")
        }
    }
}