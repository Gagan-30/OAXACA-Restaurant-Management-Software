import React, { createContext, useContext, useState, useEffect, useCallback } from 'react';
import { Toast, ToastContainer } from 'react-bootstrap';
import type { Notification } from '../types/Notification';
import { createNotification, fetchNotifications as fetchNotes, markNotificationRead, markAllNotificationsRead } from '../services/notificationService';
import { getStoredUser } from '../services/httpAuth';

interface NotificationContextProps {
	notifications: Notification[];
	unreadCount: number;
	fetchNotifications: () => Promise<void>;
	markAsRead: (id: number) => Promise<void>;
	markAllAsRead: () => Promise<void>;
	addNotification: (notification: Notification) => Promise<void>;
}

const NotificationContext = createContext<NotificationContextProps | undefined>(undefined);

export const NotificationProvider: React.FC<{ children: React.ReactNode }> = ({ children }) => {
	const [notifications, setNotifications] = useState<Notification[]>([]);
	const [toastQueue, setToastQueue] = useState<Notification[]>([]);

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
			await markNotificationRead(id);
			setNotifications(prev => prev.map(n => (n.id === id ? { ...n, read: true } : n)));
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

	const addNotification = useCallback(async (notification: Notification) => {
		// Update local state first
		setNotifications(prev => {
			if (prev.some(n => n.id === notification.id)) {
				return prev;
			}
			return [notification, ...prev];
		});

		// Show toast popup for new notifications
		setToastQueue(prev => {
			if (prev.some(n => n.id === notification.id)) {
				return prev;
			}
			return [notification, ...prev];
		});

		// Persist to backend
		try {
			await createNotification(notification);
		} catch (e) {
			console.error('Failed to persist notification', e);
		}
	}, []);

	useEffect(() => {
		fetchNotifications();
	}, [fetchNotifications]);

	const removeToast = useCallback((id: number) => {
		setToastQueue(prev => prev.filter(t => t.id !== id));
	}, []);

	const toastVariant = (notification: Notification): 'success' | 'info' | 'warning' | 'danger' => {
		// Colour mapping based on notification type and content.
		switch (notification.type) {
			case 'ORDER_CREATED':
			case 'ORDER_READY':
			case 'ORDER_DELIVERED':
			case 'NEW_CUSTOMER_ORDER':
				return 'success';
			case 'KITCHEN_UPDATE':
				// When kitchen completes an item (ready/completed), show green.
				if (/ready|completed|done/i.test(notification.message)) {
					return 'success';
				}
				// When an item is cancelled, show red.
				if (/cancel(led)?/i.test(notification.message)) {
					return 'danger';
				}
				return 'info';
			case 'ALERT':
				return 'danger';
			default:
				return 'info';
		}
	};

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

			<ToastContainer position="top-end" className="p-3">
				{toastQueue.map(notification => (
					<Toast
						key={notification.id}
						onClose={() => removeToast(notification.id)}
						autohide
						delay={5000}
						bg={toastVariant(notification)}
					>
						<Toast.Header>
							<strong className="me-auto">{notification.title}</strong>
							<small>{new Date(notification.createdAt).toLocaleTimeString()}</small>
						</Toast.Header>
						<Toast.Body className="text-white">{notification.message}</Toast.Body>
					</Toast>
				))}
			</ToastContainer>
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
