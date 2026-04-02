import type { CustomerOrder, KitchenOrder, KitchenOrderItem } from '../types/Order';
import type { MenuItem } from '../types/MenuItem';
import { authFetch, authFetchJson } from './httpAuth';

const API_URL = 'http://localhost:2800/api/orders';
const CUSTOMER_TABLE_KEY = 'team28.customerTableNumber';

export interface BillItem {
    orderItemId: number;
    menuItemId: number;
    name: string;
    quantity: number;
    unitPrice: number;
    lineTotal: number;
}

export interface BillResponse {
    tableId: number;
    items: BillItem[];
    totalAmount: number;
    status: 'OPEN' | 'READY_TO_PAY' | 'PAID' | string;
}

export interface OrderPaymentResponse {
    paymentId: number;
    orderId: number;
    amount: number;
    method: string;
    status: 'UNPAID' | 'PROCESSING' | 'PAID' | string;
    paymentIntentId: string;
    clientSecret: string;
}


type OrderStatus = 'ACCEPT_PENDING' | 'PENDING' | 'IN_PROGRESS' | 'READY' | 'SERVED' | 'CANCELLED' | 'REDO_REQUESTED' | 'REDONE';
type Category = 'STARTER' | 'MAIN_COURSE' | 'SIDE' | 'BEVERAGE' | 'DESSERT';
type BackendOrderStatus = 'PENDING' | 'ACCEPT_PENDING' | 'IN_PROGRESS' | 'READY' | 'SERVED' | 'CANCELLED' | 'REDO_REQUESTED' | 'REDONE';

// Mapping backend status/category enums to frontend types
const statusMap: Record<OrderStatus, KitchenOrderItem['status']> = {
    'ACCEPT_PENDING': 'Accept Pending',
    'PENDING': 'Pending',
    'IN_PROGRESS': 'In Progress',
    'READY': 'Ready',
    'SERVED': 'Served',
    'CANCELLED': 'Cancelled',
    'REDO_REQUESTED': 'In Progress',
    'REDONE': 'Ready'
};

// Mapping backend category enums to frontend types
const categoryMap: Record<Category, MenuItem['category']> = {
    'STARTER': 'Appetizers',
    'MAIN_COURSE': 'Main Course',
    'SIDE': 'Side',
    'BEVERAGE': 'Beverage',
    'DESSERT': 'Dessert'
};

// Mapping backend status/category enums to frontend types
const mapStatus = (status: string): KitchenOrderItem['status'] =>
    statusMap[status as OrderStatus] || 'Pending';

// Mapping backend status/category enums to frontend types
const mapCategory = (category: string): MenuItem['category'] =>
    categoryMap[category as Category] || 'Main Course';

// Calculate minutes ago
const calculateMinutesAgo = (dateString: string): number => {
    const diff = Date.now() - new Date(dateString).getTime();
    return Math.floor(diff / 60000);
};

// Calculate priority
const calculatePriority = (dateString: string): number => {
    const mins = calculateMinutesAgo(dateString);
    return Math.min(100, mins * 2 + 10);
};

// Map backend order status to customer order status
const mapBackendOrderStatusToCustomer = (status: BackendOrderStatus): CustomerOrder['status'] => {
    switch (status) {
        case 'PENDING':
            return 'PLACED';
        case 'ACCEPT_PENDING':
            return 'CONFIRMED';
        case 'IN_PROGRESS':
        case 'REDO_REQUESTED':
            return 'IN_PROGRESS';
        case 'READY':
        case 'REDONE':
            return 'READY';
        case 'SERVED':
        case 'CANCELLED':
            return 'COMPLETED';
        default:
            return 'PLACED';
    }
};

// Derive customer order status from items
const deriveCustomerStatusFromItems = (items: any[]): CustomerOrder['status'] | null => {
    if (!items.length) return null;

    const itemStatuses = items
        .map(item => String(item.itemStatus || '').toUpperCase())
        .filter(Boolean);

    if (!itemStatuses.length) return null;

    const allServedOrCancelled = itemStatuses.every(
        status => status === 'SERVED' || status === 'CANCELLED'
    );
    if (allServedOrCancelled) return 'COMPLETED';

    const allReadyServedOrCancelled = itemStatuses.every(
        status => status === 'READY' || status === 'SERVED' || status === 'CANCELLED'
    );
    if (allReadyServedOrCancelled) return 'READY';

    if (itemStatuses.some(status => status === 'IN_PROGRESS')) return 'IN_PROGRESS';

    if (itemStatuses.some(status => status === 'PENDING')) return 'CONFIRMED';

    return null;
};

// Recalculate order timers
export const recalculateOrderTimers = (orders: KitchenOrder[]): KitchenOrder[] =>
    orders.map(order => {
        if (order.status === 'Cancelled' || order.status === 'Served') return order;

        return {
            ...order,
            orderedMinutesAgo: calculateMinutesAgo(order.createdAt),
            priority: calculatePriority(order.createdAt)
        };
    });

