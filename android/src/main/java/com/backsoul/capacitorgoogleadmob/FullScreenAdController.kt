package com.backsoul.capacitorgoogleadmob

import com.getcapacitor.JSObject
import com.getcapacitor.PluginCall
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.OnUserEarnedRewardListener
import com.google.android.gms.ads.appopen.AppOpenAd
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.rewarded.RewardItem
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import com.google.android.gms.ads.rewardedinterstitial.RewardedInterstitialAd
import com.google.android.gms.ads.rewardedinterstitial.RewardedInterstitialAdLoadCallback

internal class FullScreenAdController(private val plugin: BacksoulGoogleAdmobPlugin) {

    private var interstitial: InterstitialAd? = null
    private var rewarded: RewardedAd? = null
    private var rewardedInterstitial: RewardedInterstitialAd? = null
    private var appOpen: AppOpenAd? = null

    fun loadInterstitial(call: PluginCall) {
        val activity = plugin.activity ?: run {
            call.reject("No activity")
            return
        }
        val adUnitId = call.getString("adUnitId") ?: run {
            call.reject("adUnitId required")
            return
        }
        val req = AdMobConfig.buildRequest(call.getBoolean("isTesting", false) == true)
        activity.runOnUiThread {
            InterstitialAd.load(
                activity,
                adUnitId,
                req,
                object : InterstitialAdLoadCallback() {
                    override fun onAdLoaded(ad: InterstitialAd) {
                        interstitial = ad
                        ad.fullScreenContentCallback =
                            object : FullScreenContentCallback() {
                                override fun onAdDismissedFullScreenContent() {
                                    interstitial = null
                                    plugin.emit("interstitialDismissed", JSObject())
                                }

                                override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                                    interstitial = null
                                }
                            }
                        plugin.emit("interstitialLoaded", JSObject())
                        call.resolve()
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        val o = JSObject()
                        o.put("code", error.code)
                        o.put("message", error.message)
                        plugin.emit("interstitialFailedToLoad", o)
                        call.reject(error.message ?: "load failed")
                    }
                }
            )
        }
    }

    fun showInterstitial(call: PluginCall) {
        val activity = plugin.activity ?: run {
            call.reject("No activity")
            return
        }
        val ad = interstitial
        if (ad == null) {
            call.reject("Interstitial not loaded")
            return
        }
        activity.runOnUiThread {
            ad.show(activity)
            call.resolve()
        }
    }

    fun loadRewarded(call: PluginCall) {
        val activity = plugin.activity ?: run {
            call.reject("No activity")
            return
        }
        val adUnitId = call.getString("adUnitId") ?: run {
            call.reject("adUnitId required")
            return
        }
        val req = AdMobConfig.buildRequest(call.getBoolean("isTesting", false) == true)
        activity.runOnUiThread {
            RewardedAd.load(
                activity,
                adUnitId,
                req,
                object : RewardedAdLoadCallback() {
                    override fun onAdLoaded(ad: RewardedAd) {
                        rewarded = ad
                        ad.fullScreenContentCallback =
                            object : FullScreenContentCallback() {
                                override fun onAdDismissedFullScreenContent() {
                                    rewarded = null
                                    plugin.emit("rewardedDismissed", JSObject())
                                }
                            }
                        plugin.emit("rewardedLoaded", JSObject())
                        call.resolve()
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        val o = JSObject()
                        o.put("code", error.code)
                        o.put("message", error.message)
                        plugin.emit("rewardedFailedToLoad", o)
                        call.reject(error.message ?: "load failed")
                    }
                }
            )
        }
    }

    fun showRewarded(call: PluginCall) {
        val activity = plugin.activity ?: run {
            call.reject("No activity")
            return
        }
        val ad = rewarded
        if (ad == null) {
            call.reject("Rewarded not loaded")
            return
        }
        activity.runOnUiThread {
            ad.show(
                activity,
                OnUserEarnedRewardListener { item: RewardItem ->
                    val o = JSObject()
                    o.put("type", item.type)
                    o.put("amount", item.amount)
                    plugin.emit("rewardedEarned", o)
                }
            )
            call.resolve()
        }
    }

    fun loadRewardedInterstitial(call: PluginCall) {
        val activity = plugin.activity ?: run {
            call.reject("No activity")
            return
        }
        val adUnitId = call.getString("adUnitId") ?: run {
            call.reject("adUnitId required")
            return
        }
        val req = AdMobConfig.buildRequest(call.getBoolean("isTesting", false) == true)
        activity.runOnUiThread {
            RewardedInterstitialAd.load(
                activity,
                adUnitId,
                req,
                object : RewardedInterstitialAdLoadCallback() {
                    override fun onAdLoaded(ad: RewardedInterstitialAd) {
                        rewardedInterstitial = ad
                        ad.fullScreenContentCallback =
                            object : FullScreenContentCallback() {
                                override fun onAdDismissedFullScreenContent() {
                                    rewardedInterstitial = null
                                    plugin.emit("rewardedInterstitialDismissed", JSObject())
                                }
                            }
                        plugin.emit("rewardedInterstitialLoaded", JSObject())
                        call.resolve()
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        val o = JSObject()
                        o.put("code", error.code)
                        o.put("message", error.message)
                        plugin.emit("rewardedInterstitialFailedToLoad", o)
                        call.reject(error.message ?: "load failed")
                    }
                }
            )
        }
    }

    fun showRewardedInterstitial(call: PluginCall) {
        val activity = plugin.activity ?: run {
            call.reject("No activity")
            return
        }
        val ad = rewardedInterstitial
        if (ad == null) {
            call.reject("Rewarded interstitial not loaded")
            return
        }
        activity.runOnUiThread {
            ad.show(
                activity,
                OnUserEarnedRewardListener { item: RewardItem ->
                    val o = JSObject()
                    o.put("type", item.type)
                    o.put("amount", item.amount)
                    plugin.emit("rewardedInterstitialEarned", o)
                }
            )
            call.resolve()
        }
    }

    fun loadAppOpen(call: PluginCall) {
        val activity = plugin.activity ?: run {
            call.reject("No activity")
            return
        }
        val adUnitId = call.getString("adUnitId") ?: run {
            call.reject("adUnitId required")
            return
        }
        val req = AdMobConfig.buildRequest(call.getBoolean("isTesting", false) == true)
        // Capacitor invoca @PluginMethod en el hilo CapacitorPlugins; AppOpenAd.load exige el main thread.
        activity.runOnUiThread {
            AppOpenAd.load(
                activity,
                adUnitId,
                req,
                object : AppOpenAd.AppOpenAdLoadCallback() {
                    override fun onAdLoaded(ad: AppOpenAd) {
                        appOpen = ad
                        ad.fullScreenContentCallback =
                            object : FullScreenContentCallback() {
                                override fun onAdDismissedFullScreenContent() {
                                    appOpen = null
                                    plugin.emit("appOpenDismissed", JSObject())
                                }
                            }
                        plugin.emit("appOpenLoaded", JSObject())
                        call.resolve()
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        val o = JSObject()
                        o.put("code", error.code)
                        o.put("message", error.message)
                        plugin.emit("appOpenFailedToLoad", o)
                        call.reject(error.message ?: "load failed")
                    }
                }
            )
        }
    }

    fun showAppOpen(call: PluginCall) {
        val activity = plugin.activity ?: run {
            call.reject("No activity")
            return
        }
        val ad = appOpen
        if (ad == null) {
            call.reject("App open not loaded")
            return
        }
        activity.runOnUiThread {
            ad.show(activity)
            call.resolve()
        }
    }
}
