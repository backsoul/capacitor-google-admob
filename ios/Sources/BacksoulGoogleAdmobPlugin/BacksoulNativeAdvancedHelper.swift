import Foundation
import UIKit
import Capacitor
import GoogleMobileAds

/// Native Advanced overlay (bottom safe area).
final class BacksoulNativeAdvancedHelper: NSObject, NativeAdLoaderDelegate, NativeAdDelegate {
    weak var plugin: CAPPlugin?
    private var overlayContainer: UIView?
    private var nativeAdView: NativeAdView?
    private var currentNativeAd: NativeAd?
    private var adLoader: AdLoader?
    private var pendingCall: CAPPluginCall?
    private var pendingMarginBottom: CGFloat = 92
    private weak var pendingViewController: UIViewController?

    func showNativeAdvanced(_ call: CAPPluginCall) {
        guard let adUnitId = call.getString("adUnitId"), !adUnitId.isEmpty else {
            call.reject("adUnitId is required")
            return
        }
        let marginBottom = CGFloat(call.getInt("marginBottom") ?? 92)

        DispatchQueue.main.async {
            self.clearInternal()

            guard let vc = self.plugin?.bridge?.viewController else {
                call.reject("No view controller")
                return
            }

            let loader = AdLoader(
                adUnitID: adUnitId,
                rootViewController: vc,
                adTypes: [.native],
                options: nil
            )
            loader.delegate = self
            self.adLoader = loader
            self.pendingCall = call
            self.pendingMarginBottom = marginBottom
            self.pendingViewController = vc
            loader.load(Request())
        }
    }

    func hideNativeAdvanced() {
        DispatchQueue.main.async {
            self.clearInternal()
        }
    }

    private func clearInternal() {
        if let c = pendingCall {
            c.reject("cancelled")
        }
        overlayContainer?.removeFromSuperview()
        overlayContainer = nil
        nativeAdView = nil
        currentNativeAd = nil
        adLoader = nil
        pendingCall = nil
        pendingViewController = nil
    }

    private func emitHeight(_ view: UIView) {
        view.setNeedsLayout()
        view.layoutIfNeeded()
        let h = view.bounds.height
        let scale = UIScreen.main.scale
        let px = Int(ceil(h * scale))
        plugin?.notifyListeners("nativeAdvancedHeightChanged", data: ["heightPx": px])
    }

    private func buildNativeAdView() -> NativeAdView {
        let nav = NativeAdView()
        nav.backgroundColor = .white
        nav.translatesAutoresizingMaskIntoConstraints = false

        let stack = UIStackView()
        stack.axis = .vertical
        stack.spacing = 8
        stack.translatesAutoresizingMaskIntoConstraints = false
        nav.addSubview(stack)

        NSLayoutConstraint.activate([
            stack.topAnchor.constraint(equalTo: nav.topAnchor, constant: 8),
            stack.leadingAnchor.constraint(equalTo: nav.leadingAnchor, constant: 8),
            stack.trailingAnchor.constraint(equalTo: nav.trailingAnchor, constant: -8),
            stack.bottomAnchor.constraint(equalTo: nav.bottomAnchor, constant: -8)
        ])

        let row1 = UIStackView()
        row1.axis = .horizontal
        row1.spacing = 8
        row1.alignment = .top

        let iconView = UIImageView()
        iconView.translatesAutoresizingMaskIntoConstraints = false
        iconView.widthAnchor.constraint(equalToConstant: 40).isActive = true
        iconView.heightAnchor.constraint(equalToConstant: 40).isActive = true
        iconView.contentMode = .scaleAspectFit

        let headline = UILabel()
        headline.font = .boldSystemFont(ofSize: 16)
        headline.numberOfLines = 2
        headline.textColor = .black

        let advertiser = UILabel()
        advertiser.font = .systemFont(ofSize: 12)
        advertiser.textColor = .darkGray

        let rightCol = UIStackView(arrangedSubviews: [headline, advertiser])
        rightCol.axis = .vertical
        rightCol.spacing = 2

        row1.addArrangedSubview(iconView)
        row1.addArrangedSubview(rightCol)

        let mediaView = MediaView()
        mediaView.translatesAutoresizingMaskIntoConstraints = false
        mediaView.heightAnchor.constraint(equalToConstant: 120).isActive = true

        let body = UILabel()
        body.font = .systemFont(ofSize: 14)
        body.numberOfLines = 3
        body.textColor = .black

        let cta = UIButton(type: .system)
        cta.titleLabel?.font = .boldSystemFont(ofSize: 16)

        let price = UILabel()
        price.font = .systemFont(ofSize: 12)
        let store = UILabel()
        store.font = .systemFont(ofSize: 12)

        stack.addArrangedSubview(row1)
        stack.addArrangedSubview(mediaView)
        stack.addArrangedSubview(body)
        stack.addArrangedSubview(price)
        stack.addArrangedSubview(store)
        stack.addArrangedSubview(cta)

        nav.headlineView = headline
        nav.advertiserView = advertiser
        nav.iconView = iconView
        nav.mediaView = mediaView
        nav.bodyView = body
        nav.callToActionView = cta
        nav.priceView = price
        nav.storeView = store

        return nav
    }

