import { useState, useMemo, useEffect, useCallback } from 'react';
import Header from '../../../components/layout/Header';
import './KitchenMenuPage.css';
import SideNav from "../../../components/layout/SideNav.tsx";
import { Alert } from 'react-bootstrap';
import { Check2Circle, XCircle, ExclamationTriangleFill, Fire } from 'react-bootstrap-icons';
import type { KitchenOrder, KitchenOrderItem } from "../../../types/Order.ts";
import OrderCard from "../../../components/menu/OrderCard.tsx";
import OrderDetails from "../../../components/menu/OrderDetails.tsx";
import {
    getKitchenOrders,
    updateItemStatusInBackend,
    updateOrderStatus,
    restoreOrder,
    mapSingleOrder,
    recalculateOrderTimers
} from '../../../services/orderService';
import { useWebSocket } from '../../../hooks/useWebSocket';

const deriveOrderStatusFromItems = (
    currentStatus: KitchenOrder['status'],
    items: KitchenOrderItem[]
): KitchenOrder['status'] => {
    if (!items.length) return currentStatus;

    const allCancelled = items.every(item => item.status === 'Cancelled');
    if (allCancelled) return 'Cancelled';

    const allCompleteOrCancelled = items.every(
        item => item.status === 'Ready' || item.status === 'Cancelled'
    );
    if (allCompleteOrCancelled) return 'Ready';

    if (items.some(item => item.status === 'In Progress')) return 'In Progress';
    if (items.some(item => item.status === 'Pending')) return 'Pending';

    return currentStatus;
};

