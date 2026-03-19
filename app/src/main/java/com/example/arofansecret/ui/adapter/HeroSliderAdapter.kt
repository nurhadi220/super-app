package com.example.arofansecret.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.arofansecret.R
import com.example.arofansecret.api.Movie

class HeroSliderAdapter(
    private val movies: List<Movie>
) : RecyclerView.Adapter<HeroSliderAdapter.VH>() {

    companion object {
        private const val IMAGE_BASE = "https://image.tmdb.org/t/p/w780"
    }

    inner class VH(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imgSlide: ImageView = itemView.findViewById(R.id.imgSlide)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_hero_slide, parent, false)
        return VH(view)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val movie = movies[position]
        val url = if (!movie.poster_path.isNullOrEmpty())
            IMAGE_BASE + movie.poster_path else null

        Glide.with(holder.imgSlide.context)
            .load(url)
            .centerCrop()
            .placeholder(R.color.bg_main)
            .error(R.color.bg_main)
            .into(holder.imgSlide)
    }

    override fun getItemCount(): Int = movies.size
}