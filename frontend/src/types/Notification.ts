export type NotificationType = 
  | 'ORDER_CREATED'
  | 'ORDER_STATUS_CHANGED'
  | 'KITCHEN_UPDATE'
  | 'NEW_CUSTOMER_ORDER'
  | 'ORDER_READY'
  | 'ASSISTANCE_REQUIRED'
  | 'ORDER_DELIVERED'
  | 'ALERT';

export interface Notification {
  id: number;
  userId: number;
  title: string;
  type: NotificationType;
  message: string;
  createdAt: Date;
  read: boolean;
  createdByUsername?: string;
  createdByRole?: string;
}