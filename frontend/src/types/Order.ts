export interface Order {
    id: string;
    table: string;
    waiter: string;
    orderedMinutesAgo: number;
    status: 'Pending' | 'In Progress' | 'Ready' | 'Served' | 'Cancelled';
    items: OrderItem[];
}

export interface OrderItem {
    name: string;
    quantity: number;
    price: number;
}