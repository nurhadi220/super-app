package com.example.arofansecret.ui.book

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import com.example.arofansecret.R
import com.example.arofansecret.ui.web.WebActivity

class BookFragment : Fragment(R.layout.fragment_book) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val cardLk21 = view.findViewById<View>(R.id.cardMovie)
        val cardAnime = view.findViewById<View>(R.id.cardAnime)
        val cardManga = view.findViewById<View>(R.id.cardManga)

        cardLk21.setOnClickListener {
            openWeb(" ")
        }

        cardAnime.setOnClickListener {
            openWeb(" ")
        }

        cardManga.setOnClickListener {
            openWeb(" ")
        }
    }

    private fun openWeb(url: String) {
        val intent = Intent(requireContext(), WebActivity::class.java)
        intent.putExtra("url", url)
        startActivity(intent)
    }
}