import SideNav from "../components/layout/SideNav";
import MenuList from "../components/menu/MenuList";
import "./WaiterMenuPage.css";

const WaiterMenuPage = () => {
    return (
        <div className="waiter-menu-page">
            <SideNav />
            <main className="menu-main-content">
                <h1>Menu Management</h1>
                <MenuList />
            </main>
        </div>
    );
};

export default WaiterMenuPage;