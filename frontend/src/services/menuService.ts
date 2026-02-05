import type {MenuItem} from "../types/MenuItem.ts";

const BASE_URL = 'http://localhost:2800/menuItems';

export async function deleteMenuItem(id: string): Promise<void> {
    console.log('[DEBUG][DELETE] Attempting to delete menu item');
    console.log('[DEBUG][DELETE] ID:', id);
    console.log('[DEBUG][DELETE] URL:', `${BASE_URL}/${id}`);

    const response = await fetch(`${BASE_URL}/${id}`, {
        method: 'DELETE',
    });

    console.log('[DEBUG][DELETE] Response status:', response.status);

    if (!response.ok) {
        const errorText = await response.text();
        console.error('[ERROR][DELETE] Failed to delete menu item');
        console.error('[ERROR][DELETE] Response body:', errorText);
        throw new Error('Failed to delete menu item');
    }

    console.log('[DEBUG][DELETE] Menu item deleted successfully');
}

export async function addMenuItem(item: Omit<MenuItem, 'id'>): Promise<MenuItem> {

    console.log('[DEBUG][POST] Adding new menu item');
    console.log('[DEBUG][POST] Payload:', item);
    console.log('[DEBUG][POST] URL:', BASE_URL);

    const response = await fetch(BASE_URL, {
        method: 'POST', headers: {
            'Content-Type': 'application/json'
        }, body: JSON.stringify(item)
    });

    console.log('[DEBUG][POST] Response status:', response.status);

    if (!response.ok) {
        const errorText = await response.text();
        console.error('[ERROR][POST] Failed to add menu item');
        console.error('[ERROR][POST] Response body:', errorText);
        throw new Error(`Failed to add menu item: ${response.status}`);
    }

    const savedItem: MenuItem = await response.json();
    console.log('[DEBUG][POST] Successfully added menu item:', savedItem);

    return savedItem;
}
export const updateMenuItem = async (id: string, item: MenuItem): Promise<MenuItem> => {
    const response = await fetch(`${BASE_URL}/${id}`, {
        method: 'PUT', headers: {
            'Content-Type': 'application/json',
        },
        body: JSON.stringify(item)
    });
    if (!response.ok) {
        throw new Error('[ERROR][UPDATE] Failed to update menu item');
    }
    return response.json();
};
export async function getMenuItems(): Promise<MenuItem[]> {
    const url = 'http://localhost:2800/menuItems';

    console.log('[DEBUG][GET] Fetching menu items');
    console.log('[DEBUG][GET] URL:', url);

    const response = await fetch(url);

    console.log('[DEBUG][GET] Response status:', response.status);

    if (!response.ok) {
        const errorText = await response.text();
        console.error('[ERROR][GET] Failed to fetch menu items');
        console.error('[ERROR][GET] Response body:', errorText);
        throw new Error('Failed to fetch menu items');
    }

    const data = await response.json();
    // Extract the actual array from the HAL format
    const menuItems: MenuItem[] = data._embedded?.menuItems || [];

    console.log('[DEBUG][GET] Menu items received:', menuItems);
    console.log(
        '[DEBUG][GET] Menu item IDs:',
        menuItems.map(item => item.id)
    );

    return menuItems;
}