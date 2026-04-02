import type { MenuItem } from "../types/MenuItem.ts";
import { authFetch } from './httpAuth';
const BASE_URL = 'http://localhost:2800/menuitems';

interface BackendMenuItem {
    id: number;
    name: string;
    price: number;
    bulkCostPrice?: number;
    quantityPerBulk?: number;
    sellingPrice?: number;
    quantity?: number;
    lowStockThreshold?: number;
    unitCostPrice?: number;
    profitMargin?: number;
    description?: string;
    available: boolean;
    vegetarian: boolean;
    halal?: boolean;
    glutenFree?: boolean;
    dairyFree?: boolean;
    category: string;
    ingredientsList?: string[];
    extraIngredientsList?: string[];
    allergiesList?: string[];
    calories?: number;
    imageUrl?: string;
    estimatedCookingTime?: number;
    totalProfitRealized?: number;
    totalQuantitySold?: number;
}

interface BackendMenuItemCreate {
    name: string;
    price: number;
    bulkCostPrice: number;
    costPrice: number;
    quantityPerBulk: number;
    sellingPrice: number;
    quantity: number;
    lowStockThreshold: number;
    description?: string;
    available: boolean;
    vegetarian: boolean;
    halal?: boolean;
    glutenFree?: boolean;
    dairyFree?: boolean;
    category: string;
    ingredientsList?: string[];
    extraIngredientsList?: string[];
    allergiesList?: string[];
    calories?: number;
    imageUrl?: string;
    estimatedCookingTime?: number;
    totalProfitRealized?: number;
    totalQuantitySold?: number;
}
// For PUT requests, we need to include the ID as well
interface BackendMenuItemUpdate extends BackendMenuItemCreate {
    id: number;
}


// Helper to convert Backend Data -> Frontend Data
export const mapToFrontend = (backendItem: BackendMenuItem): MenuItem => {
    return {
        id: String(backendItem.id),
        name: backendItem.name,
        price: backendItem.price,
        bulkCostPrice: backendItem.bulkCostPrice ?? 0,
        quantityPerBulk: backendItem.quantityPerBulk ?? 0,
        sellingPrice: backendItem.sellingPrice ?? backendItem.price,
        quantity: backendItem.quantity ?? 0,
        lowStockThreshold: backendItem.lowStockThreshold ?? 10,
        unitCostPrice: backendItem.unitCostPrice,
        profitMargin: backendItem.profitMargin,
        available: backendItem.available,
        vegetarian: backendItem.vegetarian ?? false,
        halal: backendItem.halal ?? false,
        glutenFree: backendItem.glutenFree ?? false,
        dairyFree: backendItem.dairyFree ?? false,
        category: mapBackendToFrontend(backendItem.category),
        ingredients: backendItem.ingredientsList ?? [],
        extraIngredients: backendItem.extraIngredientsList ?? [],
        allergens: backendItem.allergiesList ?? [],
        calories: backendItem.calories,
        imageUrl: backendItem.imageUrl,
        estimatedCookingTime: backendItem.estimatedCookingTime ?? 10,
        totalProfitRealized: backendItem.totalProfitRealized ?? 0,
        totalQuantitySold: backendItem.totalQuantitySold ?? 0
    };
};

// Map frontend category to backend category
const mapCategoryToBackend = (category: MenuItem['category']): string => {
    switch (category) {
        case 'Appetizers': return 'STARTER';
        case 'Main Course': return 'MAIN_COURSE';
        case 'Side': return 'SIDE';
        case 'Beverage': return 'BEVERAGE';
        case 'Dessert': return 'DESSERT';
    }
};

// Map backend category to frontend category
const mapBackendToFrontend = (category: string): MenuItem['category'] => {
    switch (category) {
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
    bulkCostPrice: item.bulkCostPrice,
    costPrice: item.bulkCostPrice,
    quantityPerBulk: item.quantityPerBulk ?? 0,
    sellingPrice: item.sellingPrice ?? item.price,
    quantity: item.quantity ?? 0,
    lowStockThreshold: item.lowStockThreshold ?? 10,
    available: item.available,
    vegetarian: item.vegetarian ?? false,
    halal: item.halal ?? false,
    glutenFree: item.glutenFree ?? false,
    dairyFree: item.dairyFree ?? false,
    category: mapCategoryToBackend(item.category),
    ingredientsList: item.ingredients ?? [],
    extraIngredientsList: item.extraIngredients ?? [],
    allergiesList: item.allergens ?? [],
    calories: item.calories ?? 0,
    imageUrl: item.imageUrl?.trim() || undefined,
    estimatedCookingTime: item.estimatedCookingTime ?? 10,
    totalProfitRealized: item.totalProfitRealized ?? 0,
    totalQuantitySold: item.totalQuantitySold ?? 0
});

// Convert frontend -> backend for updates
const mapUpdateToBackend = (item: MenuItem): BackendMenuItemUpdate => ({
    id: Number(item.id),
    ...mapCreateToBackend(item),
});

// Get all menu items
export async function getMenuItems(): Promise<MenuItem[]> {
    const response = await authFetch(BASE_URL, {
        requiresAuth: false,
        redirectOnUnauthorized: false,
    });
    if (!response.ok) throw new Error('Failed to fetch menu items');

    const data: BackendMenuItem[] = await response.json();

    return data.map(mapToFrontend);
}

// Add a new menu item
export async function addMenuItem(item: Omit<MenuItem, 'id'>): Promise<MenuItem> {
    const payload = mapCreateToBackend(item);

    const response = await authFetch(BASE_URL, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(payload),
    });

    if (!response.ok) {
        const errorText = await response.text();
        throw new Error(errorText || `Failed to add menu item: ${response.status}`);
    }

    const saved: BackendMenuItem = await response.json();
    return mapToFrontend(saved);
}

// Update an existing menu item
export const updateMenuItem = async (id: string, item: MenuItem): Promise<MenuItem> => {
    const payload = mapUpdateToBackend(item);

    const response = await authFetch(`${BASE_URL}/${id}`, {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(payload)
    });

    if (!response.ok) {
        const errorText = await response.text();
        throw new Error(errorText || `Failed to update menu item: ${response.status}`);
    }

    const updated: BackendMenuItem = await response.json();
    return mapToFrontend(updated);
};

// Delete a menu item
export async function deleteMenuItem(id: string): Promise<void> {
    const response = await authFetch(`${BASE_URL}/${id}`, {
        method: 'DELETE',
    });

    if (!response.ok) throw new Error('Failed to delete menu item');
}