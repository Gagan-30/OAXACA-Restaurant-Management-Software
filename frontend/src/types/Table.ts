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