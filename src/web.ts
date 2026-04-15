import { WebPlugin } from '@capacitor/core';

import type {
  BacksoulGoogleAdmobPlugin,
  InitializeOptions,
  LoadAppOpenOptions,
  LoadInterstitialOptions,
  LoadRewardedInterstitialOptions,
  LoadRewardedOptions,
  ShowBannerOptions,
  ShowNativeAdvancedOptions,
} from './definitions';

export class BacksoulGoogleAdmobWeb extends WebPlugin implements BacksoulGoogleAdmobPlugin {
  async initialize(_options?: InitializeOptions): Promise<void> {
    console.warn('[BacksoulGoogleAdmob] Web: no-op');
  }

  async showBanner(_options: ShowBannerOptions): Promise<void> {}
  async hideBanner(): Promise<void> {}
  async removeBanner(): Promise<void> {}

  async loadInterstitial(_options: LoadInterstitialOptions): Promise<void> {}
  async showInterstitial(): Promise<void> {}

  async loadRewarded(_options: LoadRewardedOptions): Promise<void> {}
  async showRewarded(): Promise<void> {}

  async loadRewardedInterstitial(_options: LoadRewardedInterstitialOptions): Promise<void> {}
  async showRewardedInterstitial(): Promise<void> {}

  async loadAppOpen(_options: LoadAppOpenOptions): Promise<void> {}
  async showAppOpen(): Promise<void> {}

  async showNativeAdvanced(_options: ShowNativeAdvancedOptions): Promise<void> {}
  async hideNativeAdvanced(): Promise<void> {}
}
