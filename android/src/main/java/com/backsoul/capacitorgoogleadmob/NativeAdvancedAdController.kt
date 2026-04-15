package com.backsoul.capacitorgoogleadmob

import android.app.Activity
import android.os.Handler
import android.os.Looper
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.RatingBar
import android.widget.TextView
import com.getcapacitor.JSObject
import com.getcapacitor.Plugin
import com.getcapacitor.PluginCall
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdLoader
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.VideoController
import com.google.android.gms.ads.VideoOptions
import com.google.android.gms.ads.nativead.MediaView
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdOptions
import com.google.android.gms.ads.nativead.NativeAdView

internal class NativeAdvancedAdController(private val plugin: Plugin) {

    private val mainHandler = Handler(Looper.getMainLooper())
    private var currentNativeAd: NativeAd? = null
    private var overlayContainer: FrameLayout? = null

    fun showNativeAdvanced(call: PluginCall) {
        val adUnitId = call.getString("adUnitId") ?: run {
            call.reject("adUnitId is required")
            return
        }
        val marginBottomDp = call.getInt("marginBottom", 92) ?: 92
        val activity = plugin.activity ?: run {
            call.reject("no activity")
            return
        }

        activity.runOnUiThread {
            clearInternal(activity)
        }

        val adLoader =
            AdLoader.Builder(activity, adUnitId)
                .forNativeAd { nativeAd ->
                    mainHandler.post {
                        if (activity.isFinishing) {
                            nativeAd.destroy()
                            call.reject("activity finishing")
                            return@post
                        }
                        attachLoadedAd(activity, nativeAd, marginBottomDp)
                        call.resolve()
                    }
                }
                .withAdListener(
                    object : AdListener() {
                        override fun onAdFailedToLoad(error: LoadAdError) {
                            mainHandler.post {
                                call.reject(
                                    "Native ad failed: code=${error.code} message=${error.message}"
                                )
                            }
                        }
                    }
                )
                .withNativeAdOptions(
                    NativeAdOptions.Builder()
                        .setVideoOptions(VideoOptions.Builder().setStartMuted(true).build())
                        .build()
                )
                .build()

        adLoader.loadAd(AdRequest.Builder().build())
    }

    fun hideNativeAdvanced() {
        val activity = plugin.activity ?: return
        activity.runOnUiThread {
            clearInternal(activity)
        }
    }

    fun clearOnDestroy(activity: Activity) {
        clearInternal(activity)
    }

    private fun clearInternal(activity: Activity) {
        overlayContainer?.let { container ->
            val root = activity.findViewById<FrameLayout>(android.R.id.content)
            root.removeView(container)
        }
        overlayContainer = null
        currentNativeAd?.destroy()
        currentNativeAd = null
    }

    private fun attachLoadedAd(activity: Activity, nativeAd: NativeAd, marginBottomDp: Int) {
        clearInternal(activity)
        currentNativeAd = nativeAd

        val inflater = activity.layoutInflater
        val adView = inflater.inflate(R.layout.backsoul_native_ad_unified, null) as NativeAdView
        populateNativeAdView(nativeAd, adView)

        val marginPx = dpToPx(activity, marginBottomDp)
        val root = activity.findViewById<FrameLayout>(android.R.id.content)
        val container = FrameLayout(activity).apply {
            layoutParams =
                FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT,
                    FrameLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    gravity = Gravity.BOTTOM
                    bottomMargin = marginPx
                }
            addView(adView)
        }
        overlayContainer = container
        root.addView(container)

        emitHeightWhenLaidOut(adView)
    }

    private fun emitHeightWhenLaidOut(adView: NativeAdView) {
        adView.viewTreeObserver.addOnGlobalLayoutListener(
            object : android.view.ViewTreeObserver.OnGlobalLayoutListener {
                override fun onGlobalLayout() {
                    adView.viewTreeObserver.removeOnGlobalLayoutListener(this)
                    val h = adView.height
                    if (h > 0) {
                        val payload = JSObject()
                        payload.put("heightPx", h)
                        plugin.notifyListeners("nativeAdvancedHeightChanged", payload)
                    }
                }
            }
        )
        adView.post {
            val h = adView.height
            if (h > 0) {
                val payload = JSObject()
                payload.put("heightPx", h)
                plugin.notifyListeners("nativeAdvancedHeightChanged", payload)
            }
        }
    }

    private fun populateNativeAdView(nativeAd: NativeAd, nativeAdView: NativeAdView) {
        val mediaView = nativeAdView.findViewById<MediaView>(R.id.ad_media)
        val headline = nativeAdView.findViewById<TextView>(R.id.ad_headline)
        val body = nativeAdView.findViewById<TextView>(R.id.ad_body)
        val cta = nativeAdView.findViewById<Button>(R.id.ad_call_to_action)
        val icon = nativeAdView.findViewById<ImageView>(R.id.ad_app_icon)
        val price = nativeAdView.findViewById<TextView>(R.id.ad_price)
        val stars = nativeAdView.findViewById<RatingBar>(R.id.ad_stars)
        val store = nativeAdView.findViewById<TextView>(R.id.ad_store)
        val advertiser = nativeAdView.findViewById<TextView>(R.id.ad_advertiser)

        nativeAdView.mediaView = mediaView
        nativeAdView.headlineView = headline
        nativeAdView.bodyView = body
        nativeAdView.callToActionView = cta
        nativeAdView.iconView = icon
        nativeAdView.priceView = price
        nativeAdView.starRatingView = stars
        nativeAdView.storeView = store
        nativeAdView.advertiserView = advertiser

        headline.text = nativeAd.headline
        nativeAd.mediaContent?.let { mediaView.setMediaContent(it) }

        if (nativeAd.body == null) {
            body.visibility = View.INVISIBLE
        } else {
            body.visibility = View.VISIBLE
            body.text = nativeAd.body
        }

        if (nativeAd.callToAction == null) {
            cta.visibility = View.INVISIBLE
        } else {
            cta.visibility = View.VISIBLE
            cta.text = nativeAd.callToAction
        }

        if (nativeAd.icon == null) {
            icon.visibility = View.GONE
        } else {
            icon.setImageDrawable(nativeAd.icon?.drawable)
            icon.visibility = View.VISIBLE
        }

        if (nativeAd.price == null) {
            price.visibility = View.INVISIBLE
        } else {
            price.visibility = View.VISIBLE
            price.text = nativeAd.price
        }

        if (nativeAd.store == null) {
            store.visibility = View.INVISIBLE
        } else {
            store.visibility = View.VISIBLE
            store.text = nativeAd.store
        }

        if (nativeAd.starRating == null) {
            stars.visibility = View.INVISIBLE
        } else {
            stars.rating = nativeAd.starRating!!.toFloat()
            stars.visibility = View.VISIBLE
        }

        if (nativeAd.advertiser == null) {
            advertiser.visibility = View.INVISIBLE
        } else {
            advertiser.text = nativeAd.advertiser
            advertiser.visibility = View.VISIBLE
        }

        nativeAdView.setNativeAd(nativeAd)

        val mediaContent = nativeAd.mediaContent
        val vc = mediaContent?.videoController
        if (vc != null && mediaContent.hasVideoContent()) {
            vc.videoLifecycleCallbacks =
                object : VideoController.VideoLifecycleCallbacks() {
                    override fun onVideoEnd() {
                        super.onVideoEnd()
                    }
                }
        }
    }

    private fun dpToPx(activity: Activity, dp: Int): Int {
        return TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            dp.toFloat(),
            activity.resources.displayMetrics
        ).toInt()
    }
}
