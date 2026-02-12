import {useState} from 'react';
import {Card, Badge, Collapse, Button} from "react-bootstrap";
import Header from '../components/layout/Header';
import './KitchenMenuPage.css';
import SideNav from "../components/layout/SideNav.tsx";
import type {Order, OrderItem} from "../types/Order.ts";


const KitchenMenuPage = () => {
    const [openOrderId, setOpenOrderId] = useState<string | null>(null);
    const [selectedItemId, setSelectedItemId] = useState<string | null>(null);

    const [orders, setOrders] = useState<Order[]>([{
        id: 'ORD-002',
        table: 'T-12',
        waiter: 'John',
        orderedMinutesAgo: 71,
        status: 'Pending',
        items: [
            {id: '1', name: 'Food 1', quantity: 1, status: 'Pending'},
            {id: '2', name: 'Food 2', quantity: 1, status: 'Pending'},
            {id: '3', name: 'Food 3', quantity: 2, status: 'Pending'}]
    }]);

    const toggleOrder = (id: string) => {
        setOpenOrderId(prev => (prev === id ? null : id));
        setSelectedItemId(null);
    };

    const updateItemStatus = (orderId: string, itemId: string, newStatus: OrderItem['status']) => {
        setOrders(prev => prev.map(order => {
            if (order.id !== orderId) return order;

            const updatedItems = order.items.map(item => item.id === itemId ? {...item, status: newStatus} : item);

            const allSameStatus = updatedItems.every(item => item.status === updatedItems[0].status);

            return {...order, items: updatedItems, status: allSameStatus ? updatedItems[0].status : order.status};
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