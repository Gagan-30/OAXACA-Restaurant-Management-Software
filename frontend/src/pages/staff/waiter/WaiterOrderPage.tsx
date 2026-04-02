import { useState, useMemo, useEffect, useCallback } from 'react';
import Header from '../../../components/layout/Header';
import '../kitchen/KitchenMenuPage.css';
import SideNav from "../../../components/layout/SideNav.tsx";
import { 
    LayoutTextSidebar, ExclamationTriangleFill, Fire, 
    CurrencyPound, Check2Circle, XCircle 
} from 'react-bootstrap-icons';
import type { KitchenOrder } from "../../../types/Order.ts";
import OrderCard from "../../../components/menu/OrderCard.tsx";
import OrderDetails from "../../../components/menu/OrderDetails.tsx";
import { getWaiterOrders, updateOrderStatus, requestOrderRedo, mapSingleOrder, recalculateOrderTimers } from '../../../services/orderService';
import { getTables } from '../../../services/tableService';
import { getStoredUser } from '../../../services/httpAuth';
import { useWebSocket } from '../../../hooks/useWebSocket';
import { useNotification } from '../../../contexts/NotificationContext';

const WaiterOrderPage = () => {
    const [selectedOrderId, setSelectedOrderId] = useState<string | null>(null);
    const [filter, setFilter] = useState<'all' | 'my-tables' | 'urgent' | 'in-progress' | 'unpaid' | 'completed' | 'cancelled'>('my-tables');
    const [orders, setOrders] = useState<KitchenOrder[]>([]);
    const [myTableNumbers, setMyTableNumbers] = useState<string[]>([]);
    const { showToast } = useNotification();

    const currentUser = getStoredUser()?.username || 'waiter';

    const loadTables = useCallback(async () => {
        try {
            const allTables = await getTables();
            const myTbls = allTables
                .filter(t => t.assignedWaiter?.username === currentUser || !t.assignedWaiter)
                .map(t => `T-${t.tableNumber}`);
            setMyTableNumbers(myTbls);
        } catch (error) {
            console.error('Failed to load tables:', error);
        }
    }, [currentUser]);

    const loadOrders = useCallback(async () => {
        try {
            await loadTables();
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
    }, [loadTables]);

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
        }, 1000);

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
            showToast('Success', `Order #${orderId} accepted.`, 'success');
        } catch (error) {
            console.error("Failed to accept order:", error);
            showToast('Error', "Failed to accept order. Please try again.", 'danger');
        }
    };

    const handleReadyToPickUp = async (orderId: string) => {
        try {
            await updateOrderStatus(orderId, 'Picked Up');
            await loadOrders();
            showToast('Success', `Order #${orderId} picked up by waiter.`, 'success');
        } catch (error) {
            console.error('Failed to mark order as picked up:', error);
            showToast('Error', 'Failed to mark order as picked up. Please try again.', 'danger');
        }
    };

    const handleMarkDelivered = async (orderId: string) => {
        try {
            await updateOrderStatus(orderId, 'Delivered');
            await loadOrders();
            showToast('Success', `Order #${orderId} marked as delivered.`, 'success');
        } catch (error) {
            console.error('Failed to mark order as delivered:', error);
            showToast('Error', 'Failed to mark order as delivered. Please try again.', 'danger');
        }
    };

    const handleCompleteOrder = async (orderId: string) => {
        try {
            await updateOrderStatus(orderId, 'Served');
            await loadOrders();
            showToast('Success', `Order #${orderId} completed successfully.`, 'success');
        } catch (error) {
            console.error('Failed to complete order:', error);
            showToast('Error', 'Failed to complete order. Please try again.', 'danger');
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
            showToast('Success', `Redo requested for order #${orderId}.`, 'success');
        } catch (error) {
            console.error('Failed to request redo:', error);
            showToast('Error', 'Failed to request redo. Please try again.', 'danger');
        }
    };

    const getWaiterStage = (order: KitchenOrder): 'ready' | 'picked-up' | 'delivered' | null => {
        if (order.status === 'Served') return 'delivered';
        if (order.status === 'Ready') {
            if (order.pickedUp) return 'picked-up';
            return 'ready';
        }
        return null;
    };

    const sortedOrders = useMemo(() => {
        let filtered = orders;

        if (filter === 'all') {
            filtered = orders.filter(o => o.status !== 'Served' && o.status !== 'Cancelled');
        } else if (filter === 'my-tables') {
            filtered = orders.filter(o => myTableNumbers.includes(o.table) && o.status !== 'Served' && o.status !== 'Cancelled');
        } else if (filter === 'urgent') {
            filtered = orders.filter(o => (o.status !== 'Served' && o.status !== 'Cancelled') && (o.priority >= 90 || o.orderedMinutesAgo > 30));
        } else if (filter === 'in-progress') {
            filtered = orders.filter(o => o.status === 'In Progress');
        } else if (filter === 'unpaid') {
            filtered = orders.filter(o => o.status === 'Served' && (o.paymentStatus !== 'PAID' || o.tablePaymentRequested));
        } else if (filter === 'completed') {
            filtered = orders.filter(o => o.status === 'Served');
        } else if (filter === 'cancelled') {
            filtered = orders.filter(o => o.status === 'Cancelled');
        }

        if (filter === 'completed' || filter === 'cancelled' || filter === 'unpaid') {
            return filtered.sort((a, b) => b.orderedMinutesAgo - a.orderedMinutesAgo);
        }
        return filtered.sort((a, b) => b.priority - a.priority);
    }, [orders, filter, myTableNumbers]);

    const selectedOrder = orders.find(o => o.id === selectedOrderId);

    return (<div className="kitchen-menu-page">
        <SideNav/>

        <main className="kitchen-menu-content">
            <Header title="Waiter Order Display System" subtitle="Real-time order management • Touch items to update status" />

            <div className="kitchen-filters">
                {(['all', 'my-tables', 'urgent', 'in-progress', 'unpaid', 'completed', 'cancelled'] as const).map(f => (
                    <button key={f} className={`filter-btn ${filter === f ? 'active' : ''}`} onClick={() => setFilter(f)}>
                        {f === 'all' && 'All Active'}
                        {f === 'my-tables' && <><LayoutTextSidebar className="me-2" /> My Tables</>}
                        {f === 'urgent' && <><ExclamationTriangleFill className="me-2" /> Urgent</>}
                        {f === 'in-progress' && <><Fire className="me-2" /> In Progress</>}
                        {f === 'unpaid' && <><CurrencyPound className="me-2" /> Unpaid (Served)</>}
                        {f === 'completed' && <><Check2Circle className="me-2" /> Completed</>}
                        {f === 'cancelled' && <><XCircle className="me-2" /> Cancelled</>}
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
                            onOrderUpdated={loadOrders}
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