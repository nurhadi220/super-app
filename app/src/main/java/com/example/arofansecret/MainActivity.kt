package com.example.arofansecret

import android.content.Context
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.arofansecret.auth.UserRole
import com.example.arofansecret.ui.book.BookFragment
import com.example.arofansecret.ui.download.DownloadFragment
import com.example.arofansecret.ui.home.HomeFragment
import com.example.arofansecret.ui.search.SearchFragment
import com.example.arofansecret.ui.secret.SecretFragment
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNav)

        // ── Cek role: tampilkan menu secret hanya untuk ADMIN ──────────────
        val pref = getSharedPreferences("arofan_secret", Context.MODE_PRIVATE)
        val role = UserRole.valueOf(pref.getString("role", UserRole.GUEST.name)!!)
        val isAdmin = role == UserRole.ADMIN

        bottomNav.menu.findItem(R.id.nav_secret)?.isVisible = isAdmin

        // ── Load fragment awal ─────────────────────────────────────────────
        if (savedInstanceState == null) {
            loadFragment(HomeFragment())
            bottomNav.selectedItemId = R.id.nav_home
        }

        // ── Listener navigasi ──────────────────────────────────────────────
        bottomNav.setOnItemSelectedListener { item ->
            val fragment: Fragment = when (item.itemId) {
                R.id.nav_home     -> HomeFragment()
                R.id.nav_search   -> SearchFragment()
                R.id.nav_book     -> BookFragment()
                R.id.nav_download -> DownloadFragment()
                R.id.nav_secret   -> SecretFragment()
                else              -> HomeFragment()
            }
            loadFragment(fragment)
            true
        }
    }

    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.mainContainer, fragment)
            .commit()
    }
}