import "./SideNav.css";

const SideNav = () => {
    return (
        <nav className="side-nav">
            <h2>Waiter Panel</h2>
            <ul>
                <li className="active">Menu Management</li>
                <li>Orders</li>
                <li>Profile</li>
            </ul>
        </nav>
    );
};

export default SideNav;