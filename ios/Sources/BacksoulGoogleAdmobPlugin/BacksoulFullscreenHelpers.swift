import Foundation
import UIKit
import Capacitor
import GoogleMobileAds

// MARK: - Interstitial

final class BacksoulInterstitialHelper: NSObject, FullScreenContentDelegate {
    weak var plugin: CAPPlugin?
    private var interstitial: InterstitialAd?

    func loadInterstitial(_ call: CAPPluginCall) {
        let id = call.getString("adUnitId") ?? ""
        if id.isEmpty {
            call.reject("adUnitId required")
            return
        }
        InterstitialAd.load(with: id, request: Request(), completionHandler: { [weak self] ad, error in
            guard let self = self else { return }
            if let error = error {
                self.plugin?.notifyListeners("interstitialFailedToLoad", data: [
                    "code": 0,
                    "message": error.localizedDescription
                ])
                call.reject(error.localizedDescription)
                return
            }
            guard let ad = ad else {
                call.reject("No ad")
                return
            }
            self.interstitial = ad
            ad.fullScreenContentDelegate = self
            self.plugin?.notifyListeners("interstitialLoaded", data: [:])
            call.resolve()
        })
    }

    func showInterstitial(_ call: CAPPluginCall) {
        guard let vc = plugin?.bridge?.viewController, let ad = interstitial else {
            call.reject("Interstitial not loaded")
            return
        }
        DispatchQueue.main.async {
            ad.present(from: vc)
            call.resolve()
        }
    }

    func adDidDismissFullScreenContent(_ ad: FullScreenPresentingAd) {
        interstitial = nil
        plugin?.notifyListeners("interstitialDismissed", data: [:])
    }
}

// MARK: - Rewarded

final class BacksoulRewardedHelper: NSObject, FullScreenContentDelegate {
    weak var plugin: CAPPlugin?
    private var rewarded: RewardedAd?

    func loadRewarded(_ call: CAPPluginCall) {
        let id = call.getString("adUnitId") ?? ""
        if id.isEmpty {
            call.reject("adUnitId required")
            return
        }
        RewardedAd.load(with: id, request: Request(), completionHandler: { [weak self] ad, error in
            guard let self = self else { return }
            if let error = error {
                self.plugin?.notifyListeners("rewardedFailedToLoad", data: [
                    "code": 0,
                    "message": error.localizedDescription
                ])
                call.reject(error.localizedDescription)
                return
            }
            guard let ad = ad else {
                call.reject("No ad")
                return
            }
            self.rewarded = ad
            ad.fullScreenContentDelegate = self
            self.plugin?.notifyListeners("rewardedLoaded", data: [:])
            call.resolve()
        })
    }

    func showRewarded(_ call: CAPPluginCall) {
        guard let vc = plugin?.bridge?.viewController, let ad = rewarded else {
            call.reject("Rewarded not loaded")
            return
        }
        DispatchQueue.main.async {
            ad.present(from: vc, userDidEarnRewardHandler: {
                let r = ad.adReward
                self.plugin?.notifyListeners("rewardedEarned", data: [
                    "type": r.type,
                    "amount": r.amount
                ])
            })
            call.resolve()
        }
    }

    func adDidDismissFullScreenContent(_ ad: FullScreenPresentingAd) {
        rewarded = nil
        plugin?.notifyListeners("rewardedDismissed", data: [:])
    }
}

// MARK: - Rewarded interstitial

final class BacksoulRewardedInterstitialHelper: NSObject, FullScreenContentDelegate {
    weak var plugin: CAPPlugin?
    private var rewardedInterstitial: RewardedInterstitialAd?

    func loadRewardedInterstitial(_ call: CAPPluginCall) {
        let id = call.getString("adUnitId") ?? ""
        if id.isEmpty {
            call.reject("adUnitId required")
            return
        }
        RewardedInterstitialAd.load(with: id, request: Request(), completionHandler: { [weak self] ad, error in
            guard let self = self else { return }
            if let error = error {
                self.plugin?.notifyListeners("rewardedInterstitialFailedToLoad", data: [
                    "code": 0,
                    "message": error.localizedDescription
                ])
                call.reject(error.localizedDescription)
                return
            }
            guard let ad = ad else {
                call.reject("No ad")
                return
            }
            self.rewardedInterstitial = ad
            ad.fullScreenContentDelegate = self
            self.plugin?.notifyListeners("rewardedInterstitialLoaded", data: [:])
            call.resolve()
        })
    }

    func showRewardedInterstitial(_ call: CAPPluginCall) {
        guard let vc = plugin?.bridge?.viewController, let ad = rewardedInterstitial else {
            call.reject("Rewarded interstitial not loaded")
            return
        }
        DispatchQueue.main.async {
            ad.present(from: vc, userDidEarnRewardHandler: {
                let r = ad.adReward
                self.plugin?.notifyListeners("rewardedInterstitialEarned", data: [
                    "type": r.type,
                    "amount": r.amount
                ])
            })
            call.resolve()
        }
    }

    func adDidDismissFullScreenContent(_ ad: FullScreenPresentingAd) {
        rewardedInterstitial = nil
        plugin?.notifyListeners("rewardedInterstitialDismissed", data: [:])
    }
}

// MARK: - App open

final class BacksoulAppOpenHelper: NSObject, FullScreenContentDelegate {
    weak var plugin: CAPPlugin?
    private var appOpen: AppOpenAd?

    func loadAppOpen(_ call: CAPPluginCall) {
        let id = call.getString("adUnitId") ?? ""
        if id.isEmpty {
            call.reject("adUnitId required")
            return
        }
        AppOpenAd.load(
            with: id,
            request: Request(),
            completionHandler: { [weak self] ad, error in
                guard let self = self else { return }
                if let error = error {
                    self.plugin?.notifyListeners("appOpenFailedToLoad", data: [
                        "code": 0,
                        "message": error.localizedDescription
                    ])
                    call.reject(error.localizedDescription)
                    return
                }
                guard let ad = ad else {
                    call.reject("No ad")
                    return
                }
                self.appOpen = ad
                ad.fullScreenContentDelegate = self
                self.plugin?.notifyListeners("appOpenLoaded", data: [:])
                call.resolve()
            }
        )
    }

    func showAppOpen(_ call: CAPPluginCall) {
        guard let vc = plugin?.bridge?.viewController, let ad = appOpen else {
            call.reject("App open not loaded")
            return
        }
        DispatchQueue.main.async {
            ad.present(from: vc)
            call.resolve()
        }
    }

    func adDidDismissFullScreenContent(_ ad: FullScreenPresentingAd) {
        appOpen = nil
        plugin?.notifyListeners("appOpenDismissed", data: [:])
    }
}
