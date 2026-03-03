import type { KitchenOrder, KitchenOrderItem } from '../types/Order';
import type { MenuItem } from '../types/MenuItem';
import { getStoredAuthHeader } from './httpAuth';

const API_URL = 'http://localhost:2800/api/orders';


type OrderStatus = 'ACCEPT_PENDING' | 'PENDING' | 'IN_PROGRESS' | 'READY' | 'SERVED' | 'CANCELLED';
type Category = 'STARTER' | 'MAIN_COURSE' | 'SIDE' | 'BEVERAGE' | 'DESSERT';

// Mapping backend status/category enums to frontend types

const statusMap: Record<OrderStatus, KitchenOrderItem['status']> = {
    'ACCEPT_PENDING': 'Accept Pending',
    'PENDING': 'Pending',
    'IN_PROGRESS': 'In Progress',
    'READY': 'Ready',
    'SERVED': 'Served',
    'CANCELLED': 'Cancelled'
};

const categoryMap: Record<Category, MenuItem['category']> = {
    'STARTER': 'Appetizers',
    'MAIN_COURSE': 'Main Course',
    'SIDE': 'Side',
    'BEVERAGE': 'Beverage',
    'DESSERT': 'Dessert'
};

const mapStatus = (status: string): KitchenOrderItem['status'] =>
    statusMap[status as OrderStatus] || 'Pending';

const mapCategory = (category: string): MenuItem['category'] =>
    categoryMap[category as Category] || 'Main Course';

const calculateMinutesAgo = (dateString: string): number => {
    const diff = Date.now() - new Date(dateString).getTime();
    return Math.floor(diff / 60000);
};

const calculatePriority = (dateString: string): number => {
    const mins = calculateMinutesAgo(dateString);
    return Math.min(100, mins * 2 + 10);
};

export const recalculateOrderTimers = (orders: KitchenOrder[]): KitchenOrder[] =>
    orders.map(order => {
        if (order.status === 'Cancelled' || order.status === 'Served') return order;

        return {
            ...order,
            orderedMinutesAgo: calculateMinutesAgo(order.createdAt),
            priority: calculatePriority(order.createdAt)
        };
    });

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
    waiter: "Server",
    status: mapStatus(order.orderStatus),
    priority: calculatePriority(order.createdAt),
    orderedMinutesAgo: calculateMinutesAgo(order.createdAt),
    customerCount: 1,
    createdAt: order.createdAt,
    updatedAt: order.updatedAt,
    confirmedByWaiterAt: order.confirmedByWaiterAt,
    confirmedByKitchenAt: order.confirmedByKitchenAt,
    items: order.orderItems?.map((item: any): KitchenOrderItem => ({
        id: item.id.toString(),
        name: item.menuItem?.name || 'Unknown',
        quantity: item.quantity,
        status: mapStatus(item.itemStatus),
        category: mapCategory(item.menuItem?.category),
        allergens: item.menuItem?.allergiesList || [],
        notes: item.specialInstructions,
        estimatedCookTime: 10
    })) || []
});

const mapOrders = (rawData: any[]): KitchenOrder[] =>
    rawData.map(mapSingleOrder);

// API helper to handle JSON responses and errors
const fetchJson = async (url: string, options?: RequestInit) => {
    const response = await fetch(url, options);
    if (!response.ok) throw new Error(`HTTP ${response.status}: ${response.statusText}`);
    return response.json();
};

const authHeaders = (baseHeaders: HeadersInit = {}): HeadersInit => {
    const authHeader = getStoredAuthHeader();
    if (!authHeader) {
        return baseHeaders;
    }

    return {
        ...baseHeaders,
        Authorization: authHeader,
    };
};

// Customer order creation
export const createOrder = async (tableNumber: string, items: { id: string; quantity: number }[]) => {
    const payload = {
        tableNumber: parseInt(tableNumber),
        items: items.map(i => ({
            menuItemId: i.id,
            quantity: i.quantity
        }))
    };

    return fetchJson(API_URL, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(payload)
    });
};

// Waiter views: Fetch both new and active orders, then merge/deduplicate
export const getWaiterOrders = async (): Promise<KitchenOrder[]> => {
    try {
        const [newRes, activeRes] = await Promise.all([
            fetch(`${API_URL}?status=ACCEPT_PENDING`, { headers: authHeaders() }),
            fetch(API_URL, { headers: authHeaders() })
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

// Kitchen views: Fetch all orders and filter to active ones (Pending, In Progress, Ready)
export const getKitchenOrders = async (): Promise<KitchenOrder[]> => {
    const data = await fetchJson(API_URL, { headers: authHeaders() });
    const activeStatuses = ['Pending', 'In Progress', 'Ready'];

    return mapOrders(data).filter(o => activeStatuses.includes(o.status));
};

// Status updates for both items and orders
export const updateItemStatusInBackend = async (
    orderId: string,
    itemId: string,
    status: string
) => {
    const backendStatus = status === 'In Progress' ? 'IN_PROGRESS' : status.toUpperCase();

    await fetch(`${API_URL}/${orderId}/items/${itemId}/status?status=${backendStatus}`, {
        method: 'PUT',
        headers: authHeaders(),
    });
};

export const updateOrderStatus = async (orderId: string, status: string) => {
    const endpoints: Record<string, string> = {
        'Pending': `/waiter/accept`,
        'In Progress': `/kitchen/confirm`,
        'Cancelled': `/kitchen/reject`
    };

    const suffix = endpoints[status];
    if (!suffix) {
        console.warn(`No endpoint for status: ${status}`);
        return;
    }

    return fetchJson(`${API_URL}/${orderId}${suffix}`, {
        method: 'PUT',
        headers: authHeaders(),
    });
};