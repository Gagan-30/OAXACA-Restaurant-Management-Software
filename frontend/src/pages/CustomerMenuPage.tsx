import {useEffect, useState} from 'react';
import Header from '../components/layout/Header';
import MenuList from '../components/menu/MenuList';
import {getMenuItems} from '../services/menuService.ts';
import type {MenuItem} from '../types/MenuItem';
import './CustomerMenuPage.css';
import SideNav from "../components/layout/SideNav.tsx";
import { Button, Badge, Offcanvas, ListGroup } from 'react-bootstrap';

const CustomerMenuPage = () => {
    const [items, setItems] = useState<MenuItem[]>([]);
    const [basket, setBasket] = useState<MenuItem[]>([]);
    const [showBasket, setShowBasket] = useState(false);

    const grandTotal = basket.reduce((total, item) => total + item.price, 0);

    const getGroupedItems = () => {
        const grouped: Record<string, MenuItem & { count: number }> = {};
        basket.forEach(item => {
            if (!grouped[item.id]) {
                grouped[item.id] = { ...item, count: 0 };
            }
            grouped[item.id].count += 1;
        });
        return Object.values(grouped);
    };
    const handleAddToBasket = (item: MenuItem, quantity: number) => {
        // We still keep the basket array for future use, but add the quantity logic
        setBasket(prev => [...prev, ...Array(quantity).fill(item)]);

    };

    useEffect(() => {
        getMenuItems()
            .then(data => setItems(data.filter(i => i.available)))
            .catch(console.error);
    }, []);

    return (<div className="customer-menu-page">
        <SideNav/>

        <main className="customer-menu-content">
            <div className="d-flex justify-content-between align-items-start mb-4">
                <Header
                    title="Menu"
                    subtitle="Please inform staff of any allergies"
                />

                <Button
                    variant="primary"
                    className="d-flex align-items-center gap-2 px-4 py-2 shadow-sm"
                    onClick={() => setShowBasket(true)}
                >
                    <span>🛒</span>
                    Order Summary
                    <Badge bg="light" text="dark" pill>
                        {basket.length}
                    </Badge>
                </Button>
            </div>

            {/* Only show available items */}
            <MenuList
                items={items.filter(item => item.available)}
                setItems={() => {
                }}
                readonly
                onAddToBasket={handleAddToBasket}
            />
        </main>
        {/* Order Summary Overlap */}
        <Offcanvas
            show={showBasket}
            onHide={() => setShowBasket(false)}
            placement="end"
            backdrop={true} // This dims the background
        >

            <Offcanvas.Header closeButton>
                <Offcanvas.Title>Order Summary</Offcanvas.Title>
            </Offcanvas.Header>
            <Offcanvas.Body className="d-flex flex-column">
                {basket.length === 0 ? (
                    <p className="text-muted text-center my-5">Your basket is empty.</p>
                ) : (
                    <>
                        <ListGroup variant="flush" className="flex-grow-1 overflow-auto">
                            {getGroupedItems().map(item => (
                                <ListGroup.Item key={item.id} className="d-flex justify-content-between align-items-start px-0">
                                    <div className="ms-2 me-auto">
                                        <div className="fw-bold">{item.name}</div>
                                        <small className="text-muted">
                                            {item.count} x £{item.price.toFixed(2)}
                                        </small>
                                    </div>
                                    <span className="fw-bold">
                                        £{(item.count * item.price).toFixed(2)}
                                    </span>
                                </ListGroup.Item>
                            ))}
                        </ListGroup>

                        {/* Grand Total Footer */}
                        <div className="border-top pt-3 mt-3">
                            <div className="d-flex justify-content-between align-items-center mb-3">
                                <h4>Total</h4>
                                <h4 className="text-primary">£{grandTotal.toFixed(2)}</h4>
                            </div>
                            <Button variant="success" size="lg" className="w-100">
                                Checkout
                            </Button>
                        </div>
                    </>
                )}
            </Offcanvas.Body>
        </Offcanvas>
    </div>);
};

export default CustomerMenuPage;