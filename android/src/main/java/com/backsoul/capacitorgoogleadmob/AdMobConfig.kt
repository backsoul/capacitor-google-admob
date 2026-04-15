package com.backsoul.capacitorgoogleadmob

import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.RequestConfiguration

internal object AdMobConfig {
    var testDeviceIds: List<String> = emptyList()

    fun applyFromInitialize(testIds: List<String>?) {
        testDeviceIds = testIds ?: emptyList()
        if (testDeviceIds.isNotEmpty()) {
            MobileAds.setRequestConfiguration(
                RequestConfiguration.Builder().setTestDeviceIds(testDeviceIds).build()
            )
        }
    }

    fun buildRequest(isTesting: Boolean): AdRequest {
        val b = AdRequest.Builder()
        return b.build()
    }
}
