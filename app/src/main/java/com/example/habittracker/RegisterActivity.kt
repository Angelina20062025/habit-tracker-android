package com.example.habittracker

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.habittracker.network.ApiService.RegisterRequest
import com.example.habittracker.network.RetrofitClient
import kotlinx.coroutines.launch

class RegisterActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        val etUsername = findViewById<EditText>(R.id.etRegUsername)
        val etEmail = findViewById<EditText>(R.id.etRegEmail)
        val etPassword = findViewById<EditText>(R.id.etRegPassword)
        val etFirstName = findViewById<EditText>(R.id.etRegFirstName)
        val etLastName = findViewById<EditText>(R.id.etRegLastName)
        val btnRegister = findViewById<Button>(R.id.btnRegister)

        btnRegister.setOnClickListener {
            val username = etUsername.text.toString().trim()
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()
            val firstName = etFirstName.text.toString().trim()
            val lastName = etLastName.text.toString().trim()

            if (username.isBlank() || email.isBlank() || password.isBlank() || firstName.isBlank()) {
                Toast.makeText(this, "Заполните обязательные поля", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (username.length < 3) {
                Toast.makeText(this, "Логин должен быть от 3 символов", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (password.length < 6) {
                Toast.makeText(this, "Пароль должен быть от 6 символов", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            lifecycleScope.launch {
                try {
                    val response = RetrofitClient.apiService.register(
                        RegisterRequest(username, email, password, firstName, lastName)
                    )
                    if (response.isSuccessful) {
                        Toast.makeText(this@RegisterActivity, "Успешно! Теперь войдите", Toast.LENGTH_SHORT).show()
                        finish()
                    } else if (response.code() == 400) {
                        val errorText = response.errorBody()?.string() ?: "Ошибка регистрации"
                        Toast.makeText(this@RegisterActivity, errorText, Toast.LENGTH_LONG).show()
                    } else {
                        Toast.makeText(this@RegisterActivity, "Ошибка: ${response.code()}", Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                    Toast.makeText(this@RegisterActivity, "Сервер недоступен", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}