    private func populateAndAttach(nativeAd: NativeAd, vc: UIViewController, marginBottom: CGFloat, call: CAPPluginCall) {
        let nav = buildNativeAdView()
        nativeAdView = nav
        currentNativeAd = nativeAd
        nativeAd.delegate = self

        (nav.headlineView as? UILabel)?.text = nativeAd.headline
        nav.mediaView?.mediaContent = nativeAd.mediaContent

        (nav.bodyView as? UILabel)?.text = nativeAd.body
        nav.bodyView?.isHidden = nativeAd.body == nil

        if let cta = nav.callToActionView as? UIButton {
            cta.setTitle(nativeAd.callToAction, for: .normal)
        }
        nav.callToActionView?.isHidden = nativeAd.callToAction == nil

        (nav.iconView as? UIImageView)?.image = nativeAd.icon?.image
        nav.iconView?.isHidden = nativeAd.icon == nil

        (nav.priceView as? UILabel)?.text = nativeAd.price
        nav.priceView?.isHidden = nativeAd.price == nil

        (nav.storeView as? UILabel)?.text = nativeAd.store
        nav.storeView?.isHidden = nativeAd.store == nil

        (nav.advertiserView as? UILabel)?.text = nativeAd.advertiser
        nav.advertiserView?.isHidden = nativeAd.advertiser == nil

        nav.callToActionView?.isUserInteractionEnabled = false
        nav.nativeAd = nativeAd

        let parent = vc.view!
        let container = UIView()
        container.translatesAutoresizingMaskIntoConstraints = false
        container.backgroundColor = .clear

        parent.addSubview(container)
        NSLayoutConstraint.activate([
            container.leadingAnchor.constraint(equalTo: parent.leadingAnchor),
            container.trailingAnchor.constraint(equalTo: parent.trailingAnchor),
            container.bottomAnchor.constraint(equalTo: parent.safeAreaLayoutGuide.bottomAnchor, constant: -marginBottom)
        ])

        container.addSubview(nav)
        nav.translatesAutoresizingMaskIntoConstraints = false
        NSLayoutConstraint.activate([
            nav.topAnchor.constraint(equalTo: container.topAnchor),
            nav.leadingAnchor.constraint(equalTo: container.leadingAnchor),
            nav.trailingAnchor.constraint(equalTo: container.trailingAnchor),
            nav.bottomAnchor.constraint(equalTo: container.bottomAnchor)
        ])

        overlayContainer = container
        emitHeight(nav)
        call.resolve()
    }

    func adLoader(_ adLoader: AdLoader, didReceive nativeAd: NativeAd) {
        guard let call = pendingCall, let vc = pendingViewController else { return }
        let margin = pendingMarginBottom
        pendingCall = nil
        pendingViewController = nil
        self.adLoader = nil
        populateAndAttach(nativeAd: nativeAd, vc: vc, marginBottom: margin, call: call)
    }

    func adLoader(_ adLoader: AdLoader, didFailToReceiveAdWithError error: Error) {
        if let call = pendingCall {
            pendingCall = nil
            pendingViewController = nil
            self.adLoader = nil
            call.reject("Native ad failed: \(error.localizedDescription)")
        }
    }
}
