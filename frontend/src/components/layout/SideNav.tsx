import { useState } from 'react';
import { useLocation, useNavigate } from 'react-router-dom';
import {
  Receipt, ClipboardCheck, ListTask,
  Grid3x3Gap, Bell, Speedometer2, Person,
  BoxArrowRight, ChevronLeft, ChevronRight,
  Check2Square, CreditCard, Egg
} from 'react-bootstrap-icons';
import { getStoredUser, logoutUser } from '../../services/httpAuth';
import './SideNav.css';

interface NavItem {
  label: string;
  path: string;
  icon?: React.ReactNode;
}

// Deduplicates navigation items by path to prevent duplicates
const dedupeByPath = (items: NavItem[]): NavItem[] =>
  items.filter((item, index, allItems) => index === allItems.findIndex((candidate) => candidate.path === item.path));

// Normalizes user role to uppercase string
const normalizeRole = (value: unknown): string => {
  const role = String(value || '').toUpperCase();
  return role.startsWith('ROLE_') ? role.slice(5) : role;
};

// Side navigation component for the application
const SideNav = () => {
  const [collapsed, setCollapsed] = useState(() => {
    try {
      const stored = window.localStorage.getItem('sideNavCollapsed');
      return stored === 'true';
    } catch {
      return false;
    }
  });
  const nav = useNavigate();
  const location = useLocation();
  const user = getStoredUser();
  const role = normalizeRole(user?.role);
  const isWaiter = role === 'WAITER';
  const isKitchen = role === 'KITCHEN';
  const isManager = role === 'MANAGER';
  const isAdmin = role === 'ADMIN';
  const isCustomerOnly = !isWaiter && !isKitchen && !isManager && !isAdmin;

  // Customer navigation items
  const customerItems: NavItem[] = [
    { label: 'Menu', path: '/customer', icon: <Egg size={20} /> },
    { label: 'My Orders', path: '/customer/orders', icon: <Receipt size={20} /> },
    { label: 'Payment', path: '/customer/payment', icon: <CreditCard size={20} /> },
  ];

  // Waiter navigation items
  const waiterItems: NavItem[] = [
    { label: 'Menu Management', path: '/waiter', icon: <ClipboardCheck size={20} /> },
    { label: 'Waiter Orders', path: '/orders', icon: <ListTask size={20} /> },
    { label: 'Table Management', path: '/tables', icon: <Grid3x3Gap size={20} /> },
    { label: 'Notification History', path: '/notifications', icon: <Bell size={20} /> },
    { label: 'Menu', path: '/customer', icon: <Egg size={20} /> },
    { label: 'Payment', path: '/customer/payment', icon: <CreditCard size={20} /> },
  ];

  // Kitchen navigation items
  const kitchenItems: NavItem[] = [
    { label: 'Kitchen Orders', path: '/kitchen', icon: <Check2Square size={20} /> },
  ];

  // Manager navigation items
  const managerItems: NavItem[] = [
    { label: 'Manager Dashboard', path: '/manager/dashboard', icon: <Speedometer2 size={20} /> },
    { label: 'Table Management', path: '/tables', icon: <Grid3x3Gap size={20} /> },
    { label: 'Notification History', path: '/notifications', icon: <Bell size={20} /> },
    { label: 'Menu', path: '/customer', icon: <Egg size={20} /> },
    { label: 'Payment', path: '/customer/payment', icon: <CreditCard size={20} /> },
  ];

  // Admin navigation items
  const adminItems: NavItem[] = [
    ...waiterItems,
    ...kitchenItems,
    ...managerItems,
    ...customerItems,
  ];

  // Determine which navigation items to display based on user role
  const items = dedupeByPath(isAdmin
    ? adminItems
    : isWaiter
      ? waiterItems
      : isKitchen
        ? kitchenItems
        : isManager
          ? managerItems
          : customerItems);

  // Checks if a navigation item is active
  const isActive = (itemPath: string): boolean => {
    if (itemPath.startsWith('/customer')) {
      return location.pathname === itemPath;
    }

    if (itemPath === '/') return location.pathname === '/';
    return location.pathname.startsWith(itemPath);
  };

  // Handles user logout
  const handleLogout = async () => {
    try {
      await logoutUser();
    } finally {
      nav('/');
    }
  };

  return (
    <nav className={`side-nav ${collapsed ? 'collapsed' : ''}`}>
      <div className="side-nav-header">
        <div className="side-nav-header-top">
          <h2 className="side-nav-logo">Oaxaca</h2>
          <button
            type="button"
            className="side-nav-toggle"
            onClick={() => {
              const next = !collapsed;
              setCollapsed(next);
              try {
                window.localStorage.setItem('sideNavCollapsed', String(next));
              } catch {
                // ignore in environments where localStorage is unavailable
              }
            }}
            aria-label={collapsed ? 'Expand side navigation' : 'Collapse side navigation'}
          >
            {collapsed ? <ChevronRight size={18} /> : <ChevronLeft size={18} />}
          </button>
        </div>
        <hr />
      </div>

      <ul className="side-nav-menu">
        {items.map((item) => (
          <li
            key={item.path}
            className={isActive(item.path) ? 'active' : ''}
            onClick={() => nav(item.path)}
          >
            <span className="side-nav-item-icon">{item.icon || '•'}</span>
            <span className="side-nav-item-label">{item.label}</span>
          </li>
        ))}
      </ul>

      <>
        <hr className="side-nav-footer-divider" />

        <ul className="side-nav-footer">
          {!isCustomerOnly && (
            <li onClick={() => nav('/profile')}>
              <span className="side-nav-item-icon"><Person size={20} /></span>
              <span className="side-nav-item-label">Profile</span>
            </li>
          )}
          <li onClick={handleLogout}>
            <span className="side-nav-item-icon"><BoxArrowRight size={20} /></span>
            <span className="side-nav-item-label">Logout</span>
          </li>
        </ul>
      </>
    </nav>
  );
};

export default SideNav;