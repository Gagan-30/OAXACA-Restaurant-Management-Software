import { Card, Badge, Button, Form } from "react-bootstrap";
import {
    Clock, Check2Circle, Fire, PencilSquare,
    ExclamationTriangleFill, ArrowClockwise,
    BellFill, Truck, CheckCircleFill
} from "react-bootstrap-icons";
import { useEffect, useState } from "react";
import type { KitchenOrder, KitchenOrderItem } from "../../types/Order";
import { getMenuItems } from "../../services/menuService";
import { addItemsToExistingOrder } from "../../services/orderService";
import { useNotification } from "../../contexts/NotificationContext";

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

// Formats an ISO date string to a time string (e.g., "18:30")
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
        ({ 'Appetizers': '#ffc107', 'Main Course': '#0d6efd', 'Side': '#6c757d', 'Beverage': '#0dcaf0', 'Dessert': '#6f42c1' })[category] || '#6c757d';

    const [showAddItemForm, setShowAddItemForm] = useState(false);
    const [menuItems, setMenuItems] = useState<any[]>([]);
    const [selectedMenuItemId, setSelectedMenuItemId] = useState('');
    const [quantity, setQuantity] = useState(1);
    const [specialInstructions, setSpecialInstructions] = useState('');
    const [addingItem, setAddingItem] = useState(false);
    const { showToast } = useNotification();

    // Fetches all menu items when the component mounts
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

    // Handles adding a new item to the order
    const handleAddItem = async () => {
        if (!selectedMenuItemId || quantity <= 0) {
            showToast('Invalid Input', 'Please select a menu item and enter a valid quantity.', 'warning');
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
            showToast('Item Added', 'Successfully added item to order.', 'success');

            if (onOrderUpdated) {
                onOrderUpdated();
            }
        } catch (error) {
            console.error('Failed to add item:', error);
            showToast('Error', 'Failed to add item to order.', 'danger');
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
                            <div className="d-flex align-items-center gap-1">
                                <Clock size={12} />
                                <strong>Placed at {formatTime(order.createdAt)}</strong>
                            </div>
                        )}
                        {order.confirmedByWaiterAt && (
                            <div className="d-flex align-items-center gap-1">
                                <Check2Circle size={12} className="text-success" />
                                <strong>Accepted by waiter at {formatTime(order.confirmedByWaiterAt)}</strong>
                            </div>
                        )}
                        {order.confirmedByKitchenAt && (
                            <div className="d-flex align-items-center gap-1">
                                <Fire size={12} className="text-warning" />
                                <strong>Kitchen started at {formatTime(order.confirmedByKitchenAt)}</strong>
                            </div>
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
                                                    <span className="status-badge info border d-flex align-items-center gap-1">
                                                        <Clock size={10} /> {item.estimatedCookTime} min
                                                    </span>
                                                </div>
                                                {item.notes && <div className="item-notes d-flex align-items-center gap-1">
                                                    <PencilSquare size={12} /> {item.notes}
                                                </div>}
                                                {item.allergens?.length ? (
                                                    <div className="item-allergens">
                                                        {item.allergens.map(a => (
                                                            <span key={a} className="status-badge danger allergen-badge d-flex align-items-center gap-1">
                                                                <ExclamationTriangleFill size={10} /> {a}
                                                            </span>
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
                                                                updateItemStatus(order.id, item.id, 'Cancelled');
                                                            }
                                                        }}>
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
                                                {item.name} - £{(item.price || 0).toFixed(2)}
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
                        variant="success" size="lg" className="w-100 btn-accept d-flex align-items-center justify-content-center gap-2"
                        onClick={() => onAcceptOrder && onAcceptOrder(order.id)}
                    >
                        <Check2Circle /> Accept Order & Send to Kitchen
                    </Button>
                ) : allItemsCancelled && onRestoreOrder ? (
                    <Button
                        variant="outline-danger" size="lg" className="w-100 d-flex align-items-center justify-content-center gap-2"
                        onClick={() => onRestoreOrder(order.id)}
                    >
                        <ArrowClockwise /> Re-open order
                    </Button>
                ) : onNotifyWaiterReady ? (
                    <Button
                        variant={waiterNotified ? 'success' : 'outline-success'} size="lg" className="w-100 btn-notify-waiter d-flex align-items-center justify-content-center gap-2"
                        disabled={waiterNotified || remainingItemCount > 0}
                        onClick={() => onNotifyWaiterReady(order.id)}
                    >
                        {waiterNotified
                            ? <><CheckCircleFill /> Waiter Notified</>
                            : remainingItemCount === 0
                                ? <><CheckCircleFill /> All Items Ready - Notify Waiter</>
                                : `${remainingItemCount} items remaining`}
                    </Button>
                ) : onReadyToPickUp && waiterStage === 'ready' && order.status === 'Ready' ? (
                    <Button
                        variant="warning" size="lg" className="w-100 btn-pickup d-flex align-items-center justify-content-center gap-2"
                        onClick={() => onReadyToPickUp(order.id)}
                    >
                        <BellFill /> Order Ready to Pick Up
                    </Button>
                ) : onMarkDelivered && waiterStage === 'picked-up' ? (
                    <Button
                        variant="info" size="lg" className="w-100 btn-delivered d-flex align-items-center justify-content-center gap-2"
                        onClick={() => onMarkDelivered(order.id)}
                    >
                        <Truck /> Mark as Delivered
                    </Button>
                ) : onCompleteOrder && onRedoOrder && waiterStage === 'delivered' ? (
                    <div className="d-flex gap-2">
                        <Button
                            variant="success" size="lg" className="w-50 btn-complete d-flex align-items-center justify-content-center gap-2"
                            onClick={() => onCompleteOrder(order.id)}
                        >
                            <Check2Circle /> Complete Order
                        </Button>
                        <Button
                            variant="danger" size="lg" className="w-50 btn-redo d-flex align-items-center justify-content-center gap-2"
                            onClick={() => onRedoOrder(order.id)}
                        >
                            <ArrowClockwise /> Redo Order
                        </Button>
                    </div>
                ) : null}
            </Card.Footer>
        </Card>
    );
};

export default OrderDetails;