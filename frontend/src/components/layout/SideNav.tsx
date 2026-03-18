import { useLocation, useNavigate } from 'react-router-dom';
import { getStoredUser, logoutUser } from '../../services/httpAuth';
import './SideNav.css';

interface NavItem {
  label: string;
  path: string;
}

const dedupeByPath = (items: NavItem[]): NavItem[] =>
  items.filter((item, index, allItems) => index === allItems.findIndex((candidate) => candidate.path === item.path));

const normalizeRole = (value: unknown): string => {
  const role = String(value || '').toUpperCase();
  return role.startsWith('ROLE_') ? role.slice(5) : role;
};

const SideNav = () => {
  const nav = useNavigate();
  const location = useLocation();
  const user = getStoredUser();
  const role = normalizeRole(user?.role);
  const isWaiter = role === 'WAITER';
  const isKitchen = role === 'KITCHEN';
  const isManager = role === 'MANAGER';
  const isAdmin = role === 'ADMIN';
  const isCustomerOnly = !isWaiter && !isKitchen && !isManager && !isAdmin;

  const customerItems: NavItem[] = [
    { label: 'Customers', path: '/customer' },
    { label: 'My Orders', path: '/customer/orders' },
    { label: 'Payment', path: '/customer/payment' },
  ];

  const waiterItems: NavItem[] = [
    { label: 'Menu Management', path: '/waiter' },
    { label: 'Waiter Orders', path: '/orders' },
    { label: 'Table Management', path: '/tables' },
    { label: 'Notification History', path: '/notifications' },
    ...customerItems,
  ];

  const kitchenItems: NavItem[] = [
    { label: 'Kitchen Orders', path: '/kitchen' },
  ];

  const managerItems: NavItem[] = [
    { label: 'Menu Management', path: '/waiter' },
    { label: 'Table Management', path: '/tables' },
    { label: 'Notification History', path: '/notifications' },
    ...customerItems,
  ];

  const adminItems: NavItem[] = [
    ...waiterItems,
    ...kitchenItems,
    ...managerItems,
  ];

  const items = dedupeByPath(isAdmin
    ? adminItems
    : isWaiter
      ? waiterItems
      : isKitchen
        ? kitchenItems
        : isManager
          ? managerItems
        : customerItems);

  const isActive = (itemPath: string): boolean => {
    if (itemPath.startsWith('/customer')) {
      return location.pathname === itemPath;
    }

    if (itemPath === '/') return location.pathname === '/';
    return location.pathname.startsWith(itemPath);
  };

  const handleLogout = async () => {
    try {
      await logoutUser();
    } finally {
      nav('/');
    }
  };

  return (
    <nav className="side-nav">
      <div className="side-nav-header">
        <h2>{isCustomerOnly ? 'Customer Menu' : 'Management Menu'}</h2>
        <hr />
      </div>

      <ul className="side-nav-menu">
        {items.map((item) => (
          <li
            key={item.path}
            className={isActive(item.path) ? 'active' : ''}
            onClick={() => nav(item.path)}
          >
            {item.label}
          </li>
        ))}
      </ul>

      <>
        <hr className="side-nav-footer-divider" />

        <ul className="side-nav-footer">
          {!isCustomerOnly && <li onClick={() => nav('/profile')}>Profile</li>}
          <li onClick={handleLogout}>Logout</li>
        </ul>
      </>
    </nav>
  );
};

export default SideNav;