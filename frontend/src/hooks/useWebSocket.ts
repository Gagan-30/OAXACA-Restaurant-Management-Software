import { useEffect } from 'react';
import { Client } from '@stomp/stompjs';
import SockJS from 'sockjs-client';
import type { Notification } from '../types/Notification';
import { useNotification } from '../contexts/NotificationContext';

export const useWebSocket = (
    onOrderUpdate: (order: any) => void,
    onMinuteTick?: () => void,
    onNotification?: (notification: Notification) => void
) => {
    let addNotification: ((notification: Notification) => void) | undefined;
    try {
        const context = useNotification();
        addNotification = context.addNotification;
    } catch {
        // ignore
    }

    useEffect(() => {
        let minuteTimer: ReturnType<typeof setInterval> | null = null;

        const startMinuteTimer = () => {
            if (minuteTimer) clearInterval(minuteTimer);
            onMinuteTick?.();
            minuteTimer = setInterval(() => {
                onMinuteTick?.();
            }, 60000);
        };

        const stopMinuteTimer = () => {
            if (!minuteTimer) return;
            clearInterval(minuteTimer);
            minuteTimer = null;
        };

        const client = new Client({
            webSocketFactory: () => new SockJS(
                'http://localhost:2800/ws',
                undefined,
                { transports: ['xhr-streaming', 'xhr-polling'] }
            ),
            reconnectDelay: 5000,
            debug: () => {},
        });

        client.onConnect = () => {
            startMinuteTimer();

            client.subscribe('/topic/orders', (msg) => {
                const updatedOrder = JSON.parse(msg.body);
                onOrderUpdate(updatedOrder);
            });

            client.subscribe('/user/queue/notifications', (msg) => {
                try {
                    const notification = JSON.parse(msg.body) as Notification;
                    onNotification?.(notification);
                    if (addNotification) addNotification(notification);
                } catch (error) {
                    console.error('Failed to parse notification message:', error);
                }
            });

            // Also listen to the broadcast notification topic so all clients can show toast popups.
            client.subscribe('/topic/notifications', (msg) => {
                try {
                    const notification = JSON.parse(msg.body) as Notification;
                    onNotification?.(notification);
                    if (addNotification) addNotification(notification);
                } catch (error) {
                    console.error('Failed to parse broadcast notification message:', error);
                }
            });
        };

        client.onStompError = (frame) => {
            console.error('STOMP error:', frame);
            stopMinuteTimer();
        };

        client.onWebSocketClose = () => {
            stopMinuteTimer();
        };

        client.activate();
        return () => {
            stopMinuteTimer();
            client.deactivate();
        };
    }, [onOrderUpdate, onMinuteTick, onNotification, addNotification]);
};