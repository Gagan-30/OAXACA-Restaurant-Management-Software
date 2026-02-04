const BASE_URL = 'http://localhost:2800/menuitems';

export async function deleteMenuItem(id: string): Promise<void> {
    const response = await fetch(`${BASE_URL}/${id}`, {
        method: 'DELETE',
    });

    if (!response.ok) {
        throw new Error('Failed to delete menu item');
    }
}