import {useEffect, useState} from 'react';
import Header from '../components/layout/Header';
import MenuList from '../components/menu/MenuList';
import {getMenuItems} from '../services/menuService.ts';
import type {MenuItem} from '../types/MenuItem';
import './CustomerMenuPage.css';
import SideNav from "../components/layout/SideNav.tsx";
import { Button, Badge, Offcanvas, ListGroup, ButtonGroup} from 'react-bootstrap';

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

    const handleRemoveOne = (itemId: string) => {
        const index = basket.findIndex(i => i.id === itemId);
        if (index !== -1) {
            const newBasket = [...basket];
            newBasket.splice(index, 1);
            setBasket(newBasket);
        }
    };

    // Remove all instances of an item (Logic: Filter out everything with that ID)
    const handleRemoveLine = (itemId: string) => {
        setBasket(prev => prev.filter(i => i.id !== itemId));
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
                                <ListGroup.Item key={item.id} className="d-flex flex-column gap-2 px-0 py-3">
                                    <div className="d-flex justify-content-between align-items-start w-100">
                                        <div className="fw-bold">{item.name}</div>
                                        <div className="fw-bold">£{(item.count * item.price).toFixed(2)}</div>
                                    </div>

                                    <div className="d-flex justify-content-between align-items-center w-100">
                                        <small className="text-muted">£{item.price.toFixed(2)} each</small>

                                        <div className="d-flex align-items-center gap-2">
                                            {/* Quantity Controls */}
                                            <ButtonGroup size="sm">
                                                <Button
                                                    variant="outline-secondary"
                                                    onClick={() => handleRemoveOne(item.id)}
                                                >
                                                    -
                                                </Button>
                                                <Button variant="outline-secondary" disabled style={{width: '40px', color: 'black', borderColor: '#6c757d'}}>
                                                    {item.count}
                                                </Button>
                                                <Button
                                                    variant="outline-secondary"
                                                    onClick={() => handleAddToBasket(item, 1)}
                                                >
                                                    +
                                                </Button>
                                            </ButtonGroup>

                                            {/* Delete Line Button */}
                                            <Button
                                                variant="outline-danger"
                                                size="sm"
                                                onClick={() => handleRemoveLine(item.id)}
                                                title="Remove all"
                                            >
                                                ✕
                                            </Button>
                                        </div>
                                    </div>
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