// Derive order status from items
export const deriveOrderStatusFromItems = (
    currentStatus: KitchenOrder['status'],
    items: KitchenOrderItem[]
): KitchenOrder['status'] => {
    if (!items.length) return currentStatus;

    if (items.every(item => item.status === 'Cancelled')) return 'Cancelled';

    if (items.every(item => item.status === 'Ready' || item.status === 'Cancelled')) return 'Ready';

    if (items.some(item => item.status === 'In Progress')) return 'In Progress';

    if (items.some(item => item.status === 'Pending')) return 'Pending';

    return currentStatus;
};

// Order mapping: Convert backend order format to frontend KitchenOrder
export const mapSingleOrder = (order: any): KitchenOrder => ({
    id: order.id.toString(),
    table: `T-${order.tableNumber}`,
    waiter: order.user?.name || order.user?.username || "Server",
    status: mapStatus(order.orderStatus),
    priority: calculatePriority(order.createdAt),
    orderedMinutesAgo: calculateMinutesAgo(order.createdAt),
    customerCount: order.guestCount || 1,
    createdAt: order.createdAt,
    updatedAt: order.updatedAt,
    confirmedByWaiterAt: order.confirmedByWaiterAt,
    confirmedByKitchenAt: order.confirmedByKitchenAt,
    pickedUp: order.pickedUp,
    paymentStatus: order.payment?.status || 'UNPAID',
    tablePaymentRequested: order.table?.paymentRequested || false,
    items: order.orderItems?.map((item: any): KitchenOrderItem => ({
        id: item.id.toString(),
        name: item.menuItem?.name || 'Unknown',
        quantity: item.quantity,
        status: mapStatus(item.itemStatus),
        category: mapCategory(item.menuItem?.category),
        allergens: item.menuItem?.allergiesList || [],
        notes: item.specialInstructions,
        estimatedCookTime: item.menuItem?.estimatedCookingTime || 10
    })) || []
});

// Map backend orders to frontend KitchenOrder format
const mapOrders = (rawData: any[]): KitchenOrder[] =>
    rawData.map(mapSingleOrder);

// Map backend order to frontend CustomerOrder format
export const mapToCustomerOrder = (rawOrder: any): CustomerOrder => {
    const createdAt = rawOrder.createdAt ? new Date(rawOrder.createdAt) : null;
    const rawItems = rawOrder.orderItems || [];
    const derivedStatus = deriveCustomerStatusFromItems(rawItems);
    const fallbackStatus = mapBackendOrderStatusToCustomer(rawOrder.orderStatus as BackendOrderStatus);
    const finalStatus: CustomerOrder['status'] =
        fallbackStatus === 'COMPLETED'
            ? 'COMPLETED'
            : (derivedStatus || fallbackStatus);
    const statusTimestamps: Record<string, Date> = {};

    if (rawOrder.createdAt) {
        statusTimestamps.PLACED = new Date(rawOrder.createdAt);
    }
    if (rawOrder.confirmedByWaiterAt) {
        statusTimestamps.CONFIRMED = new Date(rawOrder.confirmedByWaiterAt);
    }
    if (rawOrder.confirmedByKitchenAt) {
        statusTimestamps.IN_PROGRESS = new Date(rawOrder.confirmedByKitchenAt);
    }

    return {
        id: String(rawOrder.id),
        orderNumber: rawOrder.orderNumber ? String(rawOrder.orderNumber) : String(rawOrder.id),
        tableNumber: String(rawOrder.tableNumber ?? ''),
        status: finalStatus,
        orderedMinutesAgo: createdAt ? calculateMinutesAgo(rawOrder.createdAt) : 0,
        items: rawItems.map((item: any) => ({
            id: String(item.id),
            name: item.menuItem?.name || 'Unknown Item',
            quantity: item.quantity || 0,
            price: item.priceAtOrderTime || item.menuItem?.price || 0,
            notes: item.specialInstructions,
            status: item.itemStatus || 'PENDING'
        })),
        totalAmount: rawOrder.totalPrice || 0,
        statusTimestamps,
        priority: createdAt ? calculatePriority(rawOrder.createdAt) : 0
    };
};

// Customer order creation
export const createOrder = async (tableNumber: string, items: { id: string; quantity: number; specialInstructions?: string }[], guestCount: number = 1) => {
    const payload = {
        tableNumber: parseInt(tableNumber),
        guestCount,
        items: items.map(i => ({
            menuItemId: i.id,
            quantity: i.quantity,
            specialInstructions: i.specialInstructions,
        }))
    };

    // Post the order to the backend
    return authFetchJson(API_URL, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(payload),
        requiresAuth: false,
        redirectOnUnauthorized: false,
    });
};

// Set customer table number in local storage
export const setCustomerTableNumber = (tableNumber: string) => {
    localStorage.setItem(CUSTOMER_TABLE_KEY, tableNumber.trim());
};

// Get customer table number from local storage
export const getCustomerTableNumber = (): string | null => {
    const value = localStorage.getItem(CUSTOMER_TABLE_KEY);
    return value ? value.trim() : null;
};

