import "./SideNav.css";

const SideNav = () => {
    return (<nav className="side-nav">
            {/* Heading */}
            <div className="side-nav-header">
                <h2>Waiter Panel</h2>
                <hr/>
            </div>

            {/* Page list */}
            <ul className="side-nav-menu">
                <li className="active">Menu Management</li>
                <li>Orders</li>
                <li>Tables</li>
                <li>Customer View</li>
            </ul>

            {/* Divider above footer */}
            <hr className="side-nav-footer-divider"/>

            {/* Footer */}
            <div className="side-nav-footer">
                <li>Profile</li>
            </div>
        </nav>);
};

export default SideNav;