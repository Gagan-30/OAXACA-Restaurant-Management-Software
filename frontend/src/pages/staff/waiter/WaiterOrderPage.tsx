import { useState, useMemo, useEffect, useCallback } from 'react';
import Header from '../../../components/layout/Header';
import '../kitchen/KitchenMenuPage.css';
import SideNav from "../../../components/layout/SideNav.tsx";
import { Alert } from 'react-bootstrap';
import type { KitchenOrder } from "../../../types/Order.ts";
import OrderCard from "../../../components/menu/OrderCard.tsx";
import OrderDetails from "../../../components/menu/OrderDetails.tsx";
import { getWaiterOrders, updateOrderStatus, requestOrderRedo, mapSingleOrder, recalculateOrderTimers } from '../../../services/orderService';
import { useWebSocket } from '../../../hooks/useWebSocket';

const WaiterOrderPage = () => {
    const [selectedOrderId, setSelectedOrderId] = useState<string | null>(null);
    const [filter, setFilter] = useState<'all' | 'urgent' | 'in-progress'>('all');
    const [orders, setOrders] = useState<KitchenOrder[]>([]);
    const [waiterMessage, setWaiterMessage] = useState<string | null>(null);
    const [pickedUpOrderIds, setPickedUpOrderIds] = useState<string[]>([]);
    const [deliveredOrderIds, setDeliveredOrderIds] = useState<string[]>([]);

    const loadOrders = useCallback(async () => {
        try {
            const fetchedOrders = await getWaiterOrders();
            setOrders(fetchedOrders);
            setSelectedOrderId(prev => {
                if (prev && fetchedOrders.some(order => order.id === prev)) {
                    return prev;
                }

                const firstReadyOrder = fetchedOrders.find(order => order.status === 'Ready');
                return firstReadyOrder?.id || fetchedOrders[0]?.id || null;
            });
        } catch (error) {
            console.error('Failed to load orders:', error);
        }
    }, []);

    // WebSocket handler
    const handleOrderUpdate = useCallback((rawOrder: any) => {
        const updatedOrder = mapSingleOrder(rawOrder);

        setOrders(prev => {
            const exists = prev.find(o => o.id === updatedOrder.id);
            if (exists) {
                return prev.map(o => o.id === updatedOrder.id ? updatedOrder : o);
            } else {
                return [updatedOrder, ...prev];
            }
        });

        if (updatedOrder.status === 'Ready') {
            setSelectedOrderId(updatedOrder.id);
        }
    }, []);

    const refreshOrderTimers = useCallback(() => {
        setOrders(prev => recalculateOrderTimers(prev));
    }, []);

    const handleNotification = useCallback(() => {
        loadOrders();
    }, [loadOrders]);

    useWebSocket(handleOrderUpdate, refreshOrderTimers, handleNotification);

    // Fetch orders on mount
    useEffect(() => {
        loadOrders();
    }, [loadOrders]);

    useEffect(() => {
        const intervalId = setInterval(() => {
            loadOrders();
        }, 5000);

        return () => clearInterval(intervalId);
    }, [loadOrders]);

    useEffect(() => {
        const handleFocusRefresh = () => {
            loadOrders();
        };

        const handleVisibilityChange = () => {
            if (document.visibilityState === 'visible') {
                loadOrders();
            }
        };

        window.addEventListener('focus', handleFocusRefresh);
        document.addEventListener('visibilitychange', handleVisibilityChange);

        return () => {
            window.removeEventListener('focus', handleFocusRefresh);
            document.removeEventListener('visibilitychange', handleVisibilityChange);
        };
    }, [loadOrders]);

    const handleAcceptOrder = async (orderId: string) => {
        try {
            await updateOrderStatus(orderId, 'Pending');

            // Optimistic update
            setOrders(prev => prev.map(order =>
                order.id === orderId
                    ? { ...order, status: 'Pending' }
                    : order
            ));
        } catch (error) {
            console.error("Failed to accept order:", error);
            alert("Failed to accept order. Please try again.");
        }
    };

    const handleReadyToPickUp = async (orderId: string) => {
        try {
            setPickedUpOrderIds(prev => (prev.includes(orderId) ? prev : [...prev, orderId]));
            setDeliveredOrderIds(prev => prev.filter(id => id !== orderId));
            setWaiterMessage(`Order #${orderId} picked up by waiter.`);
        } catch (error) {
            console.error('Failed to mark order as picked up:', error);
            alert('Failed to mark order as picked up. Please try again.');
        }
    };

    const handleMarkDelivered = async (orderId: string) => {
        setDeliveredOrderIds(prev => (prev.includes(orderId) ? prev : [...prev, orderId]));
        setWaiterMessage(`Order #${orderId} marked as delivered.`);
    };

    const handleCompleteOrder = async (orderId: string) => {
        try {
            await updateOrderStatus(orderId, 'Served');

            setOrders(prev => prev.map(order =>
                order.id === orderId
                    ? { ...order, status: 'Served' }
                    : order
            ));

            setPickedUpOrderIds(prev => prev.filter(id => id !== orderId));
            setDeliveredOrderIds(prev => prev.filter(id => id !== orderId));
            setWaiterMessage(`Order #${orderId} completed successfully.`);
        } catch (error) {
            console.error('Failed to complete order:', error);
            alert('Failed to complete order. Please try again.');
        }
    };

    const handleRedoOrder = async (orderId: string) => {
        try {
            await requestOrderRedo(orderId);

            setOrders(prev => prev.map(order =>
                order.id === orderId
                    ? { ...order, status: 'In Progress' }
                    : order
            ));

            setPickedUpOrderIds(prev => prev.filter(id => id !== orderId));
            setDeliveredOrderIds(prev => prev.filter(id => id !== orderId));
            setWaiterMessage(`Redo requested for order #${orderId}.`);
        } catch (error) {
            console.error('Failed to request redo:', error);
            alert('Failed to request redo. Please try again.');
        }
    };

    const getWaiterStage = (order: KitchenOrder): 'ready' | 'picked-up' | 'delivered' | null => {
        if (order.status !== 'Ready') return null;
        if (deliveredOrderIds.includes(order.id)) return 'delivered';
        if (pickedUpOrderIds.includes(order.id)) return 'picked-up';
        return 'ready';
    };

    const sortedOrders = useMemo(() => {
        let filtered = orders;
        if (filter === 'urgent')
            filtered = orders.filter(o => o.priority >= 90 || o.orderedMinutesAgo > 30);
        else if (filter === 'in-progress')
            filtered = orders.filter(o => o.status === 'In Progress');

        return filtered.sort((a, b) => b.priority - a.priority);
    }, [orders, filter]);

    const selectedOrder = orders.find(o => o.id === selectedOrderId);

    return (<div className="kitchen-menu-page">
        <SideNav/>

        <main className="kitchen-menu-content">
            <Header title="Waiter Order Display System" subtitle="Real-time order management • Touch items to update status" />

            {waiterMessage && (
                <Alert variant="success" dismissible onClose={() => setWaiterMessage(null)}>
                    {waiterMessage}
                </Alert>
            )}

            <div className="kitchen-filters">
                {(['all', 'urgent', 'in-progress'] as const).map(f => (
                    <button key={f} className={`filter-btn ${filter === f ? 'active' : ''}`} onClick={() => setFilter(f)}>
                        {f === 'all' ? 'All Orders' : f === 'urgent' ? '⚠️ Urgent' : '🔥 In Progress'}
                    </button>))}
            </div>

            <div className="kitchen-layout">
                <div className="order-column">
                    <h5>Active Orders ({sortedOrders.length})</h5>
                    {sortedOrders.map(order => (
                        <OrderCard key={order.id} order={order} selected={selectedOrderId === order.id} onSelect={setSelectedOrderId} />))}
                </div>

                <div className="detail-column">
                    {selectedOrder ? (
                        <OrderDetails
                            order={selectedOrder}
                            onAcceptOrder={handleAcceptOrder}
                            onReadyToPickUp={handleReadyToPickUp}
                            onMarkDelivered={handleMarkDelivered}
                            onCompleteOrder={handleCompleteOrder}
                            onRedoOrder={handleRedoOrder}
                            waiterStage={getWaiterStage(selectedOrder) || undefined}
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

export default WaiterOrderPage;