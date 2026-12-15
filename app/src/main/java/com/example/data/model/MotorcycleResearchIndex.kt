package com.example.data.model

import java.net.URLEncoder

/**
 * Source-linked, per-model research records for the 115-bike catalog.
 * Only individual facts with a cited model/year reference are populated here.
 * Photos and sound URLs are discovery searches until a specific asset is reviewed.
 */
internal object MotorcycleResearchIndex {
    private val catalogIds = setOf(
${catalogText}
    )

    private val researchedSheets = mapOf(
${entries.join(",
")}
    )

${helper}
}
