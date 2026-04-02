import React, { useState, useRef, useEffect } from 'react';
import { Bell } from 'react-bootstrap-icons';
import './NotificationBell.css';

export interface Notification {
  id: string;
  message: string;
  read: boolean;
}

interface NotificationBellProps {
  notifications?: Notification[];
  onNotificationClick?: (notification: Notification) => void;
  onClickAction?: () => void;
  titleOverride?: string;
  iconOverride?: React.ReactNode;
}

// NotificationBell component
const NotificationBell: React.FC<NotificationBellProps> = ({ notifications = [], onNotificationClick, onClickAction, titleOverride, iconOverride }) => {
  const [open, setOpen] = useState(false);
  const bellRef = useRef<HTMLDivElement>(null);

  const unreadCount = notifications.filter(n => !n.read).length;

  // Close the dropdown when clicking outside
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

  // Handle bell click
  const handleBellClick = () => {
    if (onClickAction) {
      onClickAction();
      return;
    }
    setOpen(!open);
  };

  return (
    <div className="notification-bell" ref={bellRef}>
      <button className="bell-btn" onClick={handleBellClick} aria-label="Notifications" title={titleOverride}>
        <span className="bell-icon" aria-label="bell">{iconOverride || <Bell size={20} />}</span>
        {unreadCount > 0 && !onClickAction && <span className="bell-badge">{unreadCount}</span>}
      </button>
      {open && !onClickAction && (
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
