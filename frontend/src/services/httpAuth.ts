const AUTH_STORAGE_KEY = 'team28.authHeader';
const AUTH_CHECK_URL = 'http://localhost:2800/api/orders';

export function buildBasicAuthHeader(username: string, password: string): string {
    return `Basic ${btoa(`${username}:${password}`)}`;
}

export function getStoredAuthHeader(): string | null {
    return localStorage.getItem(AUTH_STORAGE_KEY);
}

export function clearStoredAuth(): void {
    localStorage.removeItem(AUTH_STORAGE_KEY);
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
