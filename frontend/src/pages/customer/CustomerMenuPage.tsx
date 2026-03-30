import {useEffect, useState} from 'react';
import Header from '../../components/layout/Header';
import MenuList from '../../components/menu/MenuList';
import {getMenuItems} from '../../services/menuService.ts';
import { createOrder, getCustomerTableNumber, setCustomerTableNumber } from '../../services/orderService';
import { getTables } from '../../services/tableService';
import type {MenuItem} from '../../types/MenuItem';
import type { RestaurantTable } from '../../types/Table';
import DietaryFilter, { type DietaryFilterState } from '../../components/menu/DietaryFilter';
import CategoryFilter, { type Category } from '../../components/menu/CategoryFilter';
import './CustomerMenuPage.css';
import SideNav from "../../components/layout/SideNav.tsx";
import { useWebSocket } from '../../hooks/useWebSocket';
import { Button, Badge, Offcanvas, ListGroup, ButtonGroup, Toast, ToastContainer, Modal, Form, FormGroup, FormLabel } from 'react-bootstrap';
import { Cart4, Dash, Plus, Trash } from 'react-bootstrap-icons';

type BasketItem = MenuItem & {
    selectedIngredients: string[];
    specialRequest: string;
};

type GroupedBasketItem = BasketItem & {
    count: number;
    groupKey: string;
};

const getBasketGroupKey = (item: BasketItem): string => {
    const ingredientsKey = (item.selectedIngredients ?? []).join('|');
    const requestKey = (item.specialRequest ?? '').trim();
    return `${item.id}::${ingredientsKey}::${requestKey}`;
};

