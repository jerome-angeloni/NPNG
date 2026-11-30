package com.npng.app.data

/**
 * One exercise (also called a workout) of the catalogue.
 *
 * @param id stable identifier, 1-based, also encoded in the asset file names.
 * @param name display name.
 * @param thumbnail path inside `assets/` of the 192x192 WebP used in lists,
 *   or `null` when no picture is available yet.
 * @param image path inside `assets/` of the full-size JPEG used by the session
 *   screen, or `null` when no picture is available yet.
 */
data class Exercise(
    val id: Int,
    val name: String,
    val thumbnail: String? = null,
    val image: String? = null,
)
