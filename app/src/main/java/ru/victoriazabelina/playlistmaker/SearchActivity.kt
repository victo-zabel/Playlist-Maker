package ru.victoriazabelina.playlistmaker

import android.content.Context
import android.os.Bundle
import android.os.PersistableBundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.ImageView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.core.widget.doOnTextChanged
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class SearchActivity : AppCompatActivity() {

    private var searchText: String = TEXT
    private lateinit var input: EditText

    private val tracks = ArrayList<Track>()
    private val trackAdapter = TrackAdapter(tracks)
    private lateinit var  recyclerView : RecyclerView
    private lateinit var placeholderEmpty : View
    private lateinit var placeholderBadConnect : View

    private var lastSearchRequest: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_search)
        enableEdgeToEdge()

        recyclerView = findViewById(R.id.recyclerView)
        placeholderEmpty = findViewById(R.id.placeholderEmptySearch)
        placeholderBadConnect = findViewById(R.id.placeholderBadNetwork)
        input = findViewById(R.id.input_edit_text)

        input.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                val query = input.text.toString().trim()
                if (query.isNotEmpty()){
                    lastSearchRequest = query
                    searchTrack(query)
                }
                true
            }
            false
        }

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = trackAdapter


        val backButton = findViewById<View>(R.id.btn_back)
        backButton.setOnClickListener {
            finish()
        }

        val updateButton = findViewById<View>(R.id.btn_update)
        updateButton.setOnClickListener {
            if (lastSearchRequest.isNotEmpty()){
                searchTrack(lastSearchRequest)
            }
        }

        input = findViewById(R.id.input_edit_text)
        val clearButton = findViewById<ImageView>(R.id.clear_icon)

        clearButton.setOnClickListener {
            input.setText("")
            val inputMethodManager = getSystemService(INPUT_METHOD_SERVICE) as? InputMethodManager
            inputMethodManager?.hideSoftInputFromWindow(input.windowToken, 0)
        }

        input.doOnTextChanged { text, _, _, _ ->
            clearButton.isVisible = !text.isNullOrEmpty()
            searchText = text?.toString() ?: TEXT
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(SEARCH_TEXT_KEY, searchText)
    }

    override fun onRestoreInstanceState(savedInstanceState: Bundle) {
        super.onRestoreInstanceState(savedInstanceState)
        searchText = savedInstanceState.getString(SEARCH_TEXT_KEY, TEXT)
        input.setText(searchText)
    }

    companion object {
        private const val SEARCH_TEXT_KEY = "SEARCH_TEXT"
        private const val TEXT = ""
    }

    private val retrofit = Retrofit.Builder()
        .baseUrl("https://itunes.apple.com/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val songsApiService = retrofit.create(SongApi::class.java)

    private fun showTracks() {
        recyclerView.visibility = View.VISIBLE
        placeholderEmpty.visibility = View.GONE
        placeholderBadConnect.visibility = View.GONE
    }

    private fun showEmptyPlaceholder() {
        recyclerView.visibility = View.GONE
        placeholderEmpty.visibility = View.VISIBLE
        placeholderBadConnect.visibility = View.GONE
    }

    private fun showErrorPlaceholder() {
        recyclerView.visibility = View.GONE
        placeholderEmpty.visibility = View.GONE
        placeholderBadConnect.visibility = View.VISIBLE
    }
    private fun searchTrack(query: String) {
        songsApiService.search(query).enqueue(object : Callback<TrackResponse> {
            override fun onResponse(
                call: Call<TrackResponse?>,
                response: Response<TrackResponse?>
            ) {
                if (response.isSuccessful) {
                    tracks.clear()

                    if (response.body()?.results?.isNotEmpty() == true) {
                        tracks.addAll(response.body()?.results!!)
                        trackAdapter.notifyDataSetChanged()
                    }

                    if (tracks.isEmpty()) {
                        showEmptyPlaceholder()
                    } else {
                        showTracks()
                    }

                } else {
                    showErrorPlaceholder()
                }
            }

            override fun onFailure(call: Call<TrackResponse?>, t: Throwable) {
                tracks.clear()
                trackAdapter.notifyDataSetChanged()
                showErrorPlaceholder()
            }
        })
    }
}
