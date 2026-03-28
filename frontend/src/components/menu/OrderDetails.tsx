import { Card, Badge, Button, Form } from "react-bootstrap";
import { useEffect, useState } from "react";
import type { KitchenOrder, KitchenOrderItem } from "../../types/Order";
import { getMenuItems } from "../../services/menuService";
import { addItemsToExistingOrder } from "../../services/orderService";

interface Props {
    order: KitchenOrder;
    updateItemStatus?: (orderId: string, itemId: string, newStatus: KitchenOrderItem['status']) => void;
    onAcceptOrder?: (orderId: string) => void;
    onNotifyWaiterReady?: (orderId: string) => void;
    onReadyToPickUp?: (orderId: string) => void;
    onMarkDelivered?: (orderId: string) => void;
    onCompleteOrder?: (orderId: string) => void;
    onRedoOrder?: (orderId: string) => void;
    onRestoreOrder?: (orderId: string) => void;
    onOrderUpdated?: () => void;
    waiterStage?: 'ready' | 'picked-up' | 'delivered';
    waiterNotified?: boolean;
}

const getStatusVariant = (status: string) => {
    switch (status) {
        case 'Accept Pending':
            return 'primary';   // blue
        case 'Pending':
            return 'info';       // blue-ish
        case 'In Progress':
            return 'warning';    // yellow
        case 'Ready':
            return 'success';    // green
        case 'Served':
            return 'secondary';  // gray
        case 'Cancelled':
            return 'danger';     // red
        default:
            return 'light';
    }
};

const formatTime = (iso?: string) => {
    if (!iso) return null;
    return new Date(iso).toLocaleTimeString([], {
        hour: '2-digit',
        minute: '2-digit'
    });
};

