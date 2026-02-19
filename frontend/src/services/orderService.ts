import type { KitchenOrder } from '../types/Order';
import type { MenuItem } from '../types/MenuItem';

const API_URL = 'http://localhost:2800/api/orders';

// --- CUSTOMER: SEND ORDER ---
export const createOrder = async (tableNumber: string, items: { id: string; quantity: number }[]) => {
    // Format payload to match Java Map<String, Object> structure
    const payload = {
        tableNumber: parseInt(tableNumber),
        items: items.map(i => ({
            menuItemId: i.id,
            quantity: i.quantity
            // specialInstructions: "None" // Optional field
        }))
    };

    const response = await fetch(API_URL, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(payload)
    });

    if (!response.ok) throw new Error('Failed to place order');
    return response.json();
};

// --- WAITER: GET ORDERS (includes ACCEPT_PENDING) ---
export const getWaiterOrders = async (): Promise<KitchenOrder[]> => {
    try {
        const newOrdersReq = fetch(`${API_URL}?status=ACCEPT_PENDING`);

        const activeOrdersReq = fetch(API_URL);

        const [newRes, activeRes] = await Promise.all([newOrdersReq, activeOrdersReq]);

        if (!newRes.ok || !activeRes.ok) throw new Error('Failed to fetch orders');

        const newOrders = mapOrders(await newRes.json());
        const activeOrders = mapOrders(await activeRes.json());

        const orderMap = new Map();
        [...newOrders, ...activeOrders].forEach(o => orderMap.set(o.id, o));

        return Array.from(orderMap.values());
    } catch (error) {
        console.error("Error fetching waiter orders:", error);
        return [];
    }
};

// --- KITCHEN: GET ORDERS (ONLY PENDING+) ---
export const getKitchenOrders = async (): Promise<KitchenOrder[]> => {
    const response = await fetch(API_URL); // Default GET excludes ACCEPT_PENDING
    if (!response.ok) throw new Error('Failed to fetch kitchen orders');

    const allOrders = mapOrders(await response.json());

    // Filter: Kitchen only sees orders that are truly active
    // We explicitly exclude 'Accept Pending' just in case, and 'Served'/'Cancelled'
    return allOrders.filter(o =>
        o.status === 'Pending' ||
        o.status === 'In Progress' ||
        o.status === 'Ready'
    );
};

// shared mapper
const mapOrders = (rawData: any[]): KitchenOrder[] =>
    rawData.map(order => ({
        id: order.id.toString(),
        table: `T-${order.tableNumber}`,
        waiter: "Server", // Backend doesn't store waiter name yet
        status: mapBackendStatusToFrontend(order.orderStatus),
        priority: calculatePriority(order.createdAt),
        orderedMinutesAgo: calculateMinutesAgo(order.createdAt),
        customerCount: 1, // Placeholder
        createdAt: order.createdAt,
        updatedAt: order.updatedAt,
        confirmedByWaiterAt: order.confirmedByWaiterAt,
        confirmedByKitchenAt: order.confirmedByKitchenAt,
        items: order.orderItems.map((item: any) => ({
            id: item.id.toString(),
            name: item.menuItem.name,
            quantity: item.quantity,
            status: mapBackendStatusToFrontend(item.itemStatus),
            category: mapBackendCategoryToFrontend(item.menuItem.category),
            allergens: item.menuItem.allergiesList || [],
            notes: item.specialInstructions,
            estimatedCookTime: 10 // Placeholder
        }))
    }));

// --- KITCHEN: UPDATE ITEM STATUS ---
export const updateItemStatusInBackend = async (orderId: string, itemId: string, status: string) => {
    // Convert frontend 'In Progress' -> backend 'IN_PROGRESS'
    const backendStatus = status === 'In Progress' ? 'IN_PROGRESS' : status.toUpperCase();

    await fetch(`${API_URL}/${orderId}/items/${itemId}/status?status=${backendStatus}`, {
        method: 'PUT'
    });
};

export const updateOrderStatus = async (orderId: string, status: string) => {
    let endpoint = '';

    // Route logic based on your OrderController.java endpoints
    if (status === 'Pending') {
        // WAITER ACCEPT: Maps to waiterAcceptOrder()
        endpoint = `${API_URL}/${orderId}/waiter/accept`;
    } else if (status === 'In Progress') {
        // KITCHEN START: Maps to kitchenConfirmOrder()
        endpoint = `${API_URL}/${orderId}/kitchen/confirm`;
    } else if (status === 'Cancelled') {
        // KITCHEN REJECT: Maps to kitchenRejectOrder()
        endpoint = `${API_URL}/${orderId}/kitchen/reject`;
    } else {
        console.warn(`No specific endpoint for status ${status}`);
        return;
    }

    const response = await fetch(endpoint, {
        method: 'PUT'
    });

    if (!response.ok) throw new Error(`Failed to update order status to ${status}`);
    return response.json();
};

// --- HELPERS ---
function mapBackendCategoryToFrontend(category: string): MenuItem['category'] {
    switch(category) {
        case 'STARTER': return 'Appetizers';
        case 'MAIN_COURSE': return 'Main Course';
        case 'SIDE': return 'Side';
        case 'BEVERAGE': return 'Beverage';
        case 'DESSERT': return 'Dessert';
        default: return 'Main Course';
    }
}

function mapBackendStatusToFrontend(status: string): KitchenOrderItem['status'] {
    switch(status) {
        case 'ACCEPT_PENDING': return 'Accept Pending';
        case 'PENDING': return 'Pending';
        case 'IN_PROGRESS': return 'In Progress';
        case 'READY': return 'Ready';
        case 'SERVED': return 'Served';
        case 'CANCELLED': return 'Cancelled';
        default: return 'Pending';
    }
}

function calculateMinutesAgo(dateString: string) {
    const created = new Date(dateString);
    const now = new Date();
    return Math.floor((now.getTime() - created.getTime()) / 60000);
}

function calculatePriority(dateString: string) {
    const mins = calculateMinutesAgo(dateString);
    return Math.min(100, mins * 2 + 10);
}