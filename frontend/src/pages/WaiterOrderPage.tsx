import { useState, useMemo, useEffect } from 'react';
import Header from '../components/layout/Header';
import './KitchenMenuPage.css';
import SideNav from "../components/layout/SideNav.tsx";
import type { KitchenOrder, KitchenOrderItem } from "../types/Order.ts";
import OrderCard from "../components/menu/OrderCard.tsx";
import OrderDetails from "../components/menu/OrderDetails.tsx";
import { getWaiterOrders, updateItemStatusInBackend, updateOrderStatus } from '../services/orderService';

const WaiterOrderPage = () => {
    const [selectedOrderId, setSelectedOrderId] = useState<string | null>(null);
    const [filter, setFilter] = useState<'all' | 'urgent' | 'in-progress'>('all');
    const [orders, setOrders] = useState<KitchenOrder[]>([]);

    // Fetch orders on mount
    useEffect(() => {
        loadOrders();
    }, []);

    const loadOrders = async () => {
        try {
            const fetchedOrders = await getWaiterOrders();
            setOrders(fetchedOrders);
        } catch (error) {
            console.error('Failed to load kitchen orders:', error);
        }
    };

    const handleAcceptOrder = async (orderId: string) => {
        try {
            // 1. Tell Backend: Status -> 'Pending' (So Kitchen can see it)
            await updateOrderStatus(orderId, 'Pending');

            // 2. Update Frontend immediately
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

    const updateItemStatus = async (
        orderId: string, itemId: string, newStatus: KitchenOrderItem['status']) => {
        try {
            // 1. Update the item status in the backend
            await updateItemStatusInBackend(orderId, itemId, newStatus);

            // 2. Update local state
            setOrders(prev => prev.map(order => {
                if (order.id !== orderId) return order;

                const updatedItems = order.items.map(item =>
                    item.id === itemId ? { ...item, status: newStatus } : item
                );

                // 3. Calculate new order status based on all item statuses
                const allCancelled = updatedItems.every(item => item.status === 'Cancelled');
                const allReady = updatedItems.every(item =>
                    item.status === 'Ready' || item.status === 'Cancelled'
                );
                const anyInProgress = updatedItems.some(item => item.status === 'In Progress');
                const anyPending = updatedItems.some(item => item.status === 'Pending');

                let newOrderStatus = order.status;

                //4. Check for all canceled BEFORE checking all ready
                if (allCancelled) {
                    newOrderStatus = 'Cancelled';
                } else if (allReady) {
                    newOrderStatus = 'Ready';
                } else if (anyInProgress) {
                    newOrderStatus = 'In Progress';
                } else if (anyPending) {
                    newOrderStatus = 'Pending';
                }

                // 5. Sync the new order status to backend (fire and forget, no await)
                if (newOrderStatus !== order.status) {
                    updateOrderStatus(orderId, newOrderStatus).catch(err =>
                        console.error('Failed to update order status:', err)
                    );
                }

                return { ...order, items: updatedItems, status: newOrderStatus };
            }));
        } catch (error) {
            console.error("Failed to sync status with backend", error);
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
            <Header title="Waiter Order Display System" subtitle="Real-time order management • Touch items to update status" />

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
                    {selectedOrder ? (
                        <OrderDetails
                            order={selectedOrder}
                            updateItemStatus={updateItemStatus}
                            onAcceptOrder={handleAcceptOrder}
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