package com.vartis.app.domain.source

/** An institution together with the official source Vartis would watch for it. */
data class Institution(
    val name: String,
    val category: String,
    val sourceName: String,
    val sourceUrl: String,
    val aliases: List<String>,
)

/**
 * Looks up institutions and their official sources. Today the only
 * implementation is the hand-written demo registry; a real, verified
 * registry can replace it without touching the domain or UI.
 */
interface InstitutionDirectory {
    /** Returns the first known institution mentioned anywhere in [text]. */
    fun find(text: String): Institution?
}
