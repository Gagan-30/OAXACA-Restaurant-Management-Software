import { useState, useEffect, useCallback, type ReactNode } from 'react';
import { Card, Badge, ProgressBar, Spinner, Alert } from 'react-bootstrap';
import { Clock, CheckCircle, Circle, ChevronRight } from 'react-bootstrap-icons';
import SideNav from '../../components/layout/SideNav';
import Header from '../../components/layout/Header';
import { getCustomerOrders, getCustomerTableNumber, mapToCustomerOrder } from '../../services/orderService';
import { useWebSocket } from '../../hooks/useWebSocket';
import type { CustomerOrder } from '../../types/Order';
import './CustomerOrderStatusPage.css';

// Order status progression
const STATUS_FLOW = ['PLACED', 'CONFIRMED', 'IN_PROGRESS', 'READY', 'COMPLETED'] as const;
type OrderStatus = typeof STATUS_FLOW[number];

// Status display configuration
const STATUS_CONFIG: Record<OrderStatus, { label: string; color: string; icon: ReactNode }> = {
    PLACED: { 
        label: 'Order Placed', 
        color: '#6c757d', 
        icon: <Circle className="status-icon" /> 
    },
    CONFIRMED: { 
        label: 'Confirmed', 
        color: '#0d6efd', 
        icon: <Circle className="status-icon" /> 
    },
    IN_PROGRESS: { 
        label: 'Preparing', 
        color: '#ffc107', 
        icon: <Circle className="status-icon" /> 
    },
    READY: { 
        label: 'Ready to Serve', 
        color: '#198754', 
        icon: <CheckCircle className="status-icon" /> 
    },
    COMPLETED: { 
        label: 'Completed', 
        color: '#6c757d', 
        icon: <CheckCircle className="status-icon" /> 
    }
};

