package ru.victoriazabelina.playlistmaker

import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import java.text.SimpleDateFormat
import java.util.Locale

class TrackViewHolder(view: View) : RecyclerView.ViewHolder(view) {

    private val trackName: TextView = view.findViewById(R.id.track_name)
    private val artistName: TextView = view.findViewById(R.id.artist_name)
    private val trackTime: TextView = view.findViewById(R.id.track_time)
    private val artwork: ImageView = view.findViewById(R.id.artwork)

    fun bind(model: Track) {
        trackName.text = model.trackName
        artistName.text = model.artistName
        trackTime.text = SimpleDateFormat("mm:ss", Locale.getDefault()).format(model.trackTimeMillis.toLongOrNull())

        Glide.with(itemView)
            .load(model.artworkUrl100)
            .placeholder(R.drawable.ic_placeholder)
            .centerCrop()
            .transform(RoundedCorners(16)) //закругление иконок
            .into(artwork)
    }
}