import {useState} from 'react';
import {Card, Badge, Collapse, Button} from "react-bootstrap";
import Header from '../components/layout/Header';
import './KitchenMenuPage.css';
import SideNav from "../components/layout/SideNav.tsx";
import type {Order} from "../types/Order.ts";


const KitchenMenuPage = () => {
    const [openOrderId, setOpenOrderId] = useState<string | null>(null);

    const [orders, setOrders] = useState<Order[]>([{
        id: 'ORD-002',
        table: 'T-12',
        waiter: 'John',
        orderedMinutesAgo: 71,
        status: 'Pending',
        items: [{name: 'Food 1', quantity: 1, price: 18.99}, {
            name: 'Food 2', quantity: 2, price: 5.99
        }, {name: 'Food 3', quantity: 2, price: 4.50}]
    }]);

    const toggleOrder = (id: string) => {
        setOpenOrderId(prev => (prev === id ? null : id));
    };

    const confirmOrder = (id: string) => {
        setOrders(prev => prev.map(order => order.id === id ? {...order, status: 'In Progress'} : order));
    }

    const cancelOrder = (id: string) => {
        setOrders(prev => prev.map(order => order.id === id ? {...order, status: 'Cancelled'} : order));
    }

    return (<div className="kitchen-menu-page">
        <SideNav/>

        <main className="kitchen-menu-content">
            <Header
                title="Kitchen Dashboard"
                subtitle="Incoming orders awaiting confirmation"
            />

            {orders.map(order => {
                const totalItems = order.items.reduce((sum, item) => sum + item.quantity, 0);
                const totalPrice = order.items.reduce((sum, item) => sum + item.quantity * item.price, 0);

                return (<Card
                    key={order.id}
                    className={`order-card status-${order.status.replace(' ', '-').toLowerCase()}`}
                >

                <Card.Header
                        className="order-card-header"
                        onClick={() => toggleOrder(order.id)}>
                        <div className="order-header-top">
                            <div>
                                <strong>{order.table}</strong>
                                <div className="order-id">{order.id}</div>
                            </div>

                            <div className="order-status">
                                <Badge
                                    bg={order.status === 'Pending' ? 'warning' : order.status === 'In Progress' ? 'info' :
                                        order.status === 'Ready' ? 'primary' : order.status === 'Served' ? 'success' : 'danger'}
                                >
                                    {order.status}
                                </Badge>

                                <span className="order-time">
                                    {order.orderedMinutesAgo} mins ago
                                </span>

                            </div>
                        </div>

                        <div className="order-header-meta">
                            Waiter: {order.waiter} • Ordered{' '}
                            {order.orderedMinutesAgo} min ago •{' '}
                            {totalItems} items
                        </div>
                    </Card.Header>

                    <Collapse in={openOrderId === order.id}>
                        <div>
                            <Card.Body>
                                <div className="order-items">
                                    {order.items.map((item, idx) => (
                                    <div key={idx} className="order-item-row">
                                        <span> x{item.quantity}{' '}{item.name}</span>
                                        <span>£{(item.quantity * item.price).toFixed(2)}</span>
                                    </div>))}
                                </div>

                                <hr/>

                                <div className="order-total">
                                    <strong>Total Items: {totalItems}</strong>
                                    <strong>£{totalPrice.toFixed(2)}</strong>
                                </div>
                            </Card.Body>

                            <Card.Footer className="order-footer">
                                {order.status === 'Pending' && (
                                    <Button variant="success" disabled={order.status !== 'Pending'}
                                        onClick={() => confirmOrder(order.id)}> Confirm Order</Button>)}

                                {order.status === 'Pending' && (
                                <Button variant="danger" onClick={() => cancelOrder(order.id)}> Cancel Order</Button>)}

                                {order.status === 'In Progress' && (
                                    <Button variant="primary" onClick={() =>
                                        setOrders(prev => prev.map(o => o.id === order.id ? {...o, status: 'Ready'} : o))}
                                    >Mark Ready</Button>)}
                            </Card.Footer>
                        </div>
                    </Collapse>
                </Card>);
            })}
        </main>
    </div>);
};

export default KitchenMenuPage;