import { useLocation, useNavigate } from 'react-router-dom';
import { logoutUser } from '../../services/httpAuth';
import './SideNav.css';

interface NavItem {
  label: string;
  path: string;
}

const SideNav = () => {
  const nav = useNavigate();
  const location = useLocation();

  const items: NavItem[] = [
    { label: 'Menu Management', path: '/waiter' },
    { label: 'Waiter Orders', path: '/orders' },
    { label: 'Kitchen Orders', path: '/kitchen' },
    { label: 'Customers', path: '/customer' },
    { label: 'My Orders', path: '/customer/orders' },
  ];

  const isActive = (itemPath: string): boolean => {
    if (itemPath === '/') return location.pathname === '/';
    return location.pathname.startsWith(itemPath);
  };

  const handleLogout = async () => {
    try {
      await logoutUser();
    } finally {
      nav('/login');
    }
  };

  return (
    <nav className="side-nav">
      <div className="side-nav-header">
        <h2>Management Menu</h2>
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

      <hr className="side-nav-footer-divider" />

      <ul className="side-nav-footer">
        <li onClick={() => nav('/profile')}>Profile</li>
        <li onClick={handleLogout}>Logout</li>
      </ul>
    </nav>
  );
};

export default SideNav;