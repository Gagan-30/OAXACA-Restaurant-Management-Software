const USER_STORAGE_KEY = 'team28.user';
const AUTH_TOKEN_KEY = 'team28.authToken';
const BASE_API = 'http://localhost:2800/api';

interface AuthFetchOptions extends RequestInit {
  requiresAuth?: boolean;
  redirectOnUnauthorized?: boolean;
}
export interface AuthUser {
  staffId: string;
  username: string;
  role: string;
  name: string;
}

// Store logged-in user info (staffId, username, role)
export function getStoredUser(): AuthUser | null {
  const json = localStorage.getItem(USER_STORAGE_KEY);
  return json ? JSON.parse(json) : null;
}

export function clearStoredUser(): void {
  localStorage.removeItem(USER_STORAGE_KEY);
  localStorage.removeItem(AUTH_TOKEN_KEY);
}

// Redirect user to login page
const redirectToLogin = () => {
  if (typeof window !== 'undefined' && window.location.pathname !== '/login') {
    window.location.assign('/login');
  }
};

/**
 * Generic fetch wrapper for auth endpoints
 */
export async function authFetch(url: string, options: AuthFetchOptions = {}): Promise<Response> {
  const {
    requiresAuth = true,
    redirectOnUnauthorized = true,
    headers,
    ...rest
  } = options;

  const mergedHeaders = new Headers(headers);
  if (requiresAuth) {
    const token = localStorage.getItem(AUTH_TOKEN_KEY);
    if (token) {
      mergedHeaders.set('Authorization', `Basic ${token}`);
    }
  }

  const response = await fetch(url, {
    ...rest,
    headers: mergedHeaders,
    credentials: 'include', // Important: sends cookies for session-based auth
  });

  if (response.status === 401 && redirectOnUnauthorized) {
    clearStoredUser();
    redirectToLogin();
  }

  return response;
}

export async function authFetchJson(url: string, options: AuthFetchOptions = {}) {
  const response = await authFetch(url, options);
  if (!response.ok) {
    const errorText = await response.text().catch(() => '');
    throw new Error(errorText || `HTTP ${response.status}: ${response.statusText}`);
  }
  return response.json();
}

/**
 * Login user via session-based endpoint
 */
export async function loginUser(username: string, password: string): Promise<AuthUser> {
  const basicToken = window.btoa(`${username}:${password}`);

  const res = await fetch(`${BASE_API}/auth/login`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      Authorization: `Basic ${basicToken}`,
    },
    credentials: 'include', // important to store session cookie
    body: JSON.stringify({ username }),
  });

  if (!res.ok) {
    throw new Error('Invalid username or password.');
  }

  const user = await res.json(); // { staffId, username, role }
  localStorage.setItem(USER_STORAGE_KEY, JSON.stringify(user));
  localStorage.setItem(AUTH_TOKEN_KEY, basicToken);
  return user;
}

export async function signupUser(
  fullName: string,
  username: string,
  password: string,
  role: 'WAITER' | 'KITCHEN' | 'MANAGER'
) {
  const res = await fetch(`${BASE_API}/auth/signup`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ fullName, username, password, role }),
  });

  if (!res.ok) {
    const message = await res.text();
    throw new Error(message || 'Sign up failed.');
  }

  return res.json();
}

/**
 * Logout user
 */
export async function logoutUser() {
  await fetch(`${BASE_API}/auth/logout`, {
    method: 'POST',
    credentials: 'include',
  });
  clearStoredUser();
}

/**
 * Fetch currently logged-in user
 */
export async function fetchCurrentUser(): Promise<AuthUser | null> {
  try {
    const res = await fetch(`${BASE_API}/auth/me`, {
      method: 'GET',
      credentials: 'include',
    });

    if (!res.ok) return null;

    const user = await res.json();
    localStorage.setItem(USER_STORAGE_KEY, JSON.stringify(user));
    return user;
  } catch {
    return null;
  }
}