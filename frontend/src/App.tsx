import {BrowserRouter as Router, Route, Routes} from 'react-router-dom';
import WaiterMenuPage from './pages/WaiterMenuPage'
import CustomerMenuPage from './pages/CustomerMenuPage'
import KitchenOrderPage from "./pages/KitchenOrderPage";
import WaiterOrderPage from "./pages/WaiterOrderPage";



function App() {
    return (
        <Router>
            <Routes>
                <Route path="/" element={<WaiterMenuPage/>}/>
                <Route path="/customer" element={<CustomerMenuPage/>}/>
                <Route path="/kitchen" element={<KitchenOrderPage/>}/>
                <Route path="/orders" element={<WaiterOrderPage/>}/>
            </Routes>
        </Router>
    );
}

export default App
