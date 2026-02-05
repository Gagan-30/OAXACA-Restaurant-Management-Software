import type {MenuItem} from "../types/MenuItem.ts";

const BASE_URL = 'http://localhost:2800/menuItems';

export async function deleteMenuItem(id: string): Promise<void> {

    const response = await fetch(`${BASE_URL}/${id}`, {
        method: 'DELETE',
    });

    console.log('[DEBUG][DELETE] Response status:', response.status);

    if (!response.ok) {
        throw new Error('Failed to delete menu item');
    }

    console.log('[DEBUG][DELETE] Menu item deleted successfully');
}

export async function addMenuItem(item: Omit<MenuItem, 'id'>): Promise<MenuItem> {
    const response = await fetch(BASE_URL, {
        method: 'POST', headers: {'Content-Type': 'application/json'}, body: JSON.stringify(item),
    });

    if (!response.ok) throw new Error(`Failed to add menu item: ${response.status}`);

    const saved = await response.json();

    return {
        ...saved, allergens: saved.allergiesList ?? [],   // ← HERE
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
    if (!response.ok) {
        throw new Error('[ERROR][UPDATE] Failed to update menu item');
    }
    return response.json();
};

export async function getMenuItems(): Promise<MenuItem[]> {
    const response = await fetch(BASE_URL);
    if (!response.ok) throw new Error('Failed to fetch menu items');

    const data = await response.json();
    const rawItems = data._embedded?.menuItems || [];

    const menuItems: MenuItem[] = rawItems.map((it: any) => {
        const href = it._links?.self?.href;
        const id = href ? href.split('/').pop()! : '';

        return {
            ...it, id, allergens: it.allergiesList ?? [],   // ← HERE
        };
    });

    return menuItems;
}