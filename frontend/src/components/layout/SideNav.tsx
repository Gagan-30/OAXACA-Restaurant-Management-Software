import { useLocation, useNavigate } from 'react-router-dom';
import { logoutUser } from '../../services/httpAuth';
import './SideNav.css';

const SideNav = () => {
    const nav = useNavigate();
    const currentLocation = useLocation();

    const items = [
        {label: 'Menu Management', path: '/waiter'},
        {label: 'Waiter Orders', path: '/orders'},
        {label: 'Kitchen Orders', path: '/kitchen'},
        {label: 'Customers', path: '/customer'},
    ];

    const handleLogout = async () => {
     try {
       await logoutUser();
      } finally {
        nav('/login');
      }
      };


    return (<nav className="side-nav">
        <div className="side-nav-header">
            <h2>Management Menu</h2>
            <hr/>
        </div>

        <ul className="side-nav-menu">
            {items.map((it) => (<li
                key={it.path}
                className={currentLocation.pathname === it.path ? 'active' : ''}
                onClick={() => nav(it.path)}
            >
                {it.label}
            </li>))}
        </ul>

        <hr className="side-nav-footer-divider"/>

        <div className="side-nav-footer">
            <li onClick={() => nav('/profile')}>Profile</li>
            <li onClick={handleLogout}>Logout</li>
        </div>
    </nav>);
};

export default SideNav;