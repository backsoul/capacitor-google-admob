package com.backsoul.capacitorgoogleadmob

import android.view.Gravity
import android.view.ViewGroup
import android.widget.FrameLayout
import com.getcapacitor.JSObject
import com.getcapacitor.PluginCall
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError

internal class BannerAdController(private val plugin: BacksoulGoogleAdmobPlugin) {

    private var adView: AdView? = null
    private var container: FrameLayout? = null

    fun showBanner(call: PluginCall) {
        val activity = plugin.activity ?: run {
            call.reject("No activity")
            return
        }
        val adUnitId = call.getString("adUnitId") ?: run {
            call.reject("adUnitId required")
            return
        }
        val position = call.getString("position", "BOTTOM_CENTER") ?: "BOTTOM_CENTER"
        val marginDp = call.getInt("margin", 0) ?: 0
        val adSizeStr = call.getString("adSize", "ADAPTIVE_BANNER") ?: "ADAPTIVE_BANNER"
        val isTesting = call.getBoolean("isTesting", false) == true

        activity.runOnUiThread {
            removeBannerInternal()
            val ctx = activity.applicationContext
            val density = ctx.resources.displayMetrics.density
            val widthPx = ctx.resources.displayMetrics.widthPixels

            val av = AdView(ctx)
            av.adUnitId = adUnitId
            when (adSizeStr) {
                "ADAPTIVE_BANNER" -> av.setAdSize(
                    AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(ctx, (widthPx / density).toInt())
                )
                "BANNER" -> av.setAdSize(AdSize.BANNER)
                "LARGE_BANNER" -> av.setAdSize(AdSize.LARGE_BANNER)
                "MEDIUM_RECTANGLE" -> av.setAdSize(AdSize.MEDIUM_RECTANGLE)
                "FULL_BANNER" -> av.setAdSize(AdSize.FULL_BANNER)
                "LEADERBOARD" -> av.setAdSize(AdSize.LEADERBOARD)
                else -> av.setAdSize(
                    AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(ctx, (widthPx / density).toInt())
                )
            }

            val marginPx = (marginDp * density).toInt()
            val lp = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT
            )
            when (position) {
                "TOP_CENTER" -> {
                    lp.gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
                    lp.topMargin = marginPx
                }
                "CENTER" -> {
                    lp.gravity = Gravity.CENTER
                }
                else -> {
                    lp.gravity = Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
                    lp.bottomMargin = marginPx
                }
            }

            val wrap = FrameLayout(activity)
            wrap.layoutParams = lp
            wrap.addView(av)

            val root = activity.findViewById<ViewGroup>(android.R.id.content)
            root.addView(wrap)

            adView = av
            container = wrap

            av.adListener =
                object : AdListener() {
                    override fun onAdLoaded() {
                        val size = av.adSize ?: return
                        val dm = activity.resources.displayMetrics
                        val w = (size.getWidthInPixels(activity) / dm.density).toInt()
                        val h = (size.getHeightInPixels(activity) / dm.density).toInt()
                        val o = JSObject()
                        o.put("width", w)
                        o.put("height", h)
                        plugin.emit("bannerSizeChanged", o)
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        // no-op; could emit event
                    }
                }

            val req = if (isTesting) AdRequest.Builder().build() else AdMobConfig.buildRequest(false)
            av.loadAd(req)
            call.resolve()
        }
    }

    fun hideBanner() {
        plugin.activity?.runOnUiThread {
            adView?.visibility = android.view.View.GONE
        }
    }

    fun removeBanner() {
        plugin.activity?.runOnUiThread {
            removeBannerInternal()
        }
    }

    private fun removeBannerInternal() {
        container?.removeAllViews()
        adView?.destroy()
        adView = null
        val c = container
        container = null
        c?.let { (it.parent as? ViewGroup)?.removeView(it) }
    }
}
