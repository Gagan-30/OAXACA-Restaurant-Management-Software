import { authFetch, authFetchJson } from './httpAuth';

const BASE_URL = 'http://localhost:2800/api/tables';

export interface TableWaiter {
  id: number;
  username?: string;
  name?: string;
}

export interface RestaurantTable {
  id: number;
  tableNumber: number;
  capacity?: number;
  occupied: boolean;
  currentGuests?: number;
  section?: string;
  assignedWaiter?: TableWaiter | null;
}

export const getTables = async (): Promise<RestaurantTable[]> => {
  const data = await authFetchJson(BASE_URL);
  return data as RestaurantTable[];
};

export const getAvailableTables = async (): Promise<RestaurantTable[]> => {
  const data = await authFetchJson(`${BASE_URL}/available`);
  return data as RestaurantTable[];
};

export const assignWaiterToTable = async (
  tableId: number,
  waiterId: number
): Promise<RestaurantTable> => {
  const response = await authFetch(`${BASE_URL}/${tableId}/assign-waiter`, {
    method: 'PUT',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ waiterId }),
  });

  if (!response.ok) {
    throw new Error(`Failed to assign waiter: ${response.status}`);
  }

  return (await response.json()) as RestaurantTable;
};

export const unassignWaiterFromTable = async (
  tableId: number
): Promise<RestaurantTable> => {
  const response = await authFetch(`${BASE_URL}/${tableId}/unassign-waiter`, {
    method: 'PUT',
  });

  if (!response.ok) {
    throw new Error(`Failed to unassign waiter: ${response.status}`);
  }

  return (await response.json()) as RestaurantTable;
};

export const updateTableOccupancy = async (
  tableId: number,
  occupied: boolean,
  currentGuests: number
): Promise<RestaurantTable> => {
  const response = await authFetch(`${BASE_URL}/${tableId}/occupancy`, {
    method: 'PUT',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ occupied, currentGuests }),
  });

  if (!response.ok) {
    throw new Error(`Failed to update occupancy: ${response.status}`);
  }

  return (await response.json()) as RestaurantTable;
};
