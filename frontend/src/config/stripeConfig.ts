const stripePublishableKey = import.meta.env.VITE_STRIPE_PUBLISHABLE_KEY ?? 'pk_test_51T8hsGGbVYRAZtSSc8rg8Quc2udGMDNiKkA7IoPLqQknOe0FOkMhSKdn8h5aBDd44lGpSZ4EgEAnWC7aPoVFsJz100O82PsyXl';
const apiBaseUrl = import.meta.env.VITE_API_BASE_URL ?? 'http://localhost:2800';
const stripeCheckoutUrl = import.meta.env.VITE_STRIPE_CHECKOUT_URL ?? '';

export const stripeConfig = {
  publishableKey: stripePublishableKey,
  apiBaseUrl,
  checkoutUrl: stripeCheckoutUrl,
} as const;

export const isStripeConfigured = (): boolean =>
  Boolean(stripeConfig.publishableKey) &&
  !stripeConfig.publishableKey.includes('pk_test_51T8hsGGbVYRAZtSSc8rg8Quc2udGMDNiKkA7IoPLqQknOe0FOkMhSKdn8h5aBDd44lGpSZ4EgEAnWC7aPoVFsJz100O82PsyXl');
