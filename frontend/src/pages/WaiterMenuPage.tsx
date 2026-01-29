import SideNav from "../components/layout/SideNav";
import MenuList from "../components/menu/MenuList";
import Header from "../components/layout/Header";

import "./WaiterMenuPage.css";

const WaiterMenuPage = () => {
    return (
        <div className="waiter-menu-page">
            <SideNav />
            <main className="menu-main-content">
                <Header title={"Menu Management"} subtitle={"Manage menu"}/>
                <MenuList />
            </main>
        </div>
    );
};

export default WaiterMenuPage;