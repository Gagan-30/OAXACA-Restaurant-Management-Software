const AUTH_STORAGE_KEY = 'team28.authHeader';
const AUTH_CHECK_URL = 'http://localhost:2800/api/orders';

interface AuthFetchOptions extends RequestInit {
    requiresAuth?: boolean;
    redirectOnUnauthorized?: boolean;
}

export function buildBasicAuthHeader(username: string, password: string): string {
    return `Basic ${btoa(`${username}:${password}`)}`;
}

export function getStoredAuthHeader(): string | null {
    return localStorage.getItem(AUTH_STORAGE_KEY);
}

export function clearStoredAuth(): void {
    localStorage.removeItem(AUTH_STORAGE_KEY);
}

const redirectToLogin = () => {
    if (typeof window === 'undefined') {
        return;
    }

    if (window.location.pathname !== '/login') {
        window.location.assign('/login');
    }
};

export async function authFetch(url: string, options: AuthFetchOptions = {}): Promise<Response> {
    const {
        requiresAuth = true,
        redirectOnUnauthorized = true,
        headers,
        ...rest
    } = options;

    const mergedHeaders = new Headers(headers);
    if (requiresAuth) {
        const authHeader = getStoredAuthHeader();
        if (authHeader) {
            mergedHeaders.set('Authorization', authHeader);
        }
    }

    const response = await fetch(url, {
        ...rest,
        headers: mergedHeaders,
    });

    if (response.status === 401 && redirectOnUnauthorized) {
        clearStoredAuth();
        redirectToLogin();
    }

    return response;
}

export async function authFetchJson(url: string, options: AuthFetchOptions = {}) {
    const response = await authFetch(url, options);
    if (!response.ok) {
        throw new Error(`HTTP ${response.status}: ${response.statusText}`);
    }
    return response.json();
}

export async function loginWithBasic(username: string, password: string): Promise<void> {
    const authHeader = buildBasicAuthHeader(username, password);

    const response = await fetch(AUTH_CHECK_URL, {
        method: 'GET',
        headers: {
            Authorization: authHeader,
        },
    });

    if (response.status === 401) {
        throw new Error('Invalid username or password.');
    }

    if (!response.ok) {
        throw new Error(`Authentication failed (${response.status}).`);
    }

    localStorage.setItem(AUTH_STORAGE_KEY, authHeader);
}
