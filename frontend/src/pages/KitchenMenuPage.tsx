import {useState, useMemo, useEffect} from 'react';
import Header from '../components/layout/Header';
import './KitchenMenuPage.css';
import SideNav from "../components/layout/SideNav.tsx";
import type {KitchenOrder, KitchenOrderItem} from "../types/Order.ts";
import OrderCard from "../components/menu/OrderCard.tsx";
import OrderDetails from "../components/menu/OrderDetails.tsx";
import { getKitchenOrders, updateItemStatusInBackend } from '../services/orderService';


const KitchenMenuPage = () => {
    const [selectedOrderId, setSelectedOrderId] = useState<string | null>(null);
    const [filter, setFilter] = useState<'all' | 'urgent' | 'in-progress' >('all');

    const [orders, setOrders] = useState<KitchenOrder[]>([]); // Start empty

    // Poll backend every 5 seconds
    useEffect(() => {
        const fetchOrders = async () => {
            try {
                const data = await getKitchenOrders();
                setOrders(data);
            } catch (error) {
                console.error("Failed to fetch kitchen orders", error);
            }
        };

        fetchOrders();
        const interval = setInterval(fetchOrders, 5000); // Poll

        return () => clearInterval(interval); // Cleanup
    }, []);

    const updateItemStatus = async(orderId: string, itemId: string, newStatus: KitchenOrderItem['status']) => {
        setOrders(prev => prev.map(order => {
            if (order.id !== orderId) return order;

            const updatedItems = order.items.map(item => item.id === itemId ? {...item, status: newStatus} : item);
            const allReady = updatedItems.every(item => item.status === 'Ready' || item.status === 'Cancelled');
            const anyInProgress = updatedItems.some(item => item.status === 'In Progress');
            const anyPending = updatedItems.some(item => item.status === 'Pending');

            let newOrderStatus = order.status;
            if (allReady) newOrderStatus = 'Ready';
            else if (anyInProgress) newOrderStatus = 'In Progress';
            else if (anyPending) newOrderStatus = 'Pending';

            return {...order, items: updatedItems, status: newOrderStatus};
        }));
        try {
            await updateItemStatusInBackend(orderId, itemId, newStatus);
        } catch (error) {
            console.error("Failed to sync status with backend", error);
        }
    };

    const sortedOrders = useMemo(() => {
        let filtered = orders;
        if (filter === 'urgent') filtered = orders.filter(o => o.priority >= 90 || o.orderedMinutesAgo > 30);
        else if (filter === 'in-progress') filtered = orders.filter(o => o.status === 'In Progress');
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

export default KitchenMenuPage;