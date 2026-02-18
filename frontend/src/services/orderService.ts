import type { KitchenOrder } from '../types/Order';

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
    const response = await fetch(`${API_URL}?status=ACCEPT_PENDING`);
    if (!response.ok) throw new Error('Failed to fetch waiter orders');
    return mapOrders(await response.json());
};

// --- KITCHEN: GET ORDERS (ONLY PENDING+) ---
export const getKitchenOrders = async (): Promise<KitchenOrder[]> => {
    const response = await fetch(`${API_URL}?status=PENDING`);
    if (!response.ok) throw new Error('Failed to fetch kitchen orders');
    return mapOrders(await response.json());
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
    const backendStatus = status === 'In Progress' ? 'IN_PROGRESS' : status.toUpperCase();

    const response = await fetch(`${API_URL}/${orderId}`, {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ orderStatus: backendStatus })
    });

    if (!response.ok) throw new Error('Failed to update order status');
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
        default: return category as MenuItem['category'];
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