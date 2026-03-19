import type {MenuItem} from "./MenuItem.ts";

export interface Order {
    id: string;
    table: string;
    waiter: string;
    orderedMinutesAgo: number;
    status: 'Accept Pending' |'Pending' | 'In Progress' | 'Ready' | 'Served' | 'Cancelled';
    items: OrderItem[];
}

export interface OrderItem {
    id : string;
    name: string;
    quantity: number;
    status: 'Accept Pending' |'Pending' | 'In Progress' | 'Ready' | 'Served' | 'Cancelled';
}

export interface CustomerOrder {
    id: string;
    orderNumber?: string;
    tableNumber: string;
    status: 'PLACED' | 'CONFIRMED' | 'IN_PROGRESS' | 'READY' | 'COMPLETED';
    orderedMinutesAgo: number;
    items: CustomerOrderItem[];
    totalAmount?: number;
    statusTimestamps?: Record<string, Date>;
    priority: number;
}

export interface CustomerOrderItem {
    id: string;
    name: string;
    quantity: number;
    price: number;
    notes?: string;
    status: string;
}

export interface KitchenOrderItem extends OrderItem {
    category: MenuItem['category'];
    allergens?: string[];
    notes?: string;
    estimatedCookTime: number;
}

export interface KitchenOrder extends Order {
    items: KitchenOrderItem[];
    priority: number;
    customerCount: number;
    createdAt: string;
    updatedAt: string;
    confirmedByWaiterAt?: string | null;
    confirmedByKitchenAt?: string | null;
    pickedUp?: boolean;
    paymentStatus?: string;
    tablePaymentRequested?: boolean;
}