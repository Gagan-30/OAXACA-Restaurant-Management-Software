import {useState, useMemo} from 'react';
import Header from '../components/layout/Header';
import './KitchenMenuPage.css';
import SideNav from "../components/layout/SideNav.tsx";
import type {KitchenOrder, KitchenOrderItem} from "../types/Order.ts";
import OrderCard from "../components/menu/OrderCard.tsx";
import OrderDetails from "../components/menu/OrderDetails.tsx";


const KitchenMenuPage = () => {
    const [selectedOrderId, setSelectedOrderId] = useState<string | null>(null);
    const [filter, setFilter] = useState<'all' | 'urgent' | 'in-progress' >('all');

    const [orders, setOrders] = useState<KitchenOrder[]>([
        { id: 'ORD-104', table: 'T-12', waiter: 'Sarah', orderedMinutesAgo: 45, status: 'In Progress', priority: 85, customerCount: 4, items: [
            { id: '1', name: 'Guacamole & Chips', quantity: 1, status: 'Ready', category: 'Appetizers', estimatedCookTime: 5 },
            { id: '2', name: 'Tacos Al Pastor', quantity: 2, status: 'In Progress', category: 'Main Course', allergens: ['Gluten'], notes: 'Extra pineapple', estimatedCookTime: 12 },
            { id: '3', name: 'Enchiladas Verdes', quantity: 1, status: 'Pending', category: 'Main Course', allergens: ['Dairy', 'Gluten'], estimatedCookTime: 15 }]},
        { id: 'ORD-105', table: 'T-08', waiter: 'Mike', orderedMinutesAgo: 8, status: 'Pending', priority: 95, customerCount: 2, items: [
            { id: '4', name: 'Queso Fundido', quantity: 1, status: 'Pending', category: 'Appetizers', allergens: ['Dairy'], estimatedCookTime: 8 },
            { id: '5', name: 'Carne Asada', quantity: 2, status: 'Pending', category: 'Side', notes: 'Medium rare', estimatedCookTime: 18 }]},
        { id: 'ORD-103', table: 'T-15', waiter: 'Sarah', orderedMinutesAgo: 62, status: 'In Progress', priority: 100, customerCount: 6, items: [
            { id: '6', name: 'Elote', quantity: 3, status: 'Ready', category: 'Dessert', allergens: ['Dairy'], estimatedCookTime: 6 },
            { id: '7', name: 'Mole Poblano', quantity: 2, status: 'In Progress', category: 'Beverage', allergens: ['Nuts'], notes: 'No sesame', estimatedCookTime: 20 },
            { id: '8', name: 'Churros', quantity: 3, status: 'Pending', category: 'Dessert', allergens: ['Gluten'], estimatedCookTime: 10 }]}
    ]);

    const updateItemStatus = (orderId: string, itemId: string, newStatus: KitchenOrderItem['status']) => {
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