import { useState, useMemo, useEffect, useCallback } from 'react';
import Header from '../../../components/layout/Header';
import './KitchenMenuPage.css';
import SideNav from "../../../components/layout/SideNav.tsx";
import type { KitchenOrder, KitchenOrderItem } from "../../../types/Order.ts";
import OrderCard from "../../../components/menu/OrderCard.tsx";
import OrderDetails from "../../../components/menu/OrderDetails.tsx";
import { getKitchenOrders, updateItemStatusInBackend, mapSingleOrder, recalculateOrderTimers } from '../../../services/orderService';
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
    const [filter, setFilter] = useState<'all' | 'urgent' | 'in-progress'>('all');
    const [orders, setOrders] = useState<KitchenOrder[]>([]);

    // WebSocket handler - must be defined before useWebSocket
    const handleOrderUpdate = useCallback((rawOrder: any) => {
        const updatedOrder = mapSingleOrder(rawOrder); // Map backend format to frontend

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

                    return { ...order, status: updatedStatus, items: updatedItems };
                })
            );
        } catch (error) {
            console.error('Failed to update item status', error);
        }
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
            <Header title="Kitchen Display System" subtitle="Real-time order management • Touch items to update status" />

            <div className="kitchen-filters">
                {(['all', 'urgent', 'in-progress'] as const).map(f => (
                    <button key={f} className={`filter-btn ${filter === f ? 'active' : ''}`} onClick={() => setFilter(f)}>
                        {f === 'all' ? 'All Orders' : f === 'urgent' ? '⚠️ Urgent' : '🔥 In Progress'}
                    </button>))}
            </div>


            <div className = "kitchen-layout">
                <div className="order-column">
                    <h5>Active Orders ({sortedOrders.length})</h5>
                    {sortedOrders.map(order => (
                        <OrderCard key={order.id} order={order} selected={selectedOrderId === order.id} onSelect={setSelectedOrderId} />))}
                </div>

                <div className="detail-column">
                    {selectedOrder ? (<OrderDetails order={selectedOrder} updateItemStatus={updateItemStatus}/>) : (
                        <div className="no-selection">
                            <h4>Select an order to view details</h4>
                        </div>)}
                </div>
            </div>
        </main>
    </div>);
};

export default KitchenOrderPage;