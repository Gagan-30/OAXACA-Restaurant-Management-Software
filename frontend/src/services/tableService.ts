import { authFetch, authFetchJson } from './httpAuth';
import type { RestaurantTable } from '../types/Table';
const BASE_URL = 'http://localhost:2800/api/tables';

export const getTables = async (): Promise<RestaurantTable[]> => {
  const data = await authFetchJson(BASE_URL, {
    requiresAuth: false,
    redirectOnUnauthorized: false,
  });
  return data as RestaurantTable[];
};

export const getAvailableTables = async (): Promise<RestaurantTable[]> => {
  const data = await authFetchJson(`${BASE_URL}/available`, {
    requiresAuth: false,
    redirectOnUnauthorized: false,
  });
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

export const createTable = async (
  tableData: Partial<RestaurantTable>
): Promise<RestaurantTable> => {
  const response = await authFetch(BASE_URL, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(tableData),
  });

  if (!response.ok) {
    throw new Error(`Failed to create table: ${response.status}`);
  }

  return (await response.json()) as RestaurantTable;
};

export const updateTable = async (
  tableId: number,
  tableData: Partial<RestaurantTable>
): Promise<RestaurantTable> => {
  const response = await authFetch(`${BASE_URL}/${tableId}`, {
    method: 'PUT',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(tableData),
  });

  if (!response.ok) {
    throw new Error(`Failed to update table: ${response.status}`);
  }

  return (await response.json()) as RestaurantTable;
};

export const deleteTable = async (
  tableId: number
): Promise<void> => {
  const response = await authFetch(`${BASE_URL}/${tableId}`, {
    method: 'DELETE',
  });

  if (!response.ok) {
    throw new Error(`Failed to delete table: ${response.status}`);
  }
};

