package com.example.arofansecret.ui.login

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.arofansecret.MainActivity
import com.example.arofansecret.R
import com.example.arofansecret.auth.UserRole
import com.google.android.material.textfield.TextInputEditText

class LoginFragment : Fragment(R.layout.fragment_login) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val username = view.findViewById<TextInputEditText>(R.id.username)
        val password = view.findViewById<TextInputEditText>(R.id.password)
        val loginBtn = view.findViewById<Button>(R.id.loginBtn)

        val pref = requireContext().getSharedPreferences("arofan_secret", Context.MODE_PRIVATE)

        loginBtn.setOnClickListener {

            val user = username.text.toString()
            val pass = password.text.toString()

            when {

                user == "arofan" && pass == "1234" -> {

                    pref.edit()
                        .putBoolean("isLoggedIn", true)
                        .putString("role", UserRole.ADMIN.name)
                        .apply()

                    openMain()
                }

                user == "tamu" && pass == "tamu" -> {

                    pref.edit()
                        .putBoolean("isLoggedIn", true)
                        .putString("role", UserRole.GUEST.name)
                        .apply()

                    openMain()
                }

                else -> {

                    Toast.makeText(
                        requireContext(),
                        "Login gagal",
                        Toast.LENGTH_SHORT
                    ).show()

                }
            }
        }
    }

    private fun openMain() {
        startActivity(Intent(requireContext(), MainActivity::class.java))
        requireActivity().finish()
    }
}