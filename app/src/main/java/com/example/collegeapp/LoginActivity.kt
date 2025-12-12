package com.example.collegeapp

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    private lateinit var db: CollegeDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        db = CollegeDatabase.getDatabase(this)

        lifecycleScope.launch {
            val dao = db.teacherDao()
            if (dao.getAllTeachers().isEmpty()) {
                dao.insertTeacher(Teacher("Админ (Приёмная)", "a", "1"))
                dao.insertTeacher(Teacher("Иванов И.И. (Препод)", "t", "2"))
                dao.insertTeacher(Teacher("Петров А.С. (Студент)", "s", "3"))
            }
        }

        val email = findViewById<EditText>(R.id.editEmail)
        val password = findViewById<EditText>(R.id.editPassword)
        val spinnerRole = findViewById<Spinner>(R.id.spinnerRole)
        val loginBtn = findViewById<Button>(R.id.buttonLogin)

        loginBtn.setOnClickListener {
            val e = email.text.toString().trim()
            val p = password.text.toString().trim()
            val selectedRole = spinnerRole.selectedItem.toString()



            lifecycleScope.launch {
                val user = db.teacherDao().login(e, p)

                if (user != null) {
                    val allowed = when (selectedRole) {
                        "Приёмная комиссия" -> e == "a"
                        "Преподаватель" -> e == "t"
                        "Студент" -> e == "s"
                        else -> false
                    }

                    if (!allowed) {
                        Toast.makeText(this@LoginActivity, "Этот пользователь не может входить в режиме '$selectedRole'", Toast.LENGTH_SHORT).show()
                        return@launch
                    }

                    getSharedPreferences("session", Context.MODE_PRIVATE).edit()
                        .putString("email", e)
                        .putString("role", selectedRole)
                        .putBoolean("isLoggedIn", true)
                        .apply()

                    startActivity(Intent(this@LoginActivity, MainActivity::class.java))
                    finish()
                } else {
                    Toast.makeText(this@LoginActivity, "Неверный email или пароль", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}


