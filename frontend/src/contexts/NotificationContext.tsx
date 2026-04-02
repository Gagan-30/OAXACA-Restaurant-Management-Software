import React, { createContext, useContext, useState, useEffect, useCallback } from 'react';
import { Toast, ToastContainer } from 'react-bootstrap';
import type { Notification } from '../types/Notification';
import { fetchNotifications as fetchNotes, markNotificationRead, markAllNotificationsRead } from '../services/notificationService';
import { getStoredUser } from '../services/httpAuth';
import { Client } from '@stomp/stompjs';
import SockJS from 'sockjs-client';

interface NotificationContextProps {
	notifications: Notification[];
	unreadCount: number;
	fetchNotifications: () => Promise<void>;
	markAsRead: (id: number) => Promise<void>;
	markAllAsRead: () => Promise<void>;
	addNotification: (notification: Notification) => void;
	sendNotification: (title: string, message: string, type: Notification['type']) => Promise<void>;
	showToast: (title: string, message: string, variant?: 'success' | 'info' | 'warning' | 'danger') => void;
}

const NotificationContext = createContext<NotificationContextProps | undefined>(undefined);

export const NotificationProvider: React.FC<{ children: React.ReactNode }> = ({ children }) => {
	const [notifications, setNotifications] = useState<Notification[]>([]);
	const [toastQueue, setToastQueue] = useState<(Notification & { manualVariant?: 'success' | 'info' | 'warning' | 'danger' })[]>([]);

	const unreadCount = notifications.filter(n => !n.read).length;

	// Fetch notifications from the backend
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

	// Mark a notification as read
	const markAsRead = useCallback(async (id: number) => {
		try {
			await markNotificationRead(id);
			setNotifications(prev => prev.map(n => (n.id === id ? { ...n, read: true } : n)));
		} catch (e) {
			console.error('Failed to mark notification as read', e);
		}
	}, []);

	// Mark all notifications as read
	const markAllAsRead = useCallback(async () => {
		try {
			await markAllNotificationsRead();
			setNotifications(prev => prev.map(n => ({ ...n, read: true })));
		} catch (e) {
			console.error('Failed to mark all notifications as read', e);
		}
	}, []);

	// Add a new notification
	const addNotification = useCallback((notification: Notification) => {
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
	}, []);

	// Show a toast popup
	const showToast = useCallback((title: string, message: string, variant: 'success' | 'info' | 'warning' | 'danger' = 'info') => {
		const id = Math.floor(Math.random() * 1000000);
		const notification: Notification & { manualVariant?: 'success' | 'info' | 'warning' | 'danger' } = {
			id,
			userId: 0,
			title,
			message,
			type: 'ALERT',
			createdAt: new Date(),
			read: false,
			manualVariant: variant
		};

		setToastQueue(prev => [notification, ...prev]);
	}, []);

	// Send and Persist a new notification
	const sendNotification = useCallback(async (title: string, message: string, type: Notification['type'] = 'ALERT') => {
		try {
			const notification: any = {
				userId: 0, // Broadcast to all
				title,
				message,
				type,
				createdAt: new Date(),
				read: false
			};
			
			// This will be broadcast by the backend to everyone, 
			// including our own WebSocket subscriber!
			const { createNotification } = await import('../services/notificationService');
			await createNotification(notification as Notification);
			
			// Note: local addNotification() is usually called automatically 
			// through the WebSocket listener in useEffect for consistency.
		} catch (error) {
			console.error('Failed to send notification:', error);
			// Fallback to local-only toast if backend fails
			showToast(title, message, 'danger');
		}
	}, [showToast]);

	useEffect(() => {
		fetchNotifications();

		// Set up global WebSocket connection for real-time notifications
		const client = new Client({
			webSocketFactory: () => new SockJS('http://localhost:2800/ws'),
			reconnectDelay: 5000,
			debug: (str) => console.log('Notification STOMP:', str),
		});

		client.onConnect = () => {
			console.log('Notification WebSocket connected');
			const user = getStoredUser();

			// 1. Subscribe to personal user queue if logged in
			if (user?.staffId) {
				client.subscribe(`/user/${user.staffId}/queue/notifications`, (msg) => {
					try {
						const notification = JSON.parse(msg.body) as Notification;
						addNotification(notification);
					} catch (error) {
						console.error('Failed to parse personal notification:', error);
					}
				});
			}

			// 2. Subscribe to general notifications topic (for customer alerts/broadcasts)
			client.subscribe('/topic/notifications', (msg) => {
				try {
					const notification = JSON.parse(msg.body) as Notification;
					addNotification(notification);
				} catch (error) {
					console.error('Failed to parse topic notification:', error);
				}
			});
		};

		client.onStompError = (frame) => {
			console.error('Notification STOMP error:', frame);
		};

		client.activate();

		return () => {
			client.deactivate();
		};
	}, [fetchNotifications, addNotification]);

	// Remove a toast from the queue
	const removeToast = useCallback((id: number) => {
		setToastQueue(prev => prev.filter(t => t.id !== id));
	}, []);

	// Determine the variant of a toast based on its type
	const toastVariant = (notification: Notification & { manualVariant?: 'success' | 'info' | 'warning' | 'danger' }): 'success' | 'info' | 'warning' | 'danger' => {
		if (notification.manualVariant) return notification.manualVariant;

		switch (notification.type) {
			case 'ORDER_CREATED':
			case 'ORDER_READY':
			case 'ORDER_DELIVERED':
			case 'NEW_CUSTOMER_ORDER':
			case 'TABLE_READY_TO_PAY':
				return 'success';
			case 'KITCHEN_UPDATE':
				if (/READY|ready|completed|done/i.test(notification.message)) {
					return 'success';
				}
				if (/cancel(led)?/i.test(notification.message)) {
					return 'danger';
				}
				return 'info';
			case 'ALERT':
				return 'danger';
			case 'ASSISTANCE_REQUIRED':
				if (/request(ing|ed)/i.test(notification.message)) {
					return 'success';
				}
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
				addNotification,
				sendNotification,
				showToast
			}}
		>
			{children}

			{/* Toast container for displaying notifications */}
			<ToastContainer position="top-end" className="p-3" style={{ zIndex: 9999 }}>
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
						<Toast.Body className={['success', 'danger', 'info', 'warning'].includes(toastVariant(notification)) ? 'text-white' : ''}>
							{notification.message}
						</Toast.Body>
					</Toast>
				))}
			</ToastContainer>
		</NotificationContext.Provider>
	);
};

// Custom hook to use the notification context
export const useNotification = () => {
	const context = useContext(NotificationContext);
	if (context === undefined) {
		throw new Error('useNotification must be used within a NotificationProvider');
	}
	return context;
};
