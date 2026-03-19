import type { Notification } from '../types/Notification';
import { authFetch, authFetchJson } from './httpAuth';

const API_URL = 'http://localhost:2800/api/notifications';

/**
 * Fetch all notifications for the currently logged-in user.
 */
export async function fetchNotifications(): Promise<Notification[]> {
  const data = await authFetchJson(`${API_URL}`);
  return data as Notification[];
}

/**
 * Fetch only unread notifications for the currently logged-in user.
 */
export async function fetchUnreadNotifications(): Promise<Notification[]> {
  const data = await authFetchJson(`${API_URL}/unread`);
  return data as Notification[];
}

/**
 * Mark a single notification as read by ID
 */
export async function markNotificationRead(id: number): Promise<void> {
  const response = await authFetch(`${API_URL}/${id}/read`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
  });

  if (!response.ok) {
    throw new Error(`Failed to mark notification as read: ${response.status}`);
  }
}

/**
 * Mark all notifications as read for the current user.
 */
export async function markAllNotificationsRead(): Promise<void> {
  const response = await authFetch(`${API_URL}/read-all`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
  });

  if (!response.ok) {
    throw new Error(`Failed to mark all notifications as read: ${response.status}`);
  }
}

/**
 * Persist a new notification to the backend.
 */
export async function createNotification(notification: Notification): Promise<void> {
  const response = await authFetch(`${API_URL}`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(notification),
    requiresAuth: false,
    redirectOnUnauthorized: false,
  });

  if (!response.ok) {
    throw new Error(`Failed to create notification: ${response.status}`);
  }
}