const KitchenOrderPage = () => {
    const [selectedOrderId, setSelectedOrderId] = useState<string | null>(null);
    const [filter, setFilter] = useState<'active' | 'completed' | 'cancelled' | 'urgent' | 'in-progress'>('active');
    const [orders, setOrders] = useState<KitchenOrder[]>([]);
    const [notifyMessage, setNotifyMessage] = useState<string | null>(null);
    const [notifiedOrderIds, setNotifiedOrderIds] = useState<string[]>([]);

    // WebSocket handler - must be defined before useWebSocket
    const handleOrderUpdate = useCallback((rawOrder: any) => {
        const updatedOrder = mapSingleOrder(rawOrder); // Map backend format to frontend

        if (updatedOrder.status !== 'Ready') {
            setNotifiedOrderIds(prev => prev.filter(id => id !== updatedOrder.id));
        }

        setOrders(prev => {
            const exists = prev.find(o => o.id === updatedOrder.id);
            if (exists) {
                // Update existing
                return prev.map(o => o.id === updatedOrder.id ? updatedOrder : o);
            } else {
                // Add new order to top
                return [updatedOrder, ...prev];
            }
        });
    }, []);

    const refreshOrderTimers = useCallback(() => {
        setOrders(prev => recalculateOrderTimers(prev));
    }, []);

    useWebSocket(handleOrderUpdate, refreshOrderTimers);

    // Fetch orders on mount
    useEffect(() => {
        loadOrders();
    }, []);

    const loadOrders = async () => {
        try {
            const fetchedOrders = await getKitchenOrders();
            setOrders(fetchedOrders);
        } catch (error) {
            console.error('Failed to load kitchen orders:', error);
        }
    };

    const updateItemStatus = async (
        orderId: string, itemId: string, newStatus: KitchenOrderItem['status']) => {
        try {
            await updateItemStatusInBackend(orderId, itemId, newStatus);

            // Optimistic update - WebSocket will confirm shortly
            setOrders(prev =>
                prev.map(order => {
                    if (order.id !== orderId) return order;

                    const updatedItems = order.items.map(item =>
                        item.id === itemId ? { ...item, status: newStatus } : item
                    );

                    const updatedStatus = deriveOrderStatusFromItems(order.status, updatedItems);

                    if (updatedStatus !== 'Ready') {
                        setNotifiedOrderIds(prev => prev.filter(id => id !== orderId));
                    }

                    return { ...order, status: updatedStatus, items: updatedItems };
                })
            );
        } catch (error) {
            console.error('Failed to update item status', error);
        }
    };

    const handleNotifyWaiterReady = async (orderId: string) => {
        try {
            const order = orders.find(o => o.id === orderId);
            if (!order) {
                throw new Error('Order not found');
            }

            if (order.status === 'Served' || order.status === 'Cancelled' || order.status === 'Accept Pending') {
                alert('Order is not in a valid state to notify waiter yet.');
                return;
            }

            await updateOrderStatus(orderId, 'Ready');

            setOrders(prev =>
                prev.map(order =>
                    order.id === orderId
                        ? { ...order, status: 'Ready' }
                        : order
                )
            );
            setNotifiedOrderIds(prev => (prev.includes(orderId) ? prev : [...prev, orderId]));
            setNotifyMessage(`Waiter notified for order #${orderId}.`);
        } catch (error) {
            console.error('Failed to notify waiter that order is ready', error);
            alert('Failed to notify waiter. Please try again.');
        }
    };

    const handleRestoreOrder = async (orderId: string) => {
        try {
            const restoredOrder = await restoreOrder(orderId);
            setOrders(prev => prev.map(o => (o.id === orderId ? mapSingleOrder(restoredOrder) : o)));
            setNotifyMessage(`Order #${orderId} has been restored.`);
        } catch (error) {
            console.error('Failed to restore order', error);
            alert('Failed to restore order. Please try again.');
        }
    };

    const sortedOrders = useMemo(() => {
        let filtered = orders;
        if (filter === 'active')
            filtered = orders.filter(o => ['Pending', 'In Progress', 'Ready'].includes(o.status));
        else if (filter === 'urgent')
            filtered = orders.filter(o => {
                if (!['Pending', 'In Progress'].includes(o.status)) return false;
                const maxCookTime = Math.max(...o.items.map(i => i.estimatedCookTime), 0);
                // Urgent if (mins + cooking > 15) OR (mins > cooking + 10) OR high priority (>=90)
                return (o.orderedMinutesAgo + maxCookTime > 15) || (o.orderedMinutesAgo > maxCookTime + 10) || o.priority >= 90;
            });
        else if (filter === 'in-progress')
            filtered = orders.filter(o => o.status === 'In Progress');
        else if (filter === 'completed')
            filtered = orders.filter(o => ['Served', 'Redone'].includes(o.status));
        else if (filter === 'cancelled')
            filtered = orders.filter(o => o.status === 'Cancelled');

        if (filter === 'completed' || filter === 'cancelled') {
            return filtered.sort((a, b) => b.orderedMinutesAgo - a.orderedMinutesAgo); // Most recent completed first? wait no, largest minutesAgo is oldest.
        }

        return filtered.sort((a, b) => b.priority - a.priority);
    }, [orders, filter]);

    const selectedOrder = orders.find(o => o.id === selectedOrderId);

    return (<div className="kitchen-menu-page">
        <SideNav/>

        <main className="kitchen-menu-content">
            <Header title="Kitchen Display System" subtitle="Real-time order management • Touch items to update status" />

            {notifyMessage && (
                <Alert variant="success" dismissible onClose={() => setNotifyMessage(null)}>
                    {notifyMessage}
                </Alert>
            )}

            <div className="kitchen-filters">
                {(['active', 'completed', 'cancelled', 'urgent', 'in-progress'] as const).map(f => (
                    <button key={f} className={`filter-btn ${filter === f ? 'active' : ''}`} onClick={() => setFilter(f)}>
                        {f === 'active' && 'Active Orders'}
                        {f === 'completed' && <><Check2Circle className="me-2" /> Completed</>}
                        {f === 'cancelled' && <><XCircle className="me-2" /> Cancelled</>}
                        {f === 'urgent' && <><ExclamationTriangleFill className="me-2" /> Urgent</>}
                        {f === 'in-progress' && <><Fire className="me-2" /> In Progress</>}
                    </button>))}
            </div>


            <div className = "kitchen-layout">
                <div className="order-column">
                    <h5>Active Orders ({sortedOrders.length})</h5>
                    {sortedOrders.map(order => (
                        <OrderCard key={order.id} order={order} selected={selectedOrderId === order.id} onSelect={setSelectedOrderId} />))}
                </div>

                <div className="detail-column">
                    {selectedOrder ? (
                        <OrderDetails
                            order={selectedOrder}
                            updateItemStatus={updateItemStatus}
                            onNotifyWaiterReady={handleNotifyWaiterReady}
                            onRestoreOrder={handleRestoreOrder}
                            waiterNotified={notifiedOrderIds.includes(selectedOrder.id)}
                        />
                    ) : (
                        <div className="no-selection">
                            <h4>Select an order to view details</h4>
                        </div>)}
                </div>
            </div>
        </main>
    </div>);
};

export default KitchenOrderPage;