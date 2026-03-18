import React, { createContext, useContext, useState, useEffect, useCallback } from 'react';
import type { Notification } from '../types/Notification';
import { fetchNotifications as fetchNotes, markNotificationRead, markAllNotificationsRead } from '../services/notificationService';
import { getStoredUser } from '../services/httpAuth';

interface NotificationContextProps {
	notifications: Notification[];
	unreadCount: number;
	fetchNotifications: () => Promise<void>;
	markAsRead: (id: number) => Promise<void>;
	markAllAsRead: () => Promise<void>;
	addNotification: (notification: Notification) => void;
}

const NotificationContext = createContext<NotificationContextProps | undefined>(undefined);

export const NotificationProvider: React.FC<{ children: React.ReactNode }> = ({ children }) => {
	const [notifications, setNotifications] = useState<Notification[]>([]);

	const unreadCount = notifications.filter(n => !n.read).length;

	const fetchNotifications = useCallback(async () => {
		const user = getStoredUser();
		if (!user) return;

		try {
			const data = await fetchNotes();
			setNotifications(data);
		} catch (e) {
			console.error('Failed to fetch notifications', e);
		}
	}, []);

	const markAsRead = useCallback(async (id: number) => {
		try {
			const updated = await markNotificationRead(id);
			setNotifications(prev => prev.map(n => n.id === id ? updated : n));
		} catch (e) {
			console.error('Failed to mark notification as read', e);
		}
	}, []);

	const markAllAsRead = useCallback(async () => {
		try {
			await markAllNotificationsRead();
			setNotifications(prev => prev.map(n => ({ ...n, read: true })));
		} catch (e) {
			console.error('Failed to mark all notifications as read', e);
		}
	}, []);

	const addNotification = useCallback((notification: Notification) => {
		setNotifications(prev => {
			if (prev.some(n => n.id === notification.id)) {
				return prev;
			}
			return [notification, ...prev];
		});
	}, []);

	useEffect(() => {
		fetchNotifications();
	}, [fetchNotifications]);

	return (
		<NotificationContext.Provider
			value={{
				notifications,
				unreadCount,
				fetchNotifications,
				markAsRead,
				markAllAsRead,
				addNotification
			}}
		>
			{children}
		</NotificationContext.Provider>
	);
};

export const useNotification = () => {
	const context = useContext(NotificationContext);
	if (context === undefined) {
		throw new Error('useNotification must be used within a NotificationProvider');
	}
	return context;
};
