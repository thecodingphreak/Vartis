package com.vartis.app.demo.sources

import com.vartis.app.domain.source.Institution
import com.vartis.app.domain.source.InstitutionDirectory

/**
 * A small, hand-written stand-in for the real source registry.
 *
 * DEMO DATA: nothing here is fetched or verified live. It exists so the
 * UI can show what "institution + official source" looks like before the
 * real registry and verification pipeline are built.
 */
object DemoInstitutionDirectory : InstitutionDirectory {

    val all: List<Institution> = listOf(
        Institution(
            name = "IIT Madras",
            category = "Institute of National Importance",
            sourceName = "IIT Madras — Admissions",
            sourceUrl = "https://www.iitm.ac.in/admissions",
            aliases = listOf("iit madras", "iitm", "iit-m", "iit m"),
        ),
        Institution(
            name = "IIT Bombay",
            category = "Institute of National Importance",
            sourceName = "IIT Bombay — Academic Office",
            sourceUrl = "https://www.iitb.ac.in",
            aliases = listOf("iit bombay", "iitb", "iit-b"),
        ),
        Institution(
            name = "IIT Delhi",
            category = "Institute of National Importance",
            sourceName = "IIT Delhi — Admissions",
            sourceUrl = "https://home.iitd.ac.in",
            aliases = listOf("iit delhi", "iitd", "iit-d"),
        ),
        Institution(
            name = "JEE Advanced",
            category = "National entrance examination",
            sourceName = "JEE (Advanced) official portal",
            sourceUrl = "https://jeeadv.ac.in",
            aliases = listOf("jee advanced", "jee adv"),
        ),
        Institution(
            name = "JEE Main",
            category = "National Testing Agency",
            sourceName = "NTA — JEE Main",
            sourceUrl = "https://jeemain.nta.nic.in",
            aliases = listOf("jee main", "jee mains"),
        ),
        Institution(
            name = "GATE",
            category = "Graduate Aptitude Test in Engineering",
            sourceName = "GATE official portal",
            sourceUrl = "https://gate2026.iitg.ac.in",
            aliases = listOf("gate"),
        ),
        Institution(
            name = "UPSC",
            category = "Union Public Service Commission",
            sourceName = "UPSC — Examination notices",
            sourceUrl = "https://upsc.gov.in",
            aliases = listOf("upsc", "union public service commission", "civil services"),
        ),
        Institution(
            name = "National Scholarship Portal",
            category = "Government of India scholarship portal",
            sourceName = "NSP — Notices",
            sourceUrl = "https://scholarships.gov.in",
            aliases = listOf("nsp", "national scholarship portal", "national scholarship"),
        ),
        Institution(
            name = "NEET UG",
            category = "National Testing Agency",
            sourceName = "NTA — NEET (UG)",
            sourceUrl = "https://neet.nta.nic.in",
            aliases = listOf("neet", "neet ug"),
        ),
        Institution(
            name = "CBSE",
            category = "Central Board of Secondary Education",
            sourceName = "CBSE — Circulars & notices",
            sourceUrl = "https://www.cbse.gov.in",
            aliases = listOf("cbse"),
        ),
        Institution(
            name = "SSC",
            category = "Staff Selection Commission",
            sourceName = "SSC — Notices",
            sourceUrl = "https://ssc.gov.in",
            aliases = listOf("ssc", "staff selection commission"),
        ),
        Institution(
            name = "CAT (IIMs)",
            category = "Common Admission Test",
            sourceName = "CAT official portal",
            sourceUrl = "https://iimcat.ac.in",
            aliases = listOf("iim cat", "cat"),
        ),
    )

    private val patterns: List<Pair<Institution, List<Regex>>> = all.map { institution ->
        institution to (institution.aliases + institution.name.lowercase())
            .distinct()
            .map { alias -> Regex("\\b${Regex.escape(alias)}\\b") }
    }

    /** Returns the first directory entry mentioned anywhere in [text]. */
    override fun find(text: String): Institution? {
        val normalized = text.lowercase()
        return patterns.firstOrNull { (_, regexes) -> regexes.any { it.containsMatchIn(normalized) } }?.first
    }
}
