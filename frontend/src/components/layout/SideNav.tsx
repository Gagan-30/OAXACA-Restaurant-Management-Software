import {Link} from "react-router-dom";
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
            <li className="active">
                <Link to={"/"}>Menu Management</Link>
            </li>
            <li>
                <Link to={"/orders"}>Orders</Link>
            </li>
            <li>
                <Link to={"/tables"}>Tables</Link>
            </li>
            <li>
                <Link to={"/customer"}>Customers</Link>
            </li>
        </ul>

        {/* Divider above footer */}
        <hr className="side-nav-footer-divider"/>

        {/* Footer */}
        <div className="side-nav-footer">
            <li>
                <Link to={"/profile"}>Profile</Link>
            </li>
        </div>
    </nav>);
};

export default SideNav;