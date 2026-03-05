import {useEffect, useState} from 'react';
import Header from '../components/layout/Header';
import MenuList from '../components/menu/MenuList';
import {getMenuItems} from '../services/menuService.ts';
import { createOrder, setCustomerTableNumber } from '../services/orderService';
import type {MenuItem} from '../types/MenuItem';
import DietaryFilter, { type DietaryFilterState } from '../components/menu/DietaryFilter';
import './CustomerMenuPage.css';
import SideNav from "../components/layout/SideNav.tsx";
import {
    Button,
    Badge,
    Offcanvas,
    ListGroup,
    ButtonGroup,
    Toast,
    ToastContainer,
    Modal,
    Form,
    FormGroup, FormLabel
} from 'react-bootstrap';

const CustomerMenuPage = () => {
    const [items, setItems] = useState<MenuItem[]>([]);
    const [filters, setFilters] = useState<DietaryFilterState>({
        vegetarian: false,
        glutenFree: false,
        dairyFree: false,
    });
    const [basket, setBasket] = useState<MenuItem[]>([]);
    const [showBasket, setShowBasket] = useState(false);
    const [showError, setShowError] = useState(false);
    const grandTotal = basket.reduce((total, item) => total + item.price, 0);
    const [showCheckout, setShowCheckout] = useState(false);
    const [tableNumber, setTableNumber] = useState('');
    const [isPlacingOrder, setIsPlacingOrder] = useState(false);
    const [showSuccess, setShowSuccess] = useState(false);

    const hasActiveFilters = Object.values(filters).some(Boolean);

    const isGlutenFree = (item: MenuItem) =>
        !item.allergens.some(allergen => allergen.toLowerCase().includes('gluten'));

    const isDairyFree = (item: MenuItem) =>
        !item.allergens.some(allergen => allergen.toLowerCase().includes('dairy'));

    const filteredItems = items.filter(item => {
        if (!item.available) {
            return false;
        }

        if (!hasActiveFilters) {
            return true;
        }

        return (
            (filters.vegetarian && item.vegetarian) ||
            (filters.glutenFree && isGlutenFree(item)) ||
            (filters.dairyFree && isDairyFree(item))
        );
    });

    const handlePlaceOrder = async () => {
        if (!tableNumber.trim()) {
            alert("Please enter a table number");
            return;
        }

        setIsPlacingOrder(true);

        try {
            // 1. Group items to get ID and Quantity (e.g., Pizza x2)
            const groupedItems: Record<string, number> = {};
            basket.forEach(item => {
                groupedItems[item.id] = (groupedItems[item.id] || 0) + 1;
            });

            // 2. Format for service
            const itemsToSend = Object.entries(groupedItems).map(([id, qty]) => ({
                id: id,
                quantity: qty
            }));

            // 3. Send to API
            await createOrder(tableNumber, itemsToSend);
            setCustomerTableNumber(tableNumber);

            // 4. Success handling
            setShowCheckout(false); // Close modal
            setBasket([]);          // Clear basket
            setTableNumber('');     // Clear table input
            setShowSuccess(true);   // Show success toast

        } catch (error) {
            console.error(error);
            alert("Failed to place order. Is the backend running?");
        } finally {
            setIsPlacingOrder(false);
        }
    };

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
        // 1. Calculate how many of this specific item are ALREADY in the basket
        const currentQty = basket.filter(i => i.id === item.id).length;

        // 2. Calculate how much space is left for this item (Max 100)
        const spaceRemaining = 100 - currentQty;

        // 3. If there is no space left at all, show error and exit
        if (spaceRemaining <= 0) {
            setShowError(true);
            return;
        }

        // 4. Determine how many we can ACTUALLY add
        const amountToAdd = Math.min(quantity, spaceRemaining);

        // 5. Add that calculated amount to the basket
        setBasket(prev => [...prev, ...Array(amountToAdd).fill(item)]);

        // 6. If  we hit the cap, show the error
        if (amountToAdd < quantity) {
            setShowError(true);
        }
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

            <DietaryFilter
                filters={filters}
                onChange={setFilters}
                onReset={() =>
                    setFilters({
                        vegetarian: false,
                        glutenFree: false,
                        dairyFree: false,
                    })
                }
            />

            {/* Only show available items */}
            <MenuList
                items={filteredItems}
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
                            <Button variant="success" size="lg" className="w-100"
                            onClick={() => setShowCheckout(true)}>
                                Checkout
                            </Button>
                        </div>
                    </>
                )}
            </Offcanvas.Body>
        </Offcanvas>
        {/* Checkout Popup */}
        <Modal
            show={showCheckout}
            onHide={() => setShowCheckout(false)}
            centered
            >
            <Modal.Header closeButton>
                <Modal.Title>Checkout</Modal.Title>
            </Modal.Header>
            <Modal.Body>
                <Form>
                    <FormGroup className={"mb-3"} controlId={tableNumber}>
                        <FormLabel>Table Number</FormLabel>
                        <Form.Control
                            type="text"
                            placeholder="Enter table number"
                            value={tableNumber}
                            onChange={(e) => setTableNumber(e.target.value)}
                            autoFocus
                            />
                    </FormGroup>
                </Form>
            </Modal.Body>
            <Modal.Footer>
                <Button
                    variant="success"
                    className="w-100"
                    onClick={handlePlaceOrder}
                    disabled={isPlacingOrder || !tableNumber}
                >
                    {isPlacingOrder ? 'Sending...' : 'Place Order'}
                </Button>
                </Modal.Footer>
        </Modal>
        {/* Error Popup Notification */}
        <ToastContainer position="top-center" className="p-3" style={{ zIndex: 1060 }}>
            <Toast
                onClose={() => setShowError(false)}
                show={showError}
                delay={5000}
                autohide
                bg="danger"
            >
                <Toast.Header>
                    <strong className="me-auto text-danger">Error</strong>
                </Toast.Header>
                <Toast.Body className="text-white">
                    Maximum capacity of item added
                </Toast.Body>
            </Toast>
            <Toast onClose={() => setShowSuccess(false)} show={showSuccess} delay={3000} autohide bg="success">
                <Toast.Header><strong className="me-auto text-success">Success</strong></Toast.Header>
                <Toast.Body className="text-white">Order placed successfully!</Toast.Body>
            </Toast>
        </ToastContainer>
    </div>);
};

export default CustomerMenuPage;