package com.backsoul.capacitorgoogleadmob

import com.getcapacitor.JSObject
import com.getcapacitor.Plugin
import com.getcapacitor.PluginCall
import com.getcapacitor.PluginMethod
import com.getcapacitor.annotation.CapacitorPlugin
import com.google.android.gms.ads.MobileAds

@CapacitorPlugin(name = "BacksoulGoogleAdmob")
class BacksoulGoogleAdmobPlugin : Plugin() {

    private val banner = BannerAdController(this)
    private val fullScreen = FullScreenAdController(this)
    private val nativeAdvanced = NativeAdvancedAdController(this)

    /** Controllers are not Plugin subclasses; Capacitor 8 keeps [notifyListeners] protected. */
    internal fun emit(eventName: String, payload: JSObject = JSObject()) {
        notifyListeners(eventName, payload)
    }

    @PluginMethod
    fun initialize(call: PluginCall) {
        val testArr = call.getArray("testDeviceIds")
        val ids = mutableListOf<String>()
        if (testArr != null) {
            for (i in 0 until testArr.length()) {
                try {
                    ids.add(testArr.getString(i))
                } catch (_: Exception) {
                }
            }
        }
        AdMobConfig.applyFromInitialize(ids)
        MobileAds.initialize(context) { }
        call.resolve()
    }

    @PluginMethod
    fun showBanner(call: PluginCall) {
        banner.showBanner(call)
    }

    @PluginMethod
    fun hideBanner(call: PluginCall) {
        banner.hideBanner()
        call.resolve()
    }

    @PluginMethod
    fun removeBanner(call: PluginCall) {
        banner.removeBanner()
        call.resolve()
    }

    @PluginMethod
    fun loadInterstitial(call: PluginCall) {
        fullScreen.loadInterstitial(call)
    }

    @PluginMethod
    fun showInterstitial(call: PluginCall) {
        fullScreen.showInterstitial(call)
    }

    @PluginMethod
    fun loadRewarded(call: PluginCall) {
        fullScreen.loadRewarded(call)
    }

    @PluginMethod
    fun showRewarded(call: PluginCall) {
        fullScreen.showRewarded(call)
    }

    @PluginMethod
    fun loadRewardedInterstitial(call: PluginCall) {
        fullScreen.loadRewardedInterstitial(call)
    }

    @PluginMethod
    fun showRewardedInterstitial(call: PluginCall) {
        fullScreen.showRewardedInterstitial(call)
    }

    @PluginMethod
    fun loadAppOpen(call: PluginCall) {
        fullScreen.loadAppOpen(call)
    }

    @PluginMethod
    fun showAppOpen(call: PluginCall) {
        fullScreen.showAppOpen(call)
    }

    @PluginMethod
    fun showNativeAdvanced(call: PluginCall) {
        nativeAdvanced.showNativeAdvanced(call)
    }

    @PluginMethod
    fun hideNativeAdvanced(call: PluginCall) {
        nativeAdvanced.hideNativeAdvanced()
        call.resolve()
    }

    override fun handleOnDestroy() {
        activity?.let { nativeAdvanced.clearOnDestroy(it) }
        super.handleOnDestroy()
    }
}
