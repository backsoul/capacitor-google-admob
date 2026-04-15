import { registerPlugin } from '@capacitor/core';

import type { BacksoulGoogleAdmobPlugin } from './definitions';
import { BacksoulGoogleAdmobWeb } from './web';

export * from './definitions';

/**
 * @public
 * Google AdMob for Capacitor — banner, interstitial, rewarded, rewarded interstitial, app open, native advanced.
 * @example
 * import { BacksoulGoogleAdmob } from '@backsoul/capacitor-google-admob';
 * await BacksoulGoogleAdmob.initialize();
 */
export const BacksoulGoogleAdmob = registerPlugin<BacksoulGoogleAdmobPlugin>(
  'BacksoulGoogleAdmob',
  {
    web: () => new BacksoulGoogleAdmobWeb(),
  }
);
