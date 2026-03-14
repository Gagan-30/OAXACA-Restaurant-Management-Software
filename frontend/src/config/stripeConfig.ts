const stripePublishableKey = import.meta.env.VITE_STRIPE_PUBLISHABLE_KEY ?? '';
const apiBaseUrl = import.meta.env.VITE_API_BASE_URL ?? 'http://localhost:2800';

export const stripeConfig = {
  publishableKey: stripePublishableKey,
  apiBaseUrl,
} as const;

export const isStripeConfigured = (): boolean =>
  Boolean(stripeConfig.publishableKey) &&
  !stripeConfig.publishableKey.includes('replace_with_real_key');
