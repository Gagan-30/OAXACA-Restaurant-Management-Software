import Header from '../components/layout/Header';
import './KitchenMenuPage.css';
import SideNav from "../components/layout/SideNav.tsx";

const KitchenMenuPage = () => {
    return (<div className="kitchen-menu-page">
        <SideNav/>

        <main className="kitchen-menu-content">
            <Header
                title="Kitchen Menu"
                subtitle="Please inform staff of any allergies"
            />
        </main>
    </div>);
};

export default KitchenMenuPage;