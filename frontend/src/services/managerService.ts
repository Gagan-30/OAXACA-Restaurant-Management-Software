import { authFetch } from './httpAuth';

const MANAGER_API_URL = 'http://localhost:2800/api/manager';

export interface ManagerDashboardResponse {
    tables: any[];
    activeOrders: any[];
    lowStockItems: any[];
    allMenuItems: MenuItem[];
    summary: any;
}

export interface MenuItem {
    id: number;
    name: string;
    price: number;
    bulkCostPrice: number;
    available: boolean;
    category: string;
    quantity: number;
    lowStockThreshold: number;
    costPrice: number;
    quantityPerBulk: number;
    unitCostPrice: number;
    sellingPrice: number;
    profitMargin: number;
    totalProfitRealized: number;
    totalQuantitySold: number;
}

export interface StaffMember {
    id: number;
    name: string;
    username: string;
    role: string;
    salesCount: number;
    totalRevenue: number;
    totalProfit: number;
}

// Get dashboard data
export async function getDashboardData(): Promise<ManagerDashboardResponse> {
    const response = await authFetch(`${MANAGER_API_URL}/dashboard`, {
        requiresAuth: true,
        redirectOnUnauthorized: true,
    });
    if (!response.ok) throw new Error('Failed to fetch dashboard data');

    return await response.json();
}

// Get staff members
export async function getStaffMembers(): Promise<StaffMember[]> {
    const response = await authFetch(`${MANAGER_API_URL}/staff`, {
        requiresAuth: true,
        redirectOnUnauthorized: true,
    });
    if (!response.ok) throw new Error('Failed to fetch staff data');

    return await response.json();
}

// Get analytics data
export async function getAnalyticsData(): Promise<any> {
    const response = await authFetch(`${MANAGER_API_URL}/analytics`, {
        requiresAuth: true,
        redirectOnUnauthorized: true,
    });
    if (!response.ok) throw new Error('Failed to fetch analytics data');

    return await response.json();
}
// Fetches the minimum profit margin percentage from the backend (e.g. 0.6)
export async function getMinimumMargin(): Promise<number> {
    const response = await authFetch(`${MANAGER_API_URL}/pricing/margin`, {
        requiresAuth: true,
        redirectOnUnauthorized: true,
    });
    if (!response.ok) throw new Error('Failed to fetch profit margin');

    return await response.json();
}

// Submits a new profit margin threshold to the backend (e.g. 0.6 for 60%)
export async function updateMinimumMargin(margin: number): Promise<void> {
    const response = await authFetch(`${MANAGER_API_URL}/pricing/margin`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(margin),
        requiresAuth: true,
        redirectOnUnauthorized: true,
    });
    if (!response.ok) throw new Error('Failed to update profit margin');
}
