package com.vartis.app.domain.intent

import com.vartis.app.domain.model.IntentAttribute

/**
 * Deterministically merges newly interpreted attributes into the existing
 * attribute set.
 *
 * Merge semantics:
 * - New keys are added.
 * - Existing keys are replaced by the latest values.
 * - Attribute ordering is preserved where possible.
 *
 * No AI or probabilistic reasoning happens here.
 */
internal object IntentAttributeMerger {

    fun merge(
        existing: List<IntentAttribute>,
        incoming: List<IntentAttribute>,
    ): List<IntentAttribute> {
        if (incoming.isEmpty()) return existing

        val merged = existing.toMutableList()

        incoming.forEach { newAttribute ->
            val index = merged.indexOfFirst { it.key == newAttribute.key }

            if (index >= 0) {
                merged[index] = newAttribute
            } else {
                merged += newAttribute
            }
        }

        return merged
    }
}