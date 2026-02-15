import type {MenuItem} from "../types/MenuItem.ts";

const BASE_URL = 'http://localhost:2800/menuitems';

// Internal interface to match exactly what the Java Backend sends
interface BackendMenuItem {
    id: number;           // Backend sends Long (number)
    name: string;
    price: number;
    description: string;
    available: boolean;
    category: string;
    allergiesList?: string[]; // Backend field name
}

// Helper to convert Backend Data -> Frontend Data
const mapToFrontend = (backendItem: BackendMenuItem): MenuItem => {
    return {
        id: String(backendItem.id), // FORCE conversion to String
        name: backendItem.name,
        price: backendItem.price,
        description: backendItem.description,
        available: backendItem.available,
        category: backendItem.category as MenuItem['category'], // Cast to your Union type
        allergens: backendItem.allergiesList ?? [], // Map allergiesList -> allergens
    };
};

export async function getMenuItems(): Promise<MenuItem[]> {
    const response = await fetch(BASE_URL);
    if (!response.ok) throw new Error('Failed to fetch menu items');

    const data: BackendMenuItem[] = await response.json();

    // Convert every item using the helper
    return data.map(mapToFrontend);
}

export async function addMenuItem(item: Omit<MenuItem, 'id'>): Promise<MenuItem> {
    // Map Frontend -> Backend structure for sending
    const payload = {
        ...item,
        allergiesList: item.allergens ?? []
    };

    const response = await fetch(BASE_URL, {
        method: 'POST',
        headers: {'Content-Type': 'application/json'},
        body: JSON.stringify(payload),
    });

    if (!response.ok) throw new Error(`Failed to add menu item: ${response.status}`);

    const saved: BackendMenuItem = await response.json();
    return mapToFrontend(saved);
}

export const updateMenuItem = async (id: string, item: MenuItem): Promise<MenuItem> => {
    // Map Frontend -> Backend structure
    const payload = {
        ...item,
        id: Number(id), // Send ID as number to keep Backend Jackson happy
        allergiesList: item.allergens ?? []
    };

    const response = await fetch(`${BASE_URL}/${id}`, {
        method: 'PUT',
        headers: {'Content-Type': 'application/json'},
        body: JSON.stringify(payload)
    });

    if (!response.ok) throw new Error('Failed to update menu item');

    const updated: BackendMenuItem = await response.json();
    return mapToFrontend(updated);
};

export async function deleteMenuItem(id: string): Promise<void> {
    const response = await fetch(`${BASE_URL}/${id}`, {
        method: 'DELETE',
    });

    console.log('Response status:', response.status);

    if (!response.ok) throw new Error('Failed to delete menu item');

    console.log('Menu item deleted successfully');
}