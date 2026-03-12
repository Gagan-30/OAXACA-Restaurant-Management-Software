import type { Notification } from '../types/Notification';
import { authFetch, authFetchJson, getStoredUser } from './httpAuth';

const API_URL = 'http://localhost:2800/api/notifications';

/**
 * Fetch all notifications for the current user
 */
export async function fetchNotifications(): Promise<Notification[]> {
  const user = getStoredUser();
  if (!user) {
    throw new Error('User not authenticated');
  }

  const data = await authFetchJson(`${API_URL}/user/${user.staffId}`);
  return data as Notification[];
}

/**
 * Fetch only unread notifications for the current user
 */
export async function fetchUnreadNotifications(): Promise<Notification[]> {
  const user = getStoredUser();
  if (!user) {
    throw new Error('User not authenticated');
  }

  const data = await authFetchJson(`${API_URL}/user/${user.staffId}/unread`);
  return data as Notification[];
}

/**
 * Mark a single notification as read by ID
 */
export async function markNotificationRead(id: number): Promise<Notification> {
  const response = await authFetch(`${API_URL}/${id}/mark-read`, {
    method: 'PUT',
    headers: { 'Content-Type': 'application/json' },
  });

  if (!response.ok) {
    throw new Error(`Failed to mark notification as read: ${response.status}`);
  }

  return (await response.json()) as Notification;
}

/**
 * Mark all notifications as read for the current user
 */
export async function markAllNotificationsRead(): Promise<{ affected: number }> {
  const user = getStoredUser();
  if (!user) {
    throw new Error('User not authenticated');
  }

  const response = await authFetch(`${API_URL}/user/${user.staffId}/mark-all-read`, {
    method: 'PUT',
    headers: { 'Content-Type': 'application/json' },
  });

  if (!response.ok) {
    throw new Error(`Failed to mark all notifications as read: ${response.status}`);
  }

  return (await response.json()) as { affected: number };
}
