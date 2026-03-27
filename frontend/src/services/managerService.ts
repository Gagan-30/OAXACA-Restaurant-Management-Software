import { authFetch } from './httpAuth';

const MANAGER_API_URL = 'http://localhost:2800/api/manager';

export interface ManagerDashboardResponse {
    tables: any[];
    activeOrders: any[];
    serviceRequests: any[];
    lowStockItems: any[];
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

export async function getDashboardData(): Promise<ManagerDashboardResponse> {
    const response = await authFetch(`${MANAGER_API_URL}/dashboard`, {
        requiresAuth: true,
        redirectOnUnauthorized: true,
    });
    if (!response.ok) throw new Error('Failed to fetch dashboard data');

    return await response.json();
}

export async function getStaffMembers(): Promise<StaffMember[]> {
    const response = await authFetch(`${MANAGER_API_URL}/staff`, {
        requiresAuth: true,
        redirectOnUnauthorized: true,
    });
    if (!response.ok) throw new Error('Failed to fetch staff data');

    return await response.json();
}
