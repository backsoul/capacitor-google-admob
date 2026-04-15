# @backsoul/capacitor-google-admob

Capacitor plugin for **Google AdMob** (Google Mobile Ads SDK) on **iOS** and **Android**, with TypeScript types and stable event names for tooling and search (e.g. “Capacitor AdMob banner interstitial rewarded app open native advanced”).

## Supported formats (parity with AdMob “create ad unit”)

| Format | Methods | Notes |
|--------|---------|--------|
| **Banner** | `showBanner`, `hideBanner`, `removeBanner` | Adaptive banner + fixed sizes; anchored to safe area. |
| **Interstitial** | `loadInterstitial`, `showInterstitial` | Full-screen; load then show. |
| **Rewarded** | `loadRewarded`, `showRewarded` | User earns reward via listener. |
| **Rewarded interstitial** | `loadRewardedInterstitial`, `showRewardedInterstitial` | Beta in some consoles; same load/show pattern. |
| **App open** | `loadAppOpen`, `showAppOpen` | For production, follow Google’s cold/hot start guidance. |
| **Native Advanced** | `showNativeAdvanced`, `hideNativeAdvanced` | `NativeAdView` / `GADNativeAdView` overlay; `nativeAdvancedHeightChanged` for WebView padding. |

## Install

```bash
npm install @backsoul/capacitor-google-admob
npx cap sync
```

### iOS

- `Info.plist`: `GADApplicationIdentifier` = your AdMob app ID (`ca-app-pub-xxxxxxxx~yyyyyyyy`).
- CocoaPods: add to `Podfile` inside `capacitor_pods` (adjust path to `node_modules`):

```ruby
pod 'BacksoulCapacitorGoogleAdmob', :path => '../../node_modules/@backsoul/capacitor-google-admob'
```

Then `pod install`.

### Android

- `AndroidManifest` / `strings.xml`: `com.google.android.gms.ads.APPLICATION_ID` with the same app ID.
- `npx cap sync android` links the Gradle module automatically.

## Usage

```typescript
import {
  BacksoulGoogleAdmob,
  BACKSOUL_ADMOB_EVENTS,
} from '@backsoul/capacitor-google-admob';

await BacksoulGoogleAdmob.initialize({
  testDeviceIds: ['DEVICE_HASH_ID'], // optional
});

await BacksoulGoogleAdmob.showBanner({
  adUnitId: 'ca-app-pub-xxx/yyy',
  position: 'BOTTOM_CENTER',
  margin: 92,
  adSize: 'ADAPTIVE_BANNER',
});

BacksoulGoogleAdmob.addListener(BACKSOUL_ADMOB_EVENTS.BANNER_SIZE_CHANGED, (p) => {
  console.log(p.width, p.height);
});
```

## Repository

https://github.com/backsoul/capacitor-google-admob

## License

MIT
