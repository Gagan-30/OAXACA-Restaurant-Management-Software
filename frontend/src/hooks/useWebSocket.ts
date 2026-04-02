import { useEffect } from 'react';
import { Client } from '@stomp/stompjs';
import SockJS from 'sockjs-client';
import type { Notification } from '../types/Notification';

export const useWebSocket = (
    onOrderUpdate: (order: any) => void,
    onDashboardUpdate?: (dashboard: any) => void,
    onMinuteTick?: () => void,
    onNotification?: (notification: Notification) => void
) => {
    useEffect(() => {
        let minuteTimer: ReturnType<typeof setInterval> | null = null;

        // Start minute timer for minute-based updates
        const startMinuteTimer = () => {
            if (minuteTimer) clearInterval(minuteTimer);
            onMinuteTick?.();
            minuteTimer = setInterval(() => {
                onMinuteTick?.();
            }, 60000);
        };

        // Stop minute timer
        const stopMinuteTimer = () => {
            if (!minuteTimer) return;
            clearInterval(minuteTimer);
            minuteTimer = null;
        };

        // Create STOMP client
        const client = new Client({
            webSocketFactory: () => new SockJS('http://localhost:2800/ws'),
            reconnectDelay: 5000,
        });

        client.onConnect = () => {
            startMinuteTimer();

            client.subscribe('/topic/orders', (msg) => {
                const updatedOrder = JSON.parse(msg.body);
                onOrderUpdate(updatedOrder);
            });

            if (onDashboardUpdate) {
                client.subscribe('/topic/manager-dashboard', (msg) => {
                    try {
                        const dashboardData = JSON.parse(msg.body);
                        onDashboardUpdate(dashboardData);
                    } catch (error) {
                        console.error('Failed to parse dashboard update:', error);
                    }
                });
            }

            client.subscribe('/user/queue/notifications', (msg) => {
                try {
                    const notification = JSON.parse(msg.body) as Notification;
                    onNotification?.(notification);
                } catch (error) {
                    console.error('Failed to parse notification message:', error);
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
    }, [onOrderUpdate, onMinuteTick, onNotification]);
};