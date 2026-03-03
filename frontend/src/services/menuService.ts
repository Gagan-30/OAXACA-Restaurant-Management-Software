import type {MenuItem} from "../types/MenuItem.ts";
import { getStoredAuthHeader } from './httpAuth';
const BASE_URL = 'http://localhost:2800/menuitems';

interface BackendMenuItem {
    id: number;
    name: string;
    price: number;
    description: string;
    available: boolean;
    vegetarian: boolean;
    category: string;
    allergiesList?: string[];
    calories?: number;
}

interface BackendMenuItemCreate {
    name: string;
    price: number;
    description: string;
    available: boolean;
    vegetarian: boolean;
    category: string;
    allergiesList?: string[];
    calories?: number;
}
// For PUT requests, we need to include the ID as well
interface BackendMenuItemUpdate extends BackendMenuItemCreate {
    id: number;
}


// Helper to convert Backend Data -> Frontend Data
const mapToFrontend = (backendItem: BackendMenuItem): MenuItem => {
    return {
        id: String(backendItem.id),
        name: backendItem.name,
        price: backendItem.price,
        description: backendItem.description,
        available: backendItem.available,
        vegetarian: backendItem.vegetarian ?? false,
        category: mapBackendToFrontend(backendItem.category),
        allergens: backendItem.allergiesList ?? [],
        calories: backendItem.calories,
    };
};

const mapCategoryToBackend = (category: MenuItem['category']): string => {
    switch(category) {
        case 'Appetizers': return 'STARTER';
        case 'Main Course': return 'MAIN_COURSE';
        case 'Side': return 'SIDE';
        case 'Beverage': return 'BEVERAGE';
        case 'Dessert': return 'DESSERT';
    }
};

const mapBackendToFrontend = (category: string): MenuItem['category'] => {
    switch(category) {
        case 'STARTER': return 'Appetizers';
        case 'MAIN_COURSE': return 'Main Course';
        case 'SIDE': return 'Side';
        case 'BEVERAGE': return 'Beverage';
        case 'DESSERT': return 'Dessert';
        default: return category as MenuItem['category'];
    }
};

// Convert frontend -> backend
const mapCreateToBackend = (item: Omit<MenuItem, 'id'>): BackendMenuItemCreate => ({
    name: item.name,
    price: item.price,
    description: item.description,
    available: item.available,
    vegetarian: item.vegetarian,
    category: mapCategoryToBackend(item.category),
    allergiesList: item.allergens ?? [],
    calories: item.calories,
});

const mapUpdateToBackend = (item: MenuItem): BackendMenuItemUpdate => ({
    id: Number(item.id),
    ...mapCreateToBackend(item),
});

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

export async function getMenuItems(): Promise<MenuItem[]> {
    const response = await fetch(BASE_URL);
    if (!response.ok) throw new Error('Failed to fetch menu items');

    const data: BackendMenuItem[] = await response.json();

    return data.map(mapToFrontend);
}

export async function addMenuItem(item: Omit<MenuItem, 'id'>): Promise<MenuItem> {
    const payload = mapCreateToBackend(item);

    const response = await fetch(BASE_URL, {
        method: 'POST',
        headers: authHeaders({'Content-Type': 'application/json'}),
        body: JSON.stringify(payload),
    });

    if (!response.ok) throw new Error(`Failed to add menu item: ${response.status}`);

    const saved: BackendMenuItem = await response.json();
    return mapToFrontend(saved);
}

export const updateMenuItem = async (id: string, item: MenuItem): Promise<MenuItem> => {
    const payload = mapUpdateToBackend(item);

    const response = await fetch(`${BASE_URL}/${id}`, {
        method: 'PUT',
        headers: authHeaders({'Content-Type': 'application/json'}),
        body: JSON.stringify(payload)
    });

    if (!response.ok) throw new Error('Failed to update menu item');

    const updated: BackendMenuItem = await response.json();
    return mapToFrontend(updated);
};

export async function deleteMenuItem(id: string): Promise<void> {
    const response = await fetch(`${BASE_URL}/${id}`, {
        method: 'DELETE',
        headers: authHeaders(),
    });

    if (!response.ok) throw new Error('Failed to delete menu item');
}