package com.iksirrafi.core

/** Reklam zamanlaması. Etkin bulmaca sırasında asla reklam gösterilmez. */
object AdPolicy {
    const val INTERSTITIAL_EVERY = 4
    const val FIRST_ELIGIBLE_LEVEL = 8

    fun shouldShowInterstitial(completedLevel: Int, completedSinceLast: Int): Boolean =
        completedLevel >= FIRST_ELIGIBLE_LEVEL && completedSinceLast >= INTERSTITIAL_EVERY
}