const CustomerOrderStatusPage = () => {
    const [orders, setOrders] = useState<CustomerOrder[]>([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState<string | null>(null);
    const [selectedOrderId, setSelectedOrderId] = useState<string | null>(null);
    const [autoRefresh, setAutoRefresh] = useState(true);
    const customerTableNumber = getCustomerTableNumber();

    // WebSocket for real-time updates
    const handleOrderUpdate = useCallback((updatedOrder: any) => {
        const updatedOrderId = String(updatedOrder.id);
        const mappedOrder = mapToCustomerOrder(updatedOrder);

        if (customerTableNumber && mappedOrder.tableNumber !== customerTableNumber) {
            return;
        }

        setOrders(prev => {
            const exists = prev.find(o => o.id === updatedOrderId);
            if (exists) {
                return prev.map(o => o.id === updatedOrderId ? mappedOrder : o);
            }
            return prev;
        });
    }, [customerTableNumber]);

    useWebSocket(handleOrderUpdate);

    // Initial load and polling setup
    useEffect(() => {
        loadOrders();

        // Polling fallback (every 10 seconds) if WebSocket fails
        let pollInterval: ReturnType<typeof setInterval> | undefined;
        if (autoRefresh) {
            pollInterval = setInterval(loadOrders, 10000);
        }

        return () => {
            if (pollInterval) clearInterval(pollInterval);
        };
    }, [autoRefresh]);

    const loadOrders = async () => {
        try {
            setLoading(true);
            const fetchedOrders = await getCustomerOrders(customerTableNumber);
            setOrders(fetchedOrders);
            setError(null);
            
            // Auto-select the most recent active order
            const activeOrder = fetchedOrders.find(o => o.status !== 'COMPLETED');
            if (activeOrder) {
                setSelectedOrderId(activeOrder.id);
            }
        } catch (err) {
            setError('Error with order loading. Please try again.');
            console.error('Error loading orders:', err);
        } finally {
            setLoading(false);
        }
    };

    // Progress percentage calculation helper method
    const getProgressPercentage = (currentStatus: OrderStatus): number => {
        const currentIndex = STATUS_FLOW.indexOf(currentStatus);
        return ((currentIndex + 1) / STATUS_FLOW.length) * 100;
    };

    // Formatting method for elapsed time
    const formatElapsedTime = (minutes: number): string => {
        if (minutes < 60) return `${minutes} min`;
        const hours = Math.floor(minutes / 60);
        const mins = minutes % 60;
        return `${hours}h ${mins}m`;
    };

    // Calculate approx. time remaining (based on average prep time per status)
    const calculateEstimatedRemaining = (order: CustomerOrder): string | null => {
        if (order.status === 'COMPLETED') return null;
        
        const statusTimings: Record<OrderStatus, number> = {
            PLACED: 2,
            CONFIRMED: 5,
            IN_PROGRESS: 10,
            READY: 2,
            COMPLETED: 0
        };

        const currentIndex = STATUS_FLOW.indexOf(order.status);
        let remainingMinutes = 0;
        
        for (let i = currentIndex + 1; i < STATUS_FLOW.length; i++) {
            remainingMinutes += statusTimings[STATUS_FLOW[i]];
        }
        
        return `≈ ${remainingMinutes} min remaining`;
    };

    // Get status timestamp
    const getStatusTimestamp = (order: CustomerOrder, status: OrderStatus): Date | null => {
        // This assumes your order object has timestamps for each status
        // Adjust based on your actual data structure
        const timestamps = order.statusTimestamps || {};
        return timestamps[status] || null;
    };

    if (loading && orders.length === 0) {
        return (
            <div className="customer-order-page">
                <SideNav />
                <main className="customer-order-content">
                    <div className="text-center py-5">
                        <Spinner animation="border" variant="primary" />
                        <p className="mt-3">Loading your orders...</p>
                    </div>
                </main>
            </div>
        );
    }

    return (
        <div className="customer-order-page">
            <SideNav />
            
            <main className="customer-order-content">
                <Header 
                    title="My Orders" 
                    subtitle="Track your orders in real-time"
                    showCallWaiter
                />

                {/* Auto-refresh toggle */}
                <div className="refresh-control mb-3">
                    <label className="d-flex align-items-center gap-2">
                        <input 
                            type="checkbox" 
                            checked={autoRefresh}
                            onChange={(e) => setAutoRefresh(e.target.checked)}
                        />
                        <span>Auto-refresh (every 10s)</span>
                        {autoRefresh && <Spinner animation="grow" size="sm" variant="primary" />}
                    </label>
                </div>

                {/* Error message */}
                {error && (
                    <Alert variant="danger" onClose={() => setError(null)} dismissible>
                        {error}
                    </Alert>
                )}

                {/* Orders list */}
                {orders.length === 0 ? (
                    <Card className="text-center p-5">
                        <Card.Body>
                            <h4>No orders yet</h4>
                            <p className="text-muted">Your orders will appear here once you place them.</p>
                        </Card.Body>
                    </Card>
                ) : (
                    <div className="orders-container">
                        {orders.map(order => (
                            <OrderStatusCard 
                                key={order.id}
                                order={order}
                                isSelected={selectedOrderId === order.id}
                                onSelect={() => setSelectedOrderId(order.id)}
                                getProgressPercentage={getProgressPercentage}
                                formatElapsedTime={formatElapsedTime}
                                calculateEstimatedRemaining={calculateEstimatedRemaining}
                                getStatusTimestamp={getStatusTimestamp}
                            />
                        ))}
                    </div>
                )}
            </main>
        </div>
    );
};

// Individual Order Status Card Component
interface OrderStatusCardProps {
    order: CustomerOrder;
    isSelected: boolean;
    onSelect: () => void;
    getProgressPercentage: (currentStatus: OrderStatus) => number;
    formatElapsedTime: (minutes: number) => string;
    calculateEstimatedRemaining: (order: CustomerOrder) => string | null;
    getStatusTimestamp: (order: CustomerOrder, status: OrderStatus) => Date | null;
}

const OrderStatusCard = ({ 
    order, 
    isSelected, 
    onSelect,
    getProgressPercentage,
    formatElapsedTime,
    calculateEstimatedRemaining,
    getStatusTimestamp 
}: OrderStatusCardProps) => {
    const progress = getProgressPercentage(order.status);
    const estimatedRemaining = calculateEstimatedRemaining(order);
    const currentStatusIndex = STATUS_FLOW.indexOf(order.status);

    return (
        <Card 
            className={`order-status-card mb-3 ${isSelected ? 'selected' : ''}`}
            onClick={onSelect}
        >
            <Card.Body>
                {/* Order Header */}
                <div className="order-header">
                    <div>
                        <h5>Order #{order.orderNumber || order.id.slice(-6)}</h5>
                        <div className="order-meta">
                            <Badge bg="light" text="dark" className="me-2">
                                Table {order.tableNumber}
                            </Badge>
                            <small className="text-muted">
                                <Clock className="me-1" />
                                {formatElapsedTime(order.orderedMinutesAgo)} ago
                            </small>
                        </div>
                    </div>
                    <Badge 
                        bg="primary" 
                        className="status-badge"
                        style={{ 
                            backgroundColor: STATUS_CONFIG[order.status].color,
                            borderColor: STATUS_CONFIG[order.status].color 
                        }}
                    >
                        {STATUS_CONFIG[order.status].label}
                    </Badge>
                </div>

                {/* Progress Bar */}
                <div className="progress-section mt-3">
                    <ProgressBar 
                        now={progress} 
                        variant="primary"
                        className="order-progress"
                        style={{ height: '8px' }}
                    />
                    
                    {/* Estimated Time */}
                    {estimatedRemaining && (
                        <div className="estimated-time mt-2">
                            <small className="text-primary fw-bold">
                                {estimatedRemaining}
                            </small>
                        </div>
                    )}
                </div>

                {/* Status Steps */}
                <div className="status-steps mt-4">
                    {STATUS_FLOW.map((status, index) => {
                        const isCompleted = index <= currentStatusIndex;
                        const isCurrent = index === currentStatusIndex;
                        const timestamp = getStatusTimestamp(order, status);
                        
                        return (
                            <div key={status} className="status-step">
                                <div className="step-indicator">
                                    <div 
                                        className={`step-dot ${isCompleted ? 'completed' : ''} ${isCurrent ? 'current' : ''}`}
                                        style={{ 
                                            backgroundColor: isCompleted ? STATUS_CONFIG[status].color : '#e9ecef'
                                        }}
                                    >
                                        {isCompleted && index < currentStatusIndex && (
                                            <CheckCircle size={12} color="white" />
                                        )}
                                    </div>
                                    {index < STATUS_FLOW.length - 1 && (
                                        <div 
                                            className={`step-line ${isCompleted ? 'completed' : ''}`}
                                            style={{ 
                                                backgroundColor: isCompleted ? STATUS_CONFIG[status].color : '#e9ecef'
                                            }}
                                        />
                                    )}
                                </div>
                                <div className="step-content">
                                    <div className="step-label">
                                        <span className={`status-name ${isCompleted ? 'completed' : ''}`}>
                                            {STATUS_CONFIG[status].label}
                                        </span>
                                        {timestamp && (
                                            <small className="step-time">
                                                {new Date(timestamp).toLocaleTimeString([], { 
                                                    hour: '2-digit', 
                                                    minute: '2-digit' 
                                                })}
                                            </small>
                                        )}
                                    </div>
                                </div>
                            </div>
                        );
                    })}
                </div>

                {/* Order Items Summary */}
                <div className="order-items-summary mt-3">
                    <small className="text-muted">
                        {order.items.length} item{order.items.length !== 1 ? 's' : ''} • 
                        Total: £{order.totalAmount?.toFixed(2)}
                    </small>
                    <ChevronRight className={`expand-icon ${isSelected ? 'rotated' : ''}`} />
                </div>

                {/* Expanded Details (when selected) */}
                {isSelected && (
                    <div className="order-details mt-3">
                        <h6 className="mb-2">Order Details</h6>
                        <ul className="list-unstyled">
                            {order.items.map((item) => (
                                <li key={item.id} className="d-flex justify-content-between mb-1">
                                    <span>
                                        {item.quantity}x {item.name}
                                        {item.notes && <small className="text-muted d-block">Note: {item.notes}</small>}
                                    </span>
                                    <span className="text-muted">
                                        £{(item.price * item.quantity).toFixed(2)}
                                    </span>
                                </li>
                            ))}
                        </ul>
                    </div>
                )}
            </Card.Body>
        </Card>
    );
};

export default CustomerOrderStatusPage;