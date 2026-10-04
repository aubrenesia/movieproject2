package com.example.movieproject

import android.annotation.SuppressLint
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.codepath.asynchttpclient.AsyncHttpClient
import com.codepath.asynchttpclient.callback.JsonHttpResponseHandler
import com.example.movieproject.databinding.ActivityMainBinding
import kotlinx.serialization.json.Json
import okhttp3.Headers

fun createJson() = Json {
    isLenient = true
    ignoreUnknownKeys = true
    useAlternativeNames = false
}

private const val TAG = "PeopleMain/"
const val BASE_URL = "https://api.themoviedb.org/3"
const val PROFILE_BASE_URL = "https://image.tmdb.org/t/p/w185"
const val PROFILE_LARGE_BASE_URL = "https://image.tmdb.org/t/p/w500"
private const val PEOPLE_URL = "$BASE_URL/trending/person/week?api_key=a07e22bc18f5cb106bfe4cc1f83ad8ed&language=en-US"

class MainActivity : AppCompatActivity() {
    private lateinit var peopleRecyclerView: RecyclerView
    private lateinit var binding: ActivityMainBinding

    // Create people list
    private val people = mutableListOf<Person>()


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        val view = binding.root
        setContentView(view)

        peopleRecyclerView = findViewById(R.id.people)

        // Set up PersonAdapter with people
        val personAdapter = PersonAdapter(this, people)
        peopleRecyclerView.adapter = personAdapter


        peopleRecyclerView.layoutManager = LinearLayoutManager(this).also {
            val dividerItemDecoration = DividerItemDecoration(this, it.orientation)
            peopleRecyclerView.addItemDecoration(dividerItemDecoration)
        }

        val client = AsyncHttpClient()
        client.get(PEOPLE_URL, object : JsonHttpResponseHandler() {
            override fun onFailure(
                statusCode: Int,
                headers: Headers?,
                response: String?,
                throwable: Throwable?
            ) {
                Log.e(TAG, "Failed to fetch trending people: $statusCode")
                Toast.makeText(this@MainActivity, R.string.load_error, Toast.LENGTH_LONG).show()
            }

            @SuppressLint("NotifyDataSetChanged")
            override fun onSuccess(statusCode: Int, headers: Headers, json: JSON) {
                Log.i(TAG, "Successfully fetched trending people: $json")
                try {
                    // Create the ParsedJSON
                    val parsedJson = createJson().decodeFromString(
                        PersonResponse.serializer(),
                        json.jsonObject.toString()
                    )

                    // Save and reload the screen
                    parsedJson.results?.let { list ->
                        people.addAll(list)

                        // Notify the adapter that the dataset has changed
                        personAdapter.notifyDataSetChanged()
                    }

                } catch (e: Exception) {
                    Log.e(TAG, "Exception: $e")
                }
            }

        })
    }
}