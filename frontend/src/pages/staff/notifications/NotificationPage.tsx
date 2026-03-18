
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
          <ul className="notification-history-list">
            {notifications.map(n => (
              <li key={n.id} className={n.read ? 'notification read' : 'notification unread'}>
                <div className="notification-row">
                  <div>
                    <div className="notification-title">{n.title}</div>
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
        )}
      </div>
    </div>
  );
};

export default NotificationPage;