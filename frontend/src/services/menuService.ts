import type {MenuItem} from "../types/MenuItem.ts";

const BASE_URL = 'http://localhost:2800/menuitems';

export async function deleteMenuItem(id: string): Promise<void> {

    const response = await fetch(`${BASE_URL}/${id}`, {
        method: 'DELETE',
    });

    console.log('Response status:', response.status);

    if (!response.ok) throw new Error('Failed to delete menu item');

    console.log('Menu item deleted successfully');
}

export async function addMenuItem(item: Omit<MenuItem, 'id'>): Promise<MenuItem> {
    const response = await fetch(BASE_URL, {
        method: 'POST', headers: {'Content-Type': 'application/json'}, body: JSON.stringify(item),
    });

    if (!response.ok) throw new Error(`Failed to add menu item: ${response.status}`);

    const saved = await response.json();

    return {
        ...saved, allergens: saved.allergiesList ?? [],
    };
}

export const updateMenuItem = async (id: string, item: MenuItem): Promise<MenuItem> => {
    const payload = {
        ...item, allergiesList: item.allergens ?? []
    }

    const response = await fetch(`${BASE_URL}/${id}`, {
        method: 'PUT', headers: {
            'Content-Type': 'application/json',
        }, body: JSON.stringify(payload)
    });
    if (!response.ok) throw new Error('Failed to update menu item');

    return response.json();
};

export async function getMenuItems(): Promise<MenuItem[]> {
    const response = await fetch(BASE_URL);

    if (!response.ok) throw new Error('Failed to fetch menu items');

    const data: MenuItem[] = await response.json();

    return data.map(item => ({
        ...item,
        allergens: item.allergiesList ?? [],
    }));
}