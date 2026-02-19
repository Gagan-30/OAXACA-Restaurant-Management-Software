import type {MenuItem} from "./MenuItem.ts";

export interface Order {
    id: string;
    table: string;
    waiter: string;
    orderedMinutesAgo: number;
    status: 'Accepted Pending' |'Pending' | 'In Progress' | 'Ready' | 'Served' | 'Cancelled';
    items: OrderItem[];
}

export interface OrderItem {
    id : string;
    name: string;
    quantity: number;
    status: 'Accepted Pending' |'Pending' | 'In Progress' | 'Ready' | 'Served' | 'Cancelled';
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
}