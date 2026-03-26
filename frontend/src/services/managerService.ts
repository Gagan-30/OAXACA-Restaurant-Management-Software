import { authFetch } from './httpAuth';

const BASE_URL = 'http://localhost:2800/api/manager/dashboard';

export interface ManagerDashboardResponse {
    tables: any[];
    activeOrders: any[];
    serviceRequests: any[];
    lowStockItems: any[];
}

export async function getDashboardData(): Promise<ManagerDashboardResponse> {
    const response = await authFetch(BASE_URL, {
        requiresAuth: true,
        redirectOnUnauthorized: true,
    });
    if (!response.ok) throw new Error('Failed to fetch dashboard data');

    return await response.json();
}
