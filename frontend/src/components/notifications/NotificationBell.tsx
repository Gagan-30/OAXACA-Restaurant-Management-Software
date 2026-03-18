import React, { useState, useRef, useEffect } from 'react';
import './NotificationBell.css';

export interface Notification {
  id: string;
  message: string;
  read: boolean;
}

interface NotificationBellProps {
  notifications: Notification[];
  onNotificationClick?: (notification: Notification) => void;
}

const NotificationBell: React.FC<NotificationBellProps> = ({ notifications, onNotificationClick }) => {
  const [open, setOpen] = useState(false);
  const bellRef = useRef<HTMLDivElement>(null);

  const unreadCount = notifications.filter(n => !n.read).length;

  useEffect(() => {
    const handleClickOutside = (event: MouseEvent) => {
      if (bellRef.current && !bellRef.current.contains(event.target as Node)) {
        setOpen(false);
      }
    };
    if (open) {
      document.addEventListener('mousedown', handleClickOutside);
    } else {
      document.removeEventListener('mousedown', handleClickOutside);
    }
    return () => {
      document.removeEventListener('mousedown', handleClickOutside);
    };
  }, [open]);

  return (
    <div className="notification-bell" ref={bellRef}>
      <button className="bell-btn" onClick={() => setOpen(!open)} aria-label="Notifications">
        <span className="bell-icon" role="img" aria-label="bell">🔔</span>
        {unreadCount > 0 && <span className="badge">{unreadCount}</span>}
      </button>
      {open && (
        <div className="dropdown">
          <div className="dropdown-header">Notifications</div>
          <ul className="notification-list">
            {notifications.length === 0 ? (
              <li className="empty">No notifications</li>
            ) : (
              notifications.map(n => (
                <li
                  key={n.id}
                  className={n.read ? 'notification read' : 'notification unread'}
                  onClick={() => onNotificationClick && onNotificationClick(n)}
                >
                  {n.message}
                </li>
              ))
            )}
          </ul>
        </div>
      )}
    </div>
  );
};

export default NotificationBell;
