package com.example.arofansecret.ui.home

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.util.TypedValue
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import com.example.arofansecret.R
import com.example.arofansecret.api.ApiClient
import com.example.arofansecret.api.Movie
import com.example.arofansecret.auth.AuthActivity
import com.example.arofansecret.auth.UserRole
import com.example.arofansecret.ui.adapter.HeroSliderAdapter
import com.example.arofansecret.ui.adapter.MovieAdapter
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.launch

class HomeFragment : Fragment(R.layout.fragment_home) {

    private val sliderHandler = Handler(Looper.getMainLooper())
    private var heroMovies = listOf<Movie>()
    private lateinit var heroPager: ViewPager2
    private lateinit var heroDots: LinearLayout
    private lateinit var heroTitle: TextView
    private lateinit var heroGenres: TextView

    companion object {
        private const val SLIDE_INTERVAL = 2000L
        private const val HERO_COUNT = 5
    }

    private val sliderRunnable = object : Runnable {
        override fun run() {
            if (heroMovies.isEmpty()) return
            val next = (heroPager.currentItem + 1) % heroMovies.size
            heroPager.setCurrentItem(next, true)
            sliderHandler.postDelayed(this, SLIDE_INTERVAL)
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        heroPager   = view.findViewById(R.id.heroPager)
        heroDots    = view.findViewById(R.id.heroDots)
        heroTitle   = view.findViewById(R.id.txtHeroTitle)
        heroGenres  = view.findViewById(R.id.txtHeroGenres)

        val greeting  = view.findViewById<TextView>(R.id.txtGreeting)
        val recycler  = view.findViewById<RecyclerView>(R.id.movieRecycler)
        val logoutBtn = view.findViewById<MaterialButton>(R.id.logoutBtn)

        // Role
        val pref = requireContext().getSharedPreferences("arofan_secret", Context.MODE_PRIVATE)
        val role = UserRole.valueOf(pref.getString("role", UserRole.GUEST.name)!!)
        greeting.text = if (role == UserRole.ADMIN) "Halo Arofan 👋" else "Halo Tamu 👋"

        // RecyclerView horizontal
        recycler.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)

        // Logout
        logoutBtn.setOnClickListener {
            pref.edit().clear().apply()
            startActivity(Intent(requireContext(), AuthActivity::class.java))
            requireActivity().finish()
        }

        // Fetch
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val response = ApiClient.api.getPopularMovies("3593e4b9d26b7bf803a2d635fa9d0887")
                Log.d("TMDB", "Total: ${response.results.size}")

                heroMovies = response.results.take(HERO_COUNT)

                // Setup pager
                heroPager.adapter = HeroSliderAdapter(heroMovies)

                // Buat dots manual
                setupDots(heroMovies.size, 0)

                // Info awal
                updateHeroInfo(0)

                // Listener page change
                heroPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
                    override fun onPageSelected(position: Int) {
                        updateHeroInfo(position)
                        setupDots(heroMovies.size, position)
                        sliderHandler.removeCallbacks(sliderRunnable)
                        sliderHandler.postDelayed(sliderRunnable, SLIDE_INTERVAL)
                    }
                })

                sliderHandler.postDelayed(sliderRunnable, SLIDE_INTERVAL)

                // Card list
                recycler.adapter = MovieAdapter(response.results)

            } catch (e: Exception) {
                Log.e("TMDB", "Error: ${e.message}")
            }
        }
    }

    /** Buat dot bulat manual — lebih reliable dari TabLayout untuk kasus ini */
    private fun setupDots(count: Int, activeIndex: Int) {
        heroDots.removeAllViews()
        val ctx = requireContext()
        val sizePx = TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP, 7f, ctx.resources.displayMetrics
        ).toInt()
        val marginPx = TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP, 3f, ctx.resources.displayMetrics
        ).toInt()

        for (i in 0 until count) {
            val dot = ImageView(ctx)
            val params = LinearLayout.LayoutParams(sizePx, sizePx).apply {
                setMargins(marginPx, 0, marginPx, 0)
            }
            dot.layoutParams = params
            dot.setBackgroundResource(
                if (i == activeIndex) R.drawable.dot_active else R.drawable.dot_inactive
            )
            heroDots.addView(dot)
        }
    }

    private fun updateHeroInfo(position: Int) {
        if (heroMovies.isEmpty()) return
        val movie = heroMovies[position]
        heroTitle.text  = movie.title
        heroGenres.text = "Rilis: ${movie.release_date.take(4)}  •  Popular  •  Trending"
    }

    override fun onPause() {
        super.onPause()
        sliderHandler.removeCallbacks(sliderRunnable)
    }

    override fun onResume() {
        super.onResume()
        if (heroMovies.isNotEmpty())
            sliderHandler.postDelayed(sliderRunnable, SLIDE_INTERVAL)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        sliderHandler.removeCallbacks(sliderRunnable)
    }
}