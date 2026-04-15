import Foundation
import UIKit
import Capacitor
import GoogleMobileAds

/// Banner (anchored to safe area).
final class BacksoulBannerHelper: NSObject, BannerViewDelegate {
    weak var plugin: CAPPlugin?
    private var bannerView: BannerView?
    private var adPosition: String = "BOTTOM_CENTER"
    private var margin: CGFloat = 0

    func showBanner(_ call: CAPPluginCall) {
        guard let vc = plugin?.bridge?.viewController else {
            call.reject("No view controller")
            return
        }
        let adUnitId = call.getString("adUnitId") ?? ""
        if adUnitId.isEmpty {
            call.reject("adUnitId required")
            return
        }
        adPosition = call.getString("position", "BOTTOM_CENTER") ?? "BOTTOM_CENTER"
        margin = CGFloat(call.getInt("margin") ?? 0)
        let adSizeStr = call.getString("adSize", "ADAPTIVE_BANNER") ?? "ADAPTIVE_BANNER"

        DispatchQueue.main.async {
            self.removeBannerInternal(from: vc)
            let frame = vc.view.frame.inset(by: vc.view.safeAreaInsets)
            let bannerSize: AdSize
            switch adSizeStr {
            case "BANNER": bannerSize = AdSizeBanner
            case "LARGE_BANNER": bannerSize = AdSizeLargeBanner
            case "FULL_BANNER": bannerSize = AdSizeFullBanner
            case "LEADERBOARD": bannerSize = AdSizeLeaderboard
            case "MEDIUM_RECTANGLE": bannerSize = AdSizeMediumRectangle
            case "SMART_BANNER": bannerSize = kGADAdSizeSmartBannerPortrait
            default:
                bannerSize = currentOrientationAnchoredAdaptiveBanner(width: frame.size.width)
            }

            let bv = BannerView(adSize: bannerSize)
            bv.adUnitID = adUnitId
            bv.rootViewController = vc
            bv.delegate = self
            bv.translatesAutoresizingMaskIntoConstraints = false
            bv.tag = 0xBACC0A01
            self.bannerView = bv
            bv.load(Request())
            call.resolve()
        }
    }

    func hideBanner() {
        guard let vc = plugin?.bridge?.viewController else { return }
        DispatchQueue.main.async {
            vc.view.viewWithTag(0xBACC0A01)?.isHidden = true
        }
    }

    func removeBanner() {
        guard let vc = plugin?.bridge?.viewController else { return }
        DispatchQueue.main.async {
            self.removeBannerInternal(from: vc)
        }
    }

    private func removeBannerInternal(from vc: UIViewController) {
        bannerView?.delegate = nil
        if let v = vc.view.viewWithTag(0xBACC0A01) {
            v.removeFromSuperview()
        }
        bannerView = nil
    }

    func bannerViewDidReceiveAd(_ bannerView: BannerView) {
        guard let vc = plugin?.bridge?.viewController else { return }
        if bannerView.superview == nil {
            vc.view.addSubview(bannerView)
            let isTop = adPosition == "TOP_CENTER"
            let isCenter = adPosition == "CENTER"
            if isCenter {
                NSLayoutConstraint.activate([
                    bannerView.centerXAnchor.constraint(equalTo: vc.view.centerXAnchor),
                    bannerView.centerYAnchor.constraint(equalTo: vc.view.centerYAnchor)
                ])
            } else {
                NSLayoutConstraint.activate([
                    NSLayoutConstraint(
                        item: bannerView,
                        attribute: isTop ? .top : .bottom,
                        relatedBy: .equal,
                        toItem: vc.view.safeAreaLayoutGuide,
                        attribute: isTop ? .top : .bottom,
                        multiplier: 1,
                        constant: isTop ? margin : -margin
                    ),
                    bannerView.centerXAnchor.constraint(equalTo: vc.view.centerXAnchor)
                ])
            }
        }
        plugin?.notifyListeners("bannerSizeChanged", data: [
            "width": bannerView.frame.width,
            "height": bannerView.frame.height
        ])
    }

    func bannerView(_ bannerView: BannerView, didFailToReceiveAdWithError error: Error) {
        NSLog("[BacksoulGoogleAdmob] Banner failed: \(error.localizedDescription)")
    }
}
