import type { PluginListenerHandle } from '@capacitor/core';

/** @public Google Mobile Ads / AdMob — test device IDs for RequestConfiguration */
export interface RequestConfigurationOptions {
  testDeviceIds?: string[];
  maxAdContentRating?: 'G' | 'PG' | 'T' | 'MA';
  tagForChildDirectedTreatment?: boolean | null;
  tagForUnderAgeOfConsent?: boolean | null;
}

export interface InitializeOptions extends RequestConfigurationOptions {
  /** Reserved for future use; App ID comes from Info.plist / AndroidManifest. */
  appId?: string;
}

/** Banner (adaptive or fixed). */
export type BannerAdPosition =
  | 'TOP_CENTER'
  | 'CENTER'
  | 'BOTTOM_CENTER';

export interface ShowBannerOptions {
  adUnitId: string;
  adSize?: 'ADAPTIVE_BANNER' | 'BANNER' | 'LARGE_BANNER' | 'MEDIUM_RECTANGLE' | 'FULL_BANNER' | 'LEADERBOARD' | 'SMART_BANNER';
  position?: BannerAdPosition;
  /** Logical margin (dp / pt) from screen edge toward center (e.g. above tab bar). */
  margin?: number;
  isTesting?: boolean;
}

export interface BannerSizePayload {
  width: number;
  height: number;
}

/** Interstitial */
export interface LoadInterstitialOptions {
  adUnitId: string;
  isTesting?: boolean;
}

/** Rewarded */
export interface LoadRewardedOptions {
  adUnitId: string;
  isTesting?: boolean;
}

export interface RewardedShowResult {
  type: 'rewarded';
}

/** Rewarded interstitial (beta in AdMob console) */
export interface LoadRewardedInterstitialOptions {
  adUnitId: string;
  isTesting?: boolean;
}

/** App open */
export interface LoadAppOpenOptions {
  adUnitId: string;
  isTesting?: boolean;
}

/** Native Advanced */
export interface ShowNativeAdvancedOptions {
  adUnitId: string;
  /** Margin above safe area / home indicator (dp Android, pt iOS). @default 92 */
  marginBottom?: number;
}

export interface HeightChangedPayload {
  heightPx: number;
}

/** Stable event names for addListener — search / document with these strings. */
export const BACKSOUL_ADMOB_EVENTS = {
  BANNER_SIZE_CHANGED: 'bannerSizeChanged',
  INTERSTITIAL_LOADED: 'interstitialLoaded',
  INTERSTITIAL_FAILED_TO_LOAD: 'interstitialFailedToLoad',
  INTERSTITIAL_DISMISSED: 'interstitialDismissed',
  REWARDED_LOADED: 'rewardedLoaded',
  REWARDED_FAILED_TO_LOAD: 'rewardedFailedToLoad',
  REWARDED_EARNED: 'rewardedEarned',
  REWARDED_DISMISSED: 'rewardedDismissed',
  REWARDED_INTERSTITIAL_LOADED: 'rewardedInterstitialLoaded',
  REWARDED_INTERSTITIAL_FAILED_TO_LOAD: 'rewardedInterstitialFailedToLoad',
  REWARDED_INTERSTITIAL_EARNED: 'rewardedInterstitialEarned',
  REWARDED_INTERSTITIAL_DISMISSED: 'rewardedInterstitialDismissed',
  APP_OPEN_LOADED: 'appOpenLoaded',
  APP_OPEN_FAILED_TO_LOAD: 'appOpenFailedToLoad',
  APP_OPEN_DISMISSED: 'appOpenDismissed',
  NATIVE_ADVANCED_HEIGHT_CHANGED: 'nativeAdvancedHeightChanged',
} as const;

export interface BacksoulGoogleAdmobPlugin {
  initialize(options?: InitializeOptions): Promise<void>;

  /** Adaptive or fixed banner anchored in the window (not in WebView DOM). */
  showBanner(options: ShowBannerOptions): Promise<void>;
  hideBanner(): Promise<void>;
  removeBanner(): Promise<void>;

  loadInterstitial(options: LoadInterstitialOptions): Promise<void>;
  showInterstitial(): Promise<void>;

  loadRewarded(options: LoadRewardedOptions): Promise<void>;
  showRewarded(): Promise<void>;

  loadRewardedInterstitial(options: LoadRewardedInterstitialOptions): Promise<void>;
  showRewardedInterstitial(): Promise<void>;

  loadAppOpen(options: LoadAppOpenOptions): Promise<void>;
  showAppOpen(): Promise<void>;

  /** Native Advanced — native [NativeAdView] / GADNativeAdView overlay, e.g. bottom sheet above tabs. */
  showNativeAdvanced(options: ShowNativeAdvancedOptions): Promise<void>;
  hideNativeAdvanced(): Promise<void>;

  addListener(
    eventName: string,
    listenerFunc: (payload: Record<string, unknown>) => void
  ): Promise<PluginListenerHandle>;

  removeAllListeners(): Promise<void>;
}
