package com.iksirrafi.game.ads

import android.app.Activity

/**
 * Reklam sağlayıcı arayüzü. AdMob eklenirken yalnızca bu arayüzün yeni bir
 * uygulaması yazılır; oyun motoru reklamlardan habersizdir.
 */
interface AdProvider {
    val isRewardedAvailable: Boolean

    fun showRewarded(activity: Activity, onReward: () -> Unit)

    /** Yalnızca iki seviye arasında çağrılır; [onClosed] her durumda çalışmalıdır. */
    fun showInterstitial(onClosed: () -> Unit)
}

object NoAds : AdProvider {
    override val isRewardedAvailable = false
    override fun showRewarded(activity: Activity, onReward: () -> Unit) = Unit
    override fun showInterstitial(onClosed: () -> Unit) = onClosed()
}