const CustomerMenuPage = () => {
    const [items, setItems] = useState<MenuItem[]>([]);
    const [tables, setTables] = useState<RestaurantTable[]>([]);
    const [filters, setFilters] = useState<DietaryFilterState>({
        vegetarian: false,
        halal: false,
        glutenFree: false,
        dairyFree: false,
    });
    const [selectedCategory, setSelectedCategory] = useState<Category>('All');
    const [basket, setBasket] = useState<BasketItem[]>(() => {
        const storedBasket = localStorage.getItem('customerBasket');
        if (storedBasket) {
            try {
                return JSON.parse(storedBasket);
            } catch (err) {
                console.error('Failed to parse basket from localStorage:', err);
                return [];
            }
        }
        return [];
    });
    const [showBasket, setShowBasket] = useState(false);
    const [showError, setShowError] = useState(false);
    const [errorMessage, setErrorMessage] = useState('');
    const grandTotal = basket.reduce((total, item) => total + item.price, 0);
    const [showCheckout, setShowCheckout] = useState(false);
    const [showCustomize, setShowCustomize] = useState(false);
    const [pendingItem, setPendingItem] = useState<MenuItem | null>(null);
    const [pendingQuantity, setPendingQuantity] = useState(1);
    const [selectedIngredients, setSelectedIngredients] = useState<string[]>([]);
    const [specialRequest, setSpecialRequest] = useState('');
    const [tableNumber, setTableNumber] = useState(() => getCustomerTableNumber() || '');
    const [guestCount, setGuestCount] = useState(1);
    const [isPlacingOrder, setIsPlacingOrder] = useState(false);
    const [showSuccess, setShowSuccess] = useState(false);

    // Sync table number to localStorage whenever it changes
    useEffect(() => {
        if (tableNumber) {
            setCustomerTableNumber(tableNumber);
        }
    }, [tableNumber]);

    // Ensure customer receives real-time notifications (e.g. order status updates)
    useWebSocket(() => {
        // no-op; we only want to receive notifications via the global NotificationContext
    });

    // Save basket to localStorage
    useEffect(() => {
        localStorage.setItem('customerBasket', JSON.stringify(basket));
    }, [basket]);



    const filteredItems = items.filter(item => {
        // Stop hiding unavailable items by default, so they show up as 'Out of Stock' instead.

        // Category Filter
        if (selectedCategory !== 'All') {
            const itemCat = item.category.toLowerCase().replace('_', ' ');
            const selectedCat = selectedCategory.toLowerCase().replace('_', ' ');
            if (itemCat !== selectedCat) return false;
        }

        // Dietary Filters
        if (filters.vegetarian && !item.vegetarian) return false;
        if (filters.halal && !item.halal) return false;
        if (filters.glutenFree && !item.glutenFree) return false;
        if (filters.dairyFree && !item.dairyFree) return false;

        return true;
    });

    const handlePlaceOrder = async () => {
        const numTable = parseInt(tableNumber);
        if (isNaN(numTable)) {
            setErrorMessage("Please enter a valid table number");
            setShowError(true);
            return;
        }

        const table = tables.find(t => t.tableNumber === numTable);
        if (!table) {
            setErrorMessage(`Table ${numTable} does not exist. Please check your table number.`);
            setShowError(true);
            return;
        }

        if (guestCount < 1) {
            setErrorMessage("Please enter the number of guests (minimum 1).");
            setShowError(true);
            return;
        }

        if (guestCount > (table.capacity || 0)) {
            setErrorMessage(`Table ${numTable} only has a capacity of ${table.capacity} guests. Please reduce the number of guests.`);
            setShowError(true);
            return;
        }

        setIsPlacingOrder(true);

        try {
            // 1. Group items to get ID and Quantity (e.g., Pizza x2)
            const groupedItems: Record<string, { id: string; quantity: number; specialInstructions?: string }> = {};
            basket.forEach(item => {
                const key = getBasketGroupKey(item);

                if (!groupedItems[key]) {
                    const instructionParts: string[] = [];
                    if (item.selectedIngredients.length > 0) {
                        instructionParts.push(`Ingredients: ${item.selectedIngredients.join(', ')}`);
                    }
                    if (item.specialRequest.trim()) {
                        instructionParts.push(`Request: ${item.specialRequest.trim()}`);
                    }
            // 2. Format for service
                    groupedItems[key] = {
                        id: item.id, quantity: 0,
                        specialInstructions: instructionParts.length > 0 ? instructionParts.join(' | ') : undefined,
                    };
                }

                groupedItems[key].quantity += 1;
            });

            const itemsToSend = Object.values(groupedItems);

            // 3. Send to API
            await createOrder(tableNumber, itemsToSend, guestCount);
            setCustomerTableNumber(tableNumber);

            // 4. Success handling
            setShowCheckout(false); // Close modal
            setBasket([]);          // Clear basket
            setTableNumber('');     // Clear table input
            setGuestCount(1);       // Clear guest input
            setShowSuccess(true);   // Show success toast

        } catch (error: any) {
            console.error(error);
            const msg = error.message || "Failed to place order. Please try again.";
            setErrorMessage(msg);
            setShowError(true);
        } finally {
            setIsPlacingOrder(false);
        }
    };

    const getGroupedItems = (): GroupedBasketItem[] => {
        const grouped: Record<string, GroupedBasketItem> = {};
        basket.forEach(item => {
            const key = getBasketGroupKey(item);
            if (!grouped[key]) {
                grouped[key] = { ...item, count: 0, groupKey: key };
            }
            grouped[key].count += 1;
        });
        return Object.values(grouped);
    };

    const addConfiguredItemToBasket = (configuredItem: BasketItem, quantity: number) => {
        // 1. Calculate how many of this specific item are ALREADY in the basket
        const currentQtyInBasket = basket.filter(i => i.id === configuredItem.id).length;
        
        // 2. Find the item in the fresh menu items list to get its current stock
        const freshItem = items.find(i => i.id === configuredItem.id);
        const availableStock = freshItem?.quantity ?? 100; // Default to 100 if unknown

        // 3. Calculate how much we can ACUTALLY add based on stock AND capacity limit
        const capacityRemaining = 100 - currentQtyInBasket;
        const stockRemaining = availableStock - currentQtyInBasket;
        
        const effectiveLimit = Math.min(capacityRemaining, stockRemaining);

        // 4. If there is no space left at all, show error and exit
        if (effectiveLimit <= 0) {
            setErrorMessage(stockRemaining <= 0 
                ? `No more ${configuredItem.name} available in stock.`
                : `Maximum capacity for ${configuredItem.name} reached in basket.`);
            setShowError(true);
            return;
        }
        
        // 5. Determine how many we can ACTUALLY add
        const amountToAdd = Math.min(quantity, effectiveLimit);

        // 6. Add that calculated amount to the basket
        setBasket(prev => [...prev, ...Array(amountToAdd).fill(configuredItem)]);

        // 7. If we hit the cap/stock limit, show the error
        if (amountToAdd < quantity) {
            setErrorMessage(amountToAdd < (availableStock - currentQtyInBasket)
                ? 'Partial amount added. Maximum capacity reached.'
                : `Partial amount added. Only ${availableStock} in total available.`);
            setShowError(true);
        }
    };

    const handleAddToBasket = (item: MenuItem, quantity: number) => {
        setPendingItem(item);
        setPendingQuantity(quantity);
        setSelectedIngredients(item.ingredients ?? []);
        setSpecialRequest('');
        setShowCustomize(true);
    };

    const confirmAddToBasket = () => {
        if (!pendingItem) return;

        const configuredItem: BasketItem = {
            ...pendingItem,
            selectedIngredients: selectedIngredients,
            specialRequest: specialRequest,
        };

        addConfiguredItemToBasket(configuredItem, pendingQuantity);
        setShowCustomize(false);
        setPendingItem(null);
        setPendingQuantity(1);
    };

    const handleRemoveOne = (groupKey: string) => {
        const index = basket.findIndex(i => getBasketGroupKey(i) === groupKey);
        if (index !== -1) {
            const newBasket = [...basket];
            newBasket.splice(index, 1);
            setBasket(newBasket);
        }
    };

    // Remove all instances of an item (Logic: Filter out everything with that ID)
    const handleRemoveLine = (groupKey: string) => {
        setBasket(prev => prev.filter(i => getBasketGroupKey(i) !== groupKey));
    };

    const toggleIngredientSelection = (ingredient: string, checked: boolean) => {
        if (checked) {
            setSelectedIngredients(prev => [...prev, ingredient]);
            return;
        }
        setSelectedIngredients(prev => prev.filter(i => i !== ingredient));
    };

    useEffect(() => {
        getMenuItems()
            .then(data => setItems(data))
            .catch(console.error);
        
        getTables()
            .then(setTables)
            .catch(console.error);
    }, []);

    return (<div className="customer-menu-page">
        <SideNav/>

        <main className="customer-menu-content">
            <div className="d-flex justify-content-between align-items-start mb-4">
                <Header
                    title="Menu"
                    subtitle="Please inform staff of any allergies"
                    showCallWaiter
                />

                <Button
                    variant="primary"
                    className="d-flex align-items-center gap-2 px-4 py-2 shadow-sm rounded-pill"
                    onClick={() => setShowBasket(true)}
                >
                    <Cart4 size={20} />
                    View Basket
                    <Badge bg="light" text="dark" pill>
                        {basket.length}
                    </Badge>
                </Button>
            </div>

            <CategoryFilter
                selectedCategory={selectedCategory}
                onCategoryChange={setSelectedCategory}
            />

            <DietaryFilter
                filters={filters}
                onChange={setFilters}
                onReset={() =>
                    setFilters({
                        vegetarian: false,
                        halal: false,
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
                                <ListGroup.Item key={item.groupKey} className="d-flex flex-column gap-2 px-0 py-3">
                                    <div className="d-flex justify-content-between align-items-start w-100">
                                        <div>
                                            <div className="fw-bold">{item.name}</div>
                                            {item.selectedIngredients.length > 0 && (
                                                <small className="text-muted d-block">
                                                    Ingredients: {item.selectedIngredients.join(', ')}
                                                </small>
                                            )}
                                            {item.specialRequest.trim() && (
                                                <small className="text-muted d-block">
                                                    Request: {item.specialRequest}
                                                </small>
                                            )}
                                        </div>
                                        <div className="fw-bold">£{(item.count * item.price).toFixed(2)}</div>
                                    </div>

                                    <div className="d-flex justify-content-between align-items-center w-100">
                                        <small className="text-muted">£{item.price.toFixed(2)} each</small>

                                        <div className="d-flex align-items-center gap-2">
                                            {/* Quantity Controls */}
                                            <ButtonGroup size="sm">
                                                <Button
                                                    variant="outline-secondary"
                                                    onClick={() => handleRemoveOne(item.groupKey)}
                                                >
                                                    <Dash />
                                                </Button>
                                                <Button variant="outline-secondary" disabled style={{width: '40px', color: 'black', borderColor: '#6c757d'}}>
                                                    {item.count}
                                                </Button>
                                                <Button
                                                    variant="outline-secondary"
                                                    onClick={() => addConfiguredItemToBasket(item, 1)}
                                                >
                                                    <Plus />
                                                </Button>
                                            </ButtonGroup>

                                            {/* Delete Line Button */}
                                            <Button
                                                variant="outline-danger" size="sm"
                                                onClick={() => handleRemoveLine(item.groupKey)}
                                                title="Remove all"
                                            >
                                                <Trash size={14} />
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
        {/* Ingredient / special request popup */}
        <Modal show={showCustomize} onHide={() => setShowCustomize(false)} centered >
            <Modal.Header closeButton>
                <Modal.Title>Customize Item</Modal.Title>
            </Modal.Header>
            <Modal.Body>
                <div className="mb-3">
                    <strong>{pendingItem?.name}</strong>
                    <div className="text-muted small">Choose ingredients and add any request</div>
                </div>

                {pendingItem && pendingItem.ingredients.length > 0 ? (
                    <FormGroup className="mb-3">
                        <FormLabel>Default Ingredients</FormLabel>
                        {pendingItem.ingredients.map((ingredient) => (
                            <Form.Check
                                key={ingredient} type="checkbox" label={ingredient}
                                checked={selectedIngredients.includes(ingredient)}
                                onChange={(e) => toggleIngredientSelection(ingredient, e.target.checked)}
                            />
                        ))}
                    </FormGroup>
                ) : (
                    <p className="text-muted small mb-3">No ingredient list available for this item.</p>
                )}

                {pendingItem && pendingItem.extraIngredients.length > 0 && (
                    <FormGroup className="mb-3">
                        <FormLabel>Extra Ingredients</FormLabel>
                        {pendingItem.extraIngredients.map((ingredient) => (
                            <Form.Check
                                key={`extra-${ingredient}`} type="checkbox" label={ingredient}
                                checked={selectedIngredients.includes(ingredient)}
                                onChange={(e) => toggleIngredientSelection(ingredient, e.target.checked)}
                            />
                        ))}
                    </FormGroup>
                )}

                <FormGroup>
                    <FormLabel>Special Request</FormLabel>
                    <Form.Control
                        as="textarea" rows={3} value={specialRequest}
                        placeholder="e.g. extra spicy, no sauce, etc."
                        onChange={(e) => setSpecialRequest(e.target.value)}
                    />
                </FormGroup>
            </Modal.Body>
            <Modal.Footer>
                <Button variant="secondary" onClick={() => setShowCustomize(false)}>
                    Cancel
                </Button>
                <Button variant="primary" onClick={confirmAddToBasket}>
                    Add to Basket
                </Button>
            </Modal.Footer>
        </Modal>
        {/* Checkout Popup */}
        <Modal show={showCheckout} onHide={() => setShowCheckout(false)} centered>
            <Modal.Header closeButton>
                <Modal.Title>Checkout</Modal.Title>
            </Modal.Header>
            <Modal.Body>
                <Form>
                    <FormGroup className={"mb-3"}>
                        <FormLabel>Table Number</FormLabel>
                        <Form.Control
                            type="text" placeholder="Enter table number" value={tableNumber}
                            onChange={(e) => setTableNumber(e.target.value)} autoFocus
                            />
                    </FormGroup>
                    <FormGroup className={"mb-3"}>
                        <FormLabel>Number of Guests</FormLabel>
                        <Form.Control
                            type="number" min="1" placeholder="Enter number of guests" value={guestCount}
                            onChange={(e) => setGuestCount(parseInt(e.target.value) || 1)}
                            />
                    </FormGroup>
                </Form>
            </Modal.Body>
            <Modal.Footer>
                <Button
                    variant="success" className="w-100" onClick={handlePlaceOrder}
                    disabled={isPlacingOrder}
                >
                    {isPlacingOrder ? 'Sending...' : 'Place Order'}
                </Button>
                </Modal.Footer>
        </Modal>
        {/* Error Popup Notification */}
        <ToastContainer position="top-center" className="p-3" style={{ zIndex: 1060 }}>
            <Toast
                onClose={() => setShowError(false)} show={showError}
                delay={5000} autohide bg="danger"
            >
                <Toast.Header>
                    <strong className="me-auto text-danger">Error</strong>
                </Toast.Header>
                <Toast.Body className="text-white">
                    {errorMessage}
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