const OrderDetails = ({
    order,
    updateItemStatus,
    onAcceptOrder,
    onNotifyWaiterReady,
    onReadyToPickUp,
    onMarkDelivered,
    onCompleteOrder,
    onRedoOrder,
    onRestoreOrder,
    onOrderUpdated,
    waiterStage,
    waiterNotified = false
}: Props) => {
    const getCategoryColor = (category: string) =>
        ({'Appetizers': '#ffc107', 'Main Course': '#0d6efd', 'Side': '#6c757d', 'Beverage': '#0dcaf0', 'Dessert': '#6f42c1'})[category] || '#6c757d';

    const [showAddItemForm, setShowAddItemForm] = useState(false);
    const [menuItems, setMenuItems] = useState<any[]>([]);
    const [selectedMenuItemId, setSelectedMenuItemId] = useState('');
    const [quantity, setQuantity] = useState(1);
    const [specialInstructions, setSpecialInstructions] = useState('');
    const [addingItem, setAddingItem] = useState(false);
        useEffect(() => {
        const loadMenuItems = async () => {
            try {
                const data = await getMenuItems();
                setMenuItems(data || []);
            } catch (error) {
                console.error('Failed to load menu items:', error);
            }
        };

        loadMenuItems();
    }, []);

        const handleAddItem = async () => {
        if (!selectedMenuItemId || quantity <= 0) {
            alert('Please select a menu item and enter a valid quantity.');
            return;
        }

        try {
            setAddingItem(true);

            await addItemsToExistingOrder(order.id, [
                {
                    menuItemId: Number(selectedMenuItemId),
                    quantity,
                    specialInstructions
                }
            ]);

            setSelectedMenuItemId('');
            setQuantity(1);
            setSpecialInstructions('');
            setShowAddItemForm(false);

            if (onOrderUpdated) {
                onOrderUpdated();
            }
        } catch (error) {
            console.error('Failed to add item:', error);
            alert('Failed to add item to order.');
        } finally {
            setAddingItem(false);
        }
    };


    // Treat cancelled items as completed for remaining-item calculations.
    const nonCancelledItems = order.items.filter(i => i.status !== 'Cancelled');
    const remainingItemCount = nonCancelledItems.filter(i => i.status !== 'Ready').length;
    const allItemsCancelled = order.items.length > 0 && order.items.every(i => i.status === 'Cancelled');

    return (
        <Card className="detail-card">
            <Card.Header className="detail-header d-flex justify-content-between align-items-center">
                <div>
                    <div className="detail-title d-flex align-items-center gap-2">
                        <h4>{order.table}</h4>
                    </div>

                    <div className="detail-subtitle">
                        <span className="text-muted fw-semibold">#{order.id}</span>
                        • {order.customerCount} guests • {order.waiter}
                    </div>

                    <div className="text-muted small mt-1">
                        {order.createdAt && (
                            <div><strong>🕒 Placed at {formatTime(order.createdAt)}</strong></div>
                        )}
                        {order.confirmedByWaiterAt && (
                            <div><strong>✅ Accepted by waiter at {formatTime(order.confirmedByWaiterAt)}</strong></div>
                        )}
                        {order.confirmedByKitchenAt && (
                            <div><strong>🍳 Kitchen started at {formatTime(order.confirmedByKitchenAt)}</strong></div>
                        )}
                    </div>
                </div>

                <div className="d-flex align-items-center gap-2">
                    <span className="status-badge info">{order.orderedMinutesAgo} min</span>
                    <span className={`status-badge ${order.status.toLowerCase().replace(' ', '-')}`}>
                        {order.status}
                    </span>
                </div>

            </Card.Header>

            <Card.Body className="p-0">
                {['Appetizers', 'Main Course', 'Side', 'Beverage', 'Dessert'].map(category => {
                    const categoryItems = order.items.filter(i => i.category === category);
                    if (!categoryItems.length) return null;

                    return (
                        <div key={category} className="course-section">
                            <div className="course-header" style={{ borderLeftColor: getCategoryColor(category) }}>
                                <span className="course-name">{category}</span>
                                <Badge bg="light" text="dark">{categoryItems.length}</Badge>
                            </div>

                            <div className="course-items">
                                {categoryItems.map(item => (
                                    <div key={item.id} className={`kitchen-item ${item.status.toLowerCase().replace(' ', '-')}`}>
                                        <div className="item-main">
                                            <div className="item-quantity">×{item.quantity}</div>
                                            <div className="item-details">
                                                <div className="item-name">{item.name}</div>
                                                <div className="item-meta mb-1">
                                                    <span className="status-badge info border">⏱️ {item.estimatedCookTime} min</span>
                                                </div>
                                                {item.notes && <div className="item-notes">📝 {item.notes}</div>}
                                                {item.allergens?.length ? (
                                                    <div className="item-allergens">
                                                        {item.allergens.map(a => (
                                                            <span key={a} className="status-badge danger allergen-badge">⚠️ {a}</span>
                                                        ))}
                                                    </div>
                                                ) : null}
                                            </div>
                                        </div>

                                        <div className="item-actions">
                                            <span className={`status-badge ${item.status.toLowerCase().replace(' ', '-')}`}>{item.status}</span>
                                            {updateItemStatus && (
                                                <div className="action-buttons">
                                                    {item.status === 'Pending' && order.status !== 'Accept Pending' && (
                                                        <Button size="sm" variant="primary" onClick={() => updateItemStatus(order.id, item.id, 'In Progress')}>
                                                            Start Cooking
                                                        </Button>)}
                                                    {item.status === 'In Progress' && (
                                                        <Button size="sm" variant="success" onClick={() => updateItemStatus(order.id, item.id, 'Ready')}>
                                                            Mark Ready
                                                        </Button>)}
                                                    {item.status !== 'Cancelled' && (
                                                        <Button size="sm" variant="danger" onClick={() => {
                                                            if (window.confirm('Are you sure you want to cancel this item?')) {
                                                                updateItemStatus(order.id, item.id, 'Cancelled');}}}>
                                                            Cancel
                                                        </Button>)}
                                                </div>
                                            )}
                                        </div>
                                    </div>
                                ))}
                            </div>
                        </div>
                    );
                })}
            </Card.Body>

            <Card.Footer className="detail-footer">
                                {(order.status === 'Accept Pending' || order.status === 'Pending') && (
                    <div className="mb-3">
                        <Button
                            variant="primary"
                            className="w-100 mb-2"
                            onClick={() => setShowAddItemForm(prev => !prev)}
                        >
                            {showAddItemForm ? 'Cancel Add Item' : 'Add Item'}
                        </Button>

                        {showAddItemForm && (
                            <div className="p-3 border rounded bg-light">
                                <Form.Group className="mb-2">
                                    <Form.Label>Menu Item</Form.Label>
                                    <Form.Select
                                        value={selectedMenuItemId}
                                        onChange={(e) => setSelectedMenuItemId(e.target.value)}
                                    >
                                        <option value="">Select an item</option>
                                        {menuItems.map((item: any) => (
                                            <option key={item.id} value={item.id}>
                                                {item.name} - £{item.price}
                                            </option>
                                        ))}
                                    </Form.Select>
                                </Form.Group>

                                <Form.Group className="mb-2">
                                    <Form.Label>Quantity</Form.Label>
                                    <Form.Control
                                        type="number"
                                        min="1"
                                        value={quantity}
                                        onChange={(e) => setQuantity(Number(e.target.value))}
                                    />
                                </Form.Group>

                                <Form.Group className="mb-3">
                                    <Form.Label>Special Instructions</Form.Label>
                                    <Form.Control
                                        type="text"
                                        placeholder="Optional"
                                        value={specialInstructions}
                                        onChange={(e) => setSpecialInstructions(e.target.value)}
                                    />
                                </Form.Group>

                                <Button
                                    variant="success"
                                    className="w-100"
                                    onClick={handleAddItem}
                                    disabled={addingItem}
                                >
                                    {addingItem ? 'Adding...' : 'Confirm Add Item'}
                                </Button>
                            </div>
                        )}
                    </div>
                )}
                {order.status === 'Accept Pending' ? (
                    <Button
                        variant="success" size="lg" className="w-100 btn-accept"
                        onClick={() => onAcceptOrder && onAcceptOrder(order.id)}
                    >
                        ✅ Accept Order & Send to Kitchen
                    </Button>
                ) : allItemsCancelled && onRestoreOrder ? (
                    <Button
                        variant="outline-danger" size="lg" className="w-100"
                        onClick={() => onRestoreOrder(order.id)}
                    >
                        🔄 Re-open order
                    </Button>
                ) : onNotifyWaiterReady ? (
                    <Button
                        variant={waiterNotified ? 'success' : 'outline-success'} size="lg" className="w-100 btn-notify-waiter"
                        disabled={waiterNotified || remainingItemCount > 0}
                        onClick={() => onNotifyWaiterReady(order.id)}
                    >
                        {waiterNotified
                            ? '✓ Waiter Notified'
                            : remainingItemCount === 0
                            ? '✓ All Items Ready - Notify Waiter'
                            : `${remainingItemCount} items remaining`}
                    </Button>
                ) : onReadyToPickUp && waiterStage === 'ready' && order.status === 'Ready' ? (
                    <Button
                        variant="warning" size="lg" className="w-100 btn-pickup"
                        onClick={() => onReadyToPickUp(order.id)}
                    >
                        🛎️ Order Ready to Pick Up
                    </Button>
                ) : onMarkDelivered && waiterStage === 'picked-up' ? (
                    <Button
                        variant="info" size="lg" className="w-100 btn-delivered"
                        onClick={() => onMarkDelivered(order.id)}
                    >
                        🚚 Mark as Delivered
                    </Button>
                ) : onCompleteOrder && onRedoOrder && waiterStage === 'delivered' ? (
                    <div className="d-flex gap-2">
                        <Button
                            variant="success" size="lg" className="w-50 btn-complete"
                            onClick={() => onCompleteOrder(order.id)}
                        >
                            ✅ Complete Order
                        </Button>
                        <Button
                            variant="danger" size="lg" className="w-50 btn-redo"
                            onClick={() => onRedoOrder(order.id)}
                        >
                            🔁 Redo Order
                        </Button>
                    </div>
                ) : null}
            </Card.Footer>
        </Card>
    );
};

export default OrderDetails;