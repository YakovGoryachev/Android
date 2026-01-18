package com.example.courseworkandroid

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.courseworkandroid.databinding.ActivityLoginBinding
import com.example.courseworkandroid.repository.MusicRepository
import com.example.courseworkandroid.utils.UserSession
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {
    private lateinit var binding: ActivityLoginBinding
    private lateinit var repository: MusicRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        repository = MusicRepository(this)

        binding.loginButton.setOnClickListener {
            val email = binding.emailInput.text.toString()
            val password = binding.passwordInput.text.toString()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Введите email и пароль", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            lifecycleScope.launch {
                val user = repository.getUserByEmail(email)
                if (user == null) {
                    Toast.makeText(this@LoginActivity, "Пользователь не найден", Toast.LENGTH_SHORT).show()
                    return@launch
                }

                if (user.password != password) {
                    Toast.makeText(this@LoginActivity, "Неверный пароль", Toast.LENGTH_SHORT).show()
                    return@launch
                }

                UserSession.saveUser(this@LoginActivity, user.id, user.email)

                Toast.makeText(this@LoginActivity, "Вход выполнен", Toast.LENGTH_SHORT).show()
                
                finish()
            }
        }

        binding.googleButton.setOnClickListener {
            Toast.makeText(this, "Вход через Google не реализован", Toast.LENGTH_SHORT).show()
        }

        binding.appleButton.setOnClickListener {
            Toast.makeText(this, "Вход через Apple не реализован", Toast.LENGTH_SHORT).show()
        }

        binding.registerLink.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }
}
