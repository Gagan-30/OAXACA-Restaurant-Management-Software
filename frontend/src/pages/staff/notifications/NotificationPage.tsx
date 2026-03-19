
import { useEffect, useState } from 'react';
import SideNav from '../../../components/layout/SideNav';
import './NotificationPage.css';
import type { Notification } from '../../../types/Notification';
import {
  fetchNotifications,
  markNotificationRead,
  markAllNotificationsRead
} from '../../../services/notificationService';

const NotificationPage = () => {
  const [notifications, setNotifications] = useState<Notification[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [clearing, setClearing] = useState(false);

  const loadNotifications = async () => {
    setLoading(true);
    setError(null);
    try {
      const data = await fetchNotifications();
      setNotifications(data.sort((a, b) => new Date(b.createdAt).getTime() - new Date(a.createdAt).getTime()));
    } catch (err: any) {
      setError(err.message || 'Failed to load notifications');
    }
    setLoading(false);
  };

  useEffect(() => {
    loadNotifications();
  }, []);

  const handleMarkRead = async (id: number) => {
    try {
      await markNotificationRead(id);
      setNotifications(notifications => notifications.map(n => n.id === id ? { ...n, read: true } : n));
    } catch (err: any) {
      setError(err.message || 'Failed to mark as read');
    }
  };

  const handleClearAll = async () => {
    setClearing(true);
    try {
      await markAllNotificationsRead();
      setNotifications(notifications => notifications.map(n => ({ ...n, read: true })));
    } catch (err: any) {
      setError(err.message || 'Failed to clear notifications');
    }
    setClearing(false);
  };

  const [expandedGroups, setExpandedGroups] = useState<Record<string, boolean>>({});

  const extractOrderKey = (notification: Notification) => {
    const match = notification.message.match(/Order\s+(\d+)/i);
    return match ? `Order ${match[1]}` : 'Other';
  };

  const getNotificationTypeClass = (type: Notification['type']): string => {
    switch (type) {
      case 'ORDER_CREATED':
      case 'ORDER_READY':
      case 'ORDER_DELIVERED':
        return 'notification-type-success';
      case 'NEW_CUSTOMER_ORDER':
        return 'notification-type-info';
      case 'KITCHEN_UPDATE':
        return 'notification-type-warning';
      case 'ALERT':
      case 'ASSISTANCE_REQUIRED':
        return 'notification-type-danger';
      case 'ORDER_STATUS_CHANGED':
      default:
        return 'notification-type-secondary';
    }
  };

  const groupedNotifications = notifications.reduce<Record<string, Notification[]>>((acc, n) => {
    const key = extractOrderKey(n);
    if (!acc[key]) acc[key] = [];
    acc[key].push(n);
    return acc;
  }, {});

  const toggleGroup = (group: string) => {
    setExpandedGroups(prev => ({ ...prev, [group]: !prev[group] }));
  };

  const visibleNotifications = (group: string) => {
    const groupList = groupedNotifications[group] ?? [];
    if (!expandedGroups[group]) {
      return groupList.slice(0, 1); // show only latest when collapsed
    }
    return groupList;
  };

  return (
    <div className="notification-page-container">
      <SideNav />
      <div className="notification-page-content">
        <h1>Notification History</h1>
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 16 }}>
          <span>{notifications.filter(n => !n.read).length} unread</span>
          <button className="clear-btn" onClick={handleClearAll} disabled={clearing || notifications.length === 0}>
            {clearing ? 'Clearing...' : 'Mark all as read'}
          </button>
        </div>
        {loading ? (
          <div>Loading notifications...</div>
        ) : error ? (
          <div className="error">{error}</div>
        ) : notifications.length === 0 ? (
          <div>No notifications found.</div>
        ) : (
          <div className="notification-groups">
            {Object.entries(groupedNotifications).map(([group, items]) => {
              const display = visibleNotifications(group).sort((a, b) => new Date(b.createdAt).getTime() - new Date(a.createdAt).getTime());
              const unreadInGroup = items.filter(n => !n.read).length;
              const isExpanded = !!expandedGroups[group];

              return (
                <div key={group} className="notification-group">
                  <button className="group-header" onClick={() => toggleGroup(group)}>
                    <span className="group-title">
                      {group} ({items.length})
                      {unreadInGroup > 0 ? ` • ${unreadInGroup} unread` : ''}
                    </span>
                    <span className="group-toggle">{isExpanded ? '▾' : '▸'}</span>
                  </button>

                  <ul className="notification-history-list">
                    {display.map(n => (
                      <li key={n.id} className={`${n.read ? 'notification read' : 'notification unread'} ${getNotificationTypeClass(n.type)}`}>
                        <div className="notification-row">
                          <div>
                            <div className="notification-title">{n.title}</div>
                            <div className="notification-created-by">
                                {n.createdByUsername && (
                                    <span>
                                        From: <strong>{n.createdByUsername}</strong>{n.createdByRole ? ` (${n.createdByRole})` : ''}
                                    </span>
                                )}
                            </div>
                            <div className="notification-message">{n.message}</div>
                            <div className="notification-date">{new Date(n.createdAt).toLocaleString()}</div>
                          </div>
                          {!n.read && (
                            <button className="mark-read-btn" onClick={() => handleMarkRead(n.id)}>
                              Mark as read
                            </button>
                          )}
                        </div>
                      </li>
                    ))}
                  </ul>

                  {isExpanded && items.length > 1 && (
                    <div className="group-footer">Showing {items.length} entries</div>
                  )}
                </div>
              );
            })}
          </div>
        )}
      </div>
    </div>
  );
};

export default NotificationPage;