// Waiter views: Fetch both new and active orders, then merge/deduplicate
export const getWaiterOrders = async (): Promise<KitchenOrder[]> => {
    try {
        const cacheBuster = Date.now();
        const [newRes, activeRes] = await Promise.all([
            authFetch(`${API_URL}?status=ACCEPT_PENDING&_=${cacheBuster}`, {
                headers: {
                    'Cache-Control': 'no-cache',
                    'Pragma': 'no-cache'
                }
            }),
            authFetch(`${API_URL}?_=${cacheBuster}`, {
                headers: {
                    'Cache-Control': 'no-cache',
                    'Pragma': 'no-cache'
                }
            })
        ]);

        if (!newRes.ok || !activeRes.ok) throw new Error('Failed to fetch orders');

        const newOrders = mapOrders(await newRes.json());
        const activeOrders = mapOrders(await activeRes.json());

        // Deduplicate: active orders take precedence
        const orderMap = new Map([...newOrders, ...activeOrders].map(o => [o.id, o]));
        return Array.from(orderMap.values());
    } catch (error) {
        console.error("Error fetching waiter orders:", error);
        return [];
    }
};

// Kitchen views: Fetch all orders
export const getKitchenOrders = async (): Promise<KitchenOrder[]> => {
    const data = await authFetchJson(API_URL);
    return mapOrders(data);
};

// Customer views: Fetch orders for a specific table
export const getCustomerOrders = async (tableNumber?: string | null): Promise<CustomerOrder[]> => {
    try {
        const query = tableNumber && tableNumber.trim()
            ? `?tableNumber=${encodeURIComponent(tableNumber.trim())}`
            : '';
        const response = await authFetchJson(`${API_URL}/customer${query}`, {
            requiresAuth: false,
            redirectOnUnauthorized: false,
        });
        const orders = (response as any[]).map(mapToCustomerOrder);
        return orders;
    } catch (error) {
        console.error('Error fetching customer orders:', error);
        throw error; // throw again so component can handle error
    }
};

// Status updates for both items and orders
export const updateItemStatusInBackend = async (
    orderId: string,
    itemId: string,
    status: string
) => {
    const backendStatus = status === 'In Progress' ? 'IN_PROGRESS' : status.toUpperCase();

    const response = await authFetch(`${API_URL}/${orderId}/items/${itemId}/status?status=${backendStatus}`, {
        method: 'PUT',
    });

    if (!response.ok) {
        throw new Error(`HTTP ${response.status}: ${response.statusText}`);
    }
};

// Update order status
export const updateOrderStatus = async (orderId: string, status: string) => {
    const endpoints: Record<string, string> = {
        'Pending': `/waiter/accept`,
        'In Progress': `/kitchen/confirm`,
        'Ready': `/kitchen/ready`,
        'Picked Up': `/waiter/picked-up`,
        // 'Delivered' is the step where the waiter delivers the order to the customer
        'Delivered': `/waiter/deliver`,
        // 'Served' is the final completion step that updates sales count
        'Served': `/served`,
        'Cancelled': `/kitchen/reject`
    };

    const suffix = endpoints[status];
    if (!suffix) {
        console.warn(`No endpoint for status: ${status}`);
        return;
    }

    return authFetchJson(`${API_URL}/${orderId}${suffix}`, {
        method: 'PUT',
    });
};

// Restore order
export const restoreOrder = async (orderId: string) => {
    return authFetchJson(`${API_URL}/${orderId}/restore`, {
        method: 'PUT',
    });
};

// Request order redo
export const requestOrderRedo = async (orderId: string) => {
    return authFetchJson(`${API_URL}/${orderId}/waiter/redo`, {
        method: 'PUT',
    });
};

// Add items to existing order
export const addItemsToExistingOrder = async (
    orderId: string,
    items: { menuItemId: number; quantity: number; specialInstructions?: string }[]
) => {
    return authFetchJson(`${API_URL}/${orderId}/items`, {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ items }),
    });
};

// Get table bill
export const getTableBill = async (tableId: number): Promise<BillResponse> => {
    return authFetchJson(`${API_URL}/${tableId}/bill`, {
        requiresAuth: false,
        redirectOnUnauthorized: false,
    }) as Promise<BillResponse>;
};

// Request table payment
export const requestTablePayment = async (tableId: number) => {
    return authFetchJson(`${API_URL}/${tableId}/request-payment`, {
        method: 'POST',
        requiresAuth: false,
        redirectOnUnauthorized: false,
    });
};

// Create order payment
export const createOrderPayment = async (orderId: number, amount: number): Promise<OrderPaymentResponse> => {
    return authFetchJson(`${API_URL}/${orderId}/payment`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ amount }),
        requiresAuth: false,
        redirectOnUnauthorized: false,
    }) as Promise<OrderPaymentResponse>;
};

// Confirm order payment
export const confirmOrderPayment = async (
    orderId: number,
    payload: { paymentIntentId?: string; paymentMethodId?: string }
): Promise<OrderPaymentResponse> => {
    return authFetchJson(`${API_URL}/${orderId}/payment/confirm`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(payload),
        requiresAuth: false,
        redirectOnUnauthorized: false,
    }) as Promise<OrderPaymentResponse>;
};