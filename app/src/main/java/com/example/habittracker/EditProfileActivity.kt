package com.example.habittracker

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.habittracker.network.RetrofitClient
import com.example.habittracker.network.ApiService.UpdateProfileRequest
import kotlinx.coroutines.launch

class EditProfileActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_profile)

        val etFirstName = findViewById<EditText>(R.id.etEditFirstName)
        val etLastName = findViewById<EditText>(R.id.etEditLastName)
        val etEmail = findViewById<EditText>(R.id.etEditEmail)
        val btnSave = findViewById<Button>(R.id.btnSaveProfile)

        lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.getMyProfile()
                if (response.isSuccessful && response.body() != null) {
                    val profile = response.body()!!
                    etFirstName.setText(profile.firstName)
                    etLastName.setText(profile.lastName)
                    etEmail.setText(profile.email)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        btnSave.setOnClickListener {
            val firstName = etFirstName.text.toString().trim()
            val lastName = etLastName.text.toString().trim()
            val email = etEmail.text.toString().trim()

            if (firstName.isBlank() || email.isBlank()) {
                Toast.makeText(this, "Заполните имя и email", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            lifecycleScope.launch {
                try {
                    val response = RetrofitClient.apiService.updateProfile(
                        UpdateProfileRequest(firstName, lastName, email)
                    )
                    if (response.isSuccessful) {
                        Toast.makeText(this@EditProfileActivity, "Профиль обновлён", Toast.LENGTH_SHORT).show()
                        finish()
                    } else {
                        Toast.makeText(this@EditProfileActivity, "Ошибка: ${response.errorBody()?.string()}", Toast.LENGTH_LONG).show()
                    }
                } catch (e: Exception) {
                    Toast.makeText(this@EditProfileActivity, "Ошибка сети", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}