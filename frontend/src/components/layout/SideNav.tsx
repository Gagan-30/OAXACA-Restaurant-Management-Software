import {useNavigate} from 'react-router-dom';
import './SideNav.css';

const SideNav = () => {
    const nav = useNavigate();

    const items = [
        {label: 'Menu Management', path: '/waiter'},
        {label: 'Waiter Orders', path: '/orders'},
        {label: 'Kitchen Orders', path: '/kitchen'},
        {label: 'Customers', path: '/customer'},
        {label: 'Profile', path: '/'},];


    return (<nav className="side-nav">
        <div className="side-nav-header">
            <h2>Management Menu</h2>
            <hr/>
        </div>

        <ul className="side-nav-menu">
            {items.map((it) => (<li
                key={it.path}
                className={location.pathname === it.path ? 'active' : ''}
                onClick={() => nav(it.path)}
            >
                {it.label}
            </li>))}
        </ul>

        <hr className="side-nav-footer-divider"/>

        <div className="side-nav-footer">
            <li onClick={() => nav('/profile')}>Profile</li>
        </div>
    </nav>);
};

export default SideNav;