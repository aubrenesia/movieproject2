package com.example.movieproject

import androidx.annotation.Keep
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Create a data class for the response
@Keep
@Serializable
data class PersonResponse(
    @SerialName("results")
    val results: List<Person>? = null
)


// Implement remaining keys of the Person data class
@Keep
@Serializable
data class Person(
    @SerialName("id")
    val id: Int? = null,
    @SerialName("name")
    val name: String? = null,
    @SerialName("known_for_department")
    val knownForDepartment: String? = null,
    @SerialName("profile_path")
    val profilePath: String? = null,
    @SerialName("popularity")
    val popularity: Double? = null
) : java.io.Serializable {
    val imageUrl: String
        get() = if (profilePath.isNullOrEmpty()) "" else PROFILE_BASE_URL + profilePath

    val largeImageUrl: String
        get() = if (profilePath.isNullOrEmpty()) "" else PROFILE_LARGE_BASE_URL + profilePath
}



@Keep
@Serializable
data class PersonDetailsResponse(
    @SerialName("biography")
    val biography: String? = null,
    @SerialName("combined_credits")
    val combinedCredits: CombinedCredits? = null
) {
    val knownFor: String
        get() {
            val credits = (combinedCredits?.cast.orEmpty() + combinedCredits?.crew.orEmpty())
            return credits.sortedByDescending { it.popularity ?: 0.0 }
                .mapNotNull { it.displayTitle }
                .distinct()
                .take(5)
                .joinToString(", ")
        }
}

@Keep
@Serializable
data class CombinedCredits(
    @SerialName("cast")
    val cast: List<Credit>? = null,
    @SerialName("crew")
    val crew: List<Credit>? = null
)

@Keep
@Serializable
data class Credit(
    @SerialName("title")
    val title: String? = null,
    @SerialName("name")
    val name: String? = null,
    @SerialName("popularity")
    val popularity: Double? = null
) {
    val displayTitle: String?
        get() = title?.takeIf { it.isNotEmpty() } ?: name?.takeIf { it.isNotEmpty() }
}