package com.example.arofansecret.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.arofansecret.R
import com.example.arofansecret.api.Movie  // ✅ paket yang benar

class MovieAdapter(
    private val movies: List<Movie>
) : RecyclerView.Adapter<MovieAdapter.VH>() {

    companion object {
        private const val IMAGE_BASE = "https://image.tmdb.org/t/p/w500"
    }

    inner class VH(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imgPoster: ImageView = itemView.findViewById(R.id.imgPoster)
        val txtRank  : TextView  = itemView.findViewById(R.id.txtRank)
        val txtRating: TextView  = itemView.findViewById(R.id.txtRating)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_movie_card, parent, false)
        return VH(view)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val movie = movies[position]

        // Rank number (1, 2, 3, ...)
        holder.txtRank.text = (position + 1).toString()

        // Tampilkan tahun rilis (tidak ada voteAverage di model)
        // Contoh: "2024-07-15" → "2024"
        holder.txtRating.text = movie.release_date.take(4)

        // Poster image — gunakan poster_path (snake_case sesuai data class)
        val posterUrl = IMAGE_BASE + movie.poster_path
        Glide.with(holder.imgPoster)
            .load(posterUrl)
            .centerCrop()
            .placeholder(R.color.bg_main)
            .into(holder.imgPoster)
    }

    override fun getItemCount(): Int = movies.size
}