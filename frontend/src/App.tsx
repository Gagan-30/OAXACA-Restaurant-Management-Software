import {BrowserRouter as Router, Route, Routes} from 'react-router-dom';
import WaiterMenuPage from './pages/WaiterMenuPage'
import CustomerMenuPage from './pages/CustomerMenuPage'
import KitchenOrderPage from "./pages/KitchenOrderPage";
import WaiterOrderPage from "./pages/WaiterOrderPage";
import MainDashboardPage from './pages/MainDashboardPage';



function App() {
    return (
        <Router>
            <Routes>
                <Route path="/" element={<MainDashboardPage/>}/>
                <Route path="/login" element={<MainDashboardPage/>}/>
                <Route path="/customer" element={<CustomerMenuPage/>}/>
                <Route path="/kitchen" element={<KitchenOrderPage/>}/>
                <Route path="/orders" element={<WaiterOrderPage/>}/>
                <Route path="/waiter" element={<WaiterMenuPage/>}/>
            </Routes>
        </Router>
    );
}

export default App
