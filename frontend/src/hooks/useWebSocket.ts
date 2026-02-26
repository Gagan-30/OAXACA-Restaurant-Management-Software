import { useEffect } from 'react';
import { Client } from '@stomp/stompjs';
import SockJS from 'sockjs-client';

export const useWebSocket = (onOrderUpdate: (order: any) => void) => {
    useEffect(() => {
        const client = new Client({
            webSocketFactory: () => new SockJS('http://localhost:2800/ws'),
            reconnectDelay: 5000,
            debug: (str) => console.log('STOMP:', str), // Add debug logging
        });

        client.onConnect = () => {
            console.log('WebSocket connected'); // Debug
            client.subscribe('/topic/orders', (msg) => {
                console.log('Received message:', msg.body); // Debug
                const updatedOrder = JSON.parse(msg.body);
                onOrderUpdate(updatedOrder);
            });
        };

        client.onStompError = (frame) => {
            console.error('STOMP error:', frame);
        };

        client.activate();
        return () => client.deactivate();
    }, [onOrderUpdate]);
};