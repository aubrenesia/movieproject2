package com.example.movieproject

import android.os.Bundle
import android.util.Log
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.IntentCompat
import com.bumptech.glide.Glide
import com.bumptech.glide.load.MultiTransformation
import com.bumptech.glide.load.resource.bitmap.FitCenter
import com.codepath.asynchttpclient.AsyncHttpClient
import com.codepath.asynchttpclient.callback.JsonHttpResponseHandler
import jp.wasabeef.glide.transformations.RoundedCornersTransformation
import okhttp3.Headers

private const val TAG = "PersonDetailActivity"
const val PERSON_EXTRA = "PERSON_EXTRA"

class DetailActivity : AppCompatActivity() {
    private lateinit var personNameTV: TextView
    private lateinit var personDepartmentTV: TextView
    private lateinit var personPopularityTV: TextView
    private lateinit var personKnownForTV: TextView
    private lateinit var personBiographyTV: TextView
    private lateinit var personImageIV: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail)

        // Find the remaining Views for the screen
        personNameTV = findViewById(R.id.personName)
        personDepartmentTV = findViewById(R.id.personDepartment)
        personPopularityTV = findViewById(R.id.personPopularity)
        personKnownForTV = findViewById(R.id.personKnownFor)
        personBiographyTV = findViewById(R.id.personBiography)
        personImageIV = findViewById(R.id.personImage)


        // Get the extra from the Intent
        val person = IntentCompat.getSerializableExtra(intent, PERSON_EXTRA, Person::class.java) as Person

        // Set the name, department and popularity information
        personNameTV.text = person.name
        personDepartmentTV.text = getString(R.string.department, person.knownForDepartment)
        personPopularityTV.text = getString(R.string.popularity, String.format("%.1f", person.popularity ?: 0.0))

        // Load the image using Glide
        val radius = 30
        val margin = 0
        Glide.with(this)
            .load(person.largeImageUrl)
            .placeholder(android.R.drawable.ic_menu_gallery)
            .transform(MultiTransformation(FitCenter(), RoundedCornersTransformation(radius, margin)))
            .into(personImageIV)


        personKnownForTV.text = getString(R.string.known_for, getString(R.string.loading))
        personBiographyTV.text = getString(R.string.loading)

        val client = AsyncHttpClient()
        client.get(
            "$BASE_URL/person/${person.id}?api_key=a07e22bc18f5cb106bfe4cc1f83ad8ed&language=en-US&append_to_response=combined_credits",
            object : JsonHttpResponseHandler() {
                override fun onFailure(
                    statusCode: Int,
                    headers: Headers?,
                    response: String?,
                    throwable: Throwable?
                ) {
                    Log.e(TAG, "Failed to fetch person details: $statusCode")
                    personKnownForTV.text = getString(R.string.known_for, "N/A")
                    personBiographyTV.text = getString(R.string.no_overview)
                }

                override fun onSuccess(statusCode: Int, headers: Headers, json: JSON) {
                    Log.i(TAG, "Successfully fetched person details: $json")
                    try {
                        val parsedJson = createJson().decodeFromString(
                            PersonDetailsResponse.serializer(),
                            json.jsonObject.toString()
                        )

                        personKnownForTV.text = getString(
                            R.string.known_for,
                            parsedJson.knownFor.ifEmpty { "N/A" }
                        )
                        personBiographyTV.text =
                            parsedJson.biography?.ifEmpty { null } ?: getString(R.string.no_overview)

                    } catch (e: Exception) {
                        Log.e(TAG, "Exception: $e", e)
                        personKnownForTV.text = getString(R.string.known_for, "N/A")
                        personBiographyTV.text = getString(R.string.no_overview)
                    }
                }

            })
    }
}