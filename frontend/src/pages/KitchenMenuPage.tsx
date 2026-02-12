import {useState} from 'react';
import {Card, Badge, Collapse, Button} from "react-bootstrap";
import Header from '../components/layout/Header';
import './KitchenMenuPage.css';
import SideNav from "../components/layout/SideNav.tsx";
import type {KitchenOrder, KitchenOrderItem, OrderItem} from "../types/Order.ts";


const KitchenMenuPage = () => {
    const [openOrderId, setOpenOrderId] = useState<string | null>(null);
    const [selectedItemId, setSelectedItemId] = useState<string | null>(null);
    const [filter, setFilter] = useState<'All' | 'Pending' | 'In Progress' | 'Ready' | 'Served' | 'Cancelled'>('All');

    const [orders, setOrders] = useState<KitchenOrder[]>([
        { id: 'ORD-104', table: 'T-12', waiter: 'Sarah', orderedMinutesAgo: 45, status: 'In Progress', priority: 85, customerCount: 4, items: [
            { id: '1', name: 'Guacamole & Chips', quantity: 1, status: 'Ready', course: 'Appetizers', estimatedCookTime: 5 },
            { id: '2', name: 'Tacos Al Pastor', quantity: 2, status: 'In Progress', course: 'Main Course', allergens: ['Gluten'], notes: 'Extra pineapple', estimatedCookTime: 12 },
            { id: '3', name: 'Enchiladas Verdes', quantity: 1, status: 'Pending', course: 'Main Course', allergens: ['Dairy', 'Gluten'], estimatedCookTime: 15 }]},
        { id: 'ORD-105', table: 'T-08', waiter: 'Mike', orderedMinutesAgo: 8, status: 'Pending', priority: 95, customerCount: 2, items: [
            { id: '4', name: 'Queso Fundido', quantity: 1, status: 'Pending', course: 'Appetizers', allergens: ['Dairy'], estimatedCookTime: 8 },
            { id: '5', name: 'Carne Asada', quantity: 2, status: 'Pending', course: 'Side', notes: 'Medium rare', estimatedCookTime: 18 }]},
        { id: 'ORD-103', table: 'T-15', waiter: 'Sarah', orderedMinutesAgo: 62, status: 'In Progress', priority: 100, customerCount: 6, items: [
            { id: '6', name: 'Elote', quantity: 3, status: 'Ready', course: 'Dessert', allergens: ['Dairy'], estimatedCookTime: 6 },
            { id: '7', name: 'Mole Poblano', quantity: 2, status: 'In Progress', course: 'Beverage', allergens: ['Nuts'], notes: 'No sesame', estimatedCookTime: 20 },
            { id: '8', name: 'Churros', quantity: 3, status: 'Pending', course: 'Dessert', allergens: ['Gluten'], estimatedCookTime: 10 }]}
    ]);

    const toggleOrder = (id: string) => {
        setOpenOrderId(prev => (prev === id ? null : id));
        setSelectedItemId(null);
    };

    const updateItemStatus = (orderId: string, itemId: string, newStatus: KitchenOrderItem['status']) => {
        setOrders(prev => prev.map(order => {
            if (order.id !== orderId) return order;

            const updatedItems = order.items.map(item => item.id === itemId ? {...item, status: newStatus} : item);
            const allReady = updatedItems.every(item => item.status === 'Ready');
            const anyInProgress = updatedItems.some(item => item.status === 'In Progress');
            const anyPending = updatedItems.some(item => item.status === 'Pending');

            let newOrderStatus = order.status;
            if (allReady) newOrderStatus = 'Ready';
            else if (anyInProgress) newOrderStatus = 'In Progress';
            else if (anyPending) newOrderStatus = 'Pending';

            return {...order, items: updatedItems, status: newOrderStatus};
        }));
    };




    const getNextItemStatus = (status: OrderItem['status']): OrderItem['status'] => {
        switch (status) {
            case 'Pending':
                return 'In Progress';
            case 'In Progress':
                return 'Ready';
            default:
                return status;
        }
    };

    return (<div className="kitchen-menu-page">
        <SideNav/>

        <main className="kitchen-menu-content">
            <Header
                title="Kitchen Dashboard"
                subtitle="Track individual item statuses and manage orders efficiently"
            />

            {orders.map(order => {
                const totalItems = order.items.reduce((sum, item) => sum + item.quantity, 0);

                return (<Card key={order.id}
                              className={`order-card status-${order.status.replace(' ', '-').toLowerCase()}`}>

                    <Card.Header
                        className="order-card-header"
                        onClick={() => toggleOrder(order.id)}>
                        <div className="order-header-top">
                            <div>
                                <strong>{order.table}</strong>
                                <div className="order-id">{order.id}</div>
                            </div>

                            <Badge bg={order.status === 'Pending' ? 'warning' : order.status === 'In Progress' ? 'info' :
                                order.status === 'Ready' ? 'primary' : order.status === 'Served' ? 'success' : 'danger'}>
                                {order.status}
                            </Badge>
                        </div>

                        <div className="order-header-meta">
                            Waiter: {order.waiter} • Ordered{' '}
                            {order.orderedMinutesAgo} min ago
                            •{' '}{totalItems} items
                        </div>
                    </Card.Header>

                    <Collapse in={openOrderId === order.id}>
                        <div>
                            <Card.Body>
                                <div className="order-items">
                                    {order.items.map((item) => (
                                        <div key={item.id} className={`order-item-row ${selectedItemId === item.id ? 'selected' : ''}`}
                                             onClick={() => setSelectedItemId(item.id)}>
                                            <span> x{item.quantity}{' '}{item.name}</span>

                                            <Badge bg={item.status === 'Pending' ? 'warning' : item.status === 'In Progress' ? 'info' :
                                                item.status === 'Ready' ? 'primary' : item.status === 'Served' ? 'success' : 'danger'}>
                                                {item.status}
                                            </Badge>
                                        </div>))}
                                </div>

                                <hr/>

                                <strong>Total Items: {totalItems}</strong>
                            </Card.Body>

                            <Card.Footer className="order-footer">
                                {selectedItemId && order.status !== 'Cancelled' && (<>
                                        <Button
                                            variant="success"
                                            onClick={() => updateItemStatus(order.id, selectedItemId, 'In Progress')}>
                                            Confirm Item
                                        </Button>

                                        <Button
                                            variant="primary" onClick={() => updateItemStatus(order.id, selectedItemId,
                                            getNextItemStatus(order.items.find(i => i.id === selectedItemId)!.status))}>
                                            Advance Item Status
                                        </Button>

                                        <Button
                                            variant="danger" onClick={() => {
                                                if (window.confirm("Are you sure you want to cancel this item?")) {
                                                    updateItemStatus(order.id, selectedItemId, 'Cancelled');
                                                }}}>
                                            Cancel Item
                                        </Button>
                                    </>)}
                            </Card.Footer>
                        </div>
                    </Collapse>
                </Card>);
            })}
        </main>
    </div>);
};

export default KitchenMenuPage;