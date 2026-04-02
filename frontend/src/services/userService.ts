import { authFetch, authFetchJson } from './httpAuth';

const ADMIN_USERS_API = 'http://localhost:2800/api/admin/users';

export interface AdminUser {
    id: number;
    name: string;
    username: string;
    role: string;
}

// Fetch all users
export async function fetchUsers(): Promise<AdminUser[]> {
    return authFetchJson(ADMIN_USERS_API, {
        method: 'GET',
    });
}

// Delete user
export async function deleteUser(id: number): Promise<void> {
    const response = await authFetch(`${ADMIN_USERS_API}/${id}`, {
        method: 'DELETE',
    });

    if (!response.ok) {
        throw new Error(`Failed to delete user with ID ${id}`);
    }
}

// Update user password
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

// Update user role
export async function updateUserRole(id: number, newRole: string): Promise<void> {
    const response = await authFetch(`${ADMIN_USERS_API}/${id}/role`, {
        method: 'PUT',
        headers: {
            'Content-Type': 'application/json',
        },
        body: JSON.stringify({ newRole }),
    });

    if (!response.ok) {
        const errorMessage = await response.text();
        throw new Error(errorMessage || 'Failed to update role');
    }
}

// Update user details
export async function updateUserDetails(id: number, name: string, username: string): Promise<void> {
    const response = await authFetch(`${ADMIN_USERS_API}/${id}/details`, {
        method: 'PUT',
        headers: {
            'Content-Type': 'application/json',
        },
        body: JSON.stringify({ name, username }),
    });

    if (!response.ok) {
        const errorMessage = await response.text();
        throw new Error(errorMessage || 'Failed to update user details');
    }
}