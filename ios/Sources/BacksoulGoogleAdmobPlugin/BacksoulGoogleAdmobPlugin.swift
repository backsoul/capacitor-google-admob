import Foundation
import Capacitor
import GoogleMobileAds
import UIKit

@objc(BacksoulGoogleAdmobPlugin)
public class BacksoulGoogleAdmobPlugin: CAPPlugin, CAPBridgedPlugin {
    public let identifier = "BacksoulGoogleAdmobPlugin"
    public let jsName = "BacksoulGoogleAdmob"
    public let pluginMethods: [CAPPluginMethod] = [
        CAPPluginMethod(name: "initialize", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "showBanner", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "hideBanner", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "removeBanner", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "loadInterstitial", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "showInterstitial", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "loadRewarded", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "showRewarded", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "loadRewardedInterstitial", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "showRewardedInterstitial", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "loadAppOpen", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "showAppOpen", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "showNativeAdvanced", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "hideNativeAdvanced", returnType: CAPPluginReturnPromise)
    ]

    private let bannerHelper = BacksoulBannerHelper()
    private let interstitialHelper = BacksoulInterstitialHelper()
    private let rewardedHelper = BacksoulRewardedHelper()
    private let rewardedInterstitialHelper = BacksoulRewardedInterstitialHelper()
    private let appOpenHelper = BacksoulAppOpenHelper()
    private let nativeHelper = BacksoulNativeAdvancedHelper()

    public override func load() {
        bannerHelper.plugin = self
        interstitialHelper.plugin = self
        rewardedHelper.plugin = self
        rewardedInterstitialHelper.plugin = self
        appOpenHelper.plugin = self
        nativeHelper.plugin = self
    }

    @objc func initialize(_ call: CAPPluginCall) {
        if let ids = call.options["testDeviceIds"] as? [String], !ids.isEmpty {
            MobileAds.shared.requestConfiguration.testDeviceIdentifiers = ids
        }
        MobileAds.shared.start(completionHandler: nil)
        call.resolve()
    }

    @objc func showBanner(_ call: CAPPluginCall) {
        bannerHelper.showBanner(call)
    }

    @objc func hideBanner(_ call: CAPPluginCall) {
        bannerHelper.hideBanner()
        call.resolve()
    }

    @objc func removeBanner(_ call: CAPPluginCall) {
        bannerHelper.removeBanner()
        call.resolve()
    }

    @objc func loadInterstitial(_ call: CAPPluginCall) {
        interstitialHelper.loadInterstitial(call)
    }

    @objc func showInterstitial(_ call: CAPPluginCall) {
        interstitialHelper.showInterstitial(call)
    }

    @objc func loadRewarded(_ call: CAPPluginCall) {
        rewardedHelper.loadRewarded(call)
    }

    @objc func showRewarded(_ call: CAPPluginCall) {
        rewardedHelper.showRewarded(call)
    }

    @objc func loadRewardedInterstitial(_ call: CAPPluginCall) {
        rewardedInterstitialHelper.loadRewardedInterstitial(call)
    }

    @objc func showRewardedInterstitial(_ call: CAPPluginCall) {
        rewardedInterstitialHelper.showRewardedInterstitial(call)
    }

    @objc func loadAppOpen(_ call: CAPPluginCall) {
        appOpenHelper.loadAppOpen(call)
    }

    @objc func showAppOpen(_ call: CAPPluginCall) {
        appOpenHelper.showAppOpen(call)
    }

    @objc func showNativeAdvanced(_ call: CAPPluginCall) {
        nativeHelper.showNativeAdvanced(call)
    }

    @objc func hideNativeAdvanced(_ call: CAPPluginCall) {
        nativeHelper.hideNativeAdvanced()
        call.resolve()
    }
}
