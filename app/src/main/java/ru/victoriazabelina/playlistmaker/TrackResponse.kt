package ru.victoriazabelina.playlistmaker

data class TrackResponse(
    val resultCounts : Int,
    val results : List<Track>
)
