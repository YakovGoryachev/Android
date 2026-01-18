package com.example.courseworkandroid.ui.adapters

import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.courseworkandroid.data.Artist
import com.example.courseworkandroid.databinding.ItemArtistBinding
import com.example.courseworkandroid.ui.activities.ArtistActivity
import com.example.courseworkandroid.utils.ImageLoader

class ArtistsAdapter(
    private var artists: List<Artist>
) : RecyclerView.Adapter<ArtistsAdapter.ArtistViewHolder>() {

    class ArtistViewHolder(val binding: ItemArtistBinding) : RecyclerView.ViewHolder(binding.root)

    fun updateArtists(newArtists: List<Artist>) {
        artists = newArtists
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ArtistViewHolder {
        val binding = ItemArtistBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ArtistViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ArtistViewHolder, position: Int) {
        val artist = artists[position]
        holder.binding.artistName.text = artist.name
        holder.binding.artistFollowers.visibility = android.view.View.GONE
        holder.binding.verifiedBadge.visibility = if (artist.isVerified) android.view.View.VISIBLE else android.view.View.GONE
        
        ImageLoader.loadArtistCover(
            holder.binding.artistImage,
            artist.firstTrackFilepath,
            artist.firstTrackFileUrl
        )
        
        holder.itemView.setOnClickListener {
            val intent = Intent(holder.itemView.context, ArtistActivity::class.java)
            intent.putExtra("artist_id", artist.id)
            holder.itemView.context.startActivity(intent)
        }
    }

    override fun getItemCount() = artists.size
}
