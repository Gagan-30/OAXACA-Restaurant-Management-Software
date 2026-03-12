import { authFetch, authFetchJson } from './httpAuth';

const ADMIN_USERS_API = 'http://localhost:2800/api/admin/users';

export interface AdminUser {
    id: number;
    name: string;
    username: string;
    role: string;
}

/**
 * Fetches all users from the database.
 * Requires ADMIN role.
 */
export async function fetchUsers(): Promise<AdminUser[]> {
    return authFetchJson(ADMIN_USERS_API, {
        method: 'GET',
    });
}

/**
 * Deletes a user by their ID.
 * Requires ADMIN role.
 */
export async function deleteUser(id: number): Promise<void> {
    const response = await authFetch(`${ADMIN_USERS_API}/${id}`, {
        method: 'DELETE',
    });

    if (!response.ok) {
        throw new Error(`Failed to delete user with ID ${id}`);
    }
}

/**
 * Updates a user's password.
 * Requires ADMIN role.
 */
export async function updateUserPassword(id: number, newPassword: string): Promise<void> {
    const response = await authFetch(`${ADMIN_USERS_API}/${id}/password`, {
        method: 'PUT',
        headers: {
            'Content-Type': 'application/json',
        },
        body: JSON.stringify({ newPassword }),
    });

    if (!response.ok) {
        const errorMessage = await response.text();
        throw new Error(errorMessage || 'Failed to update password');
    }
}