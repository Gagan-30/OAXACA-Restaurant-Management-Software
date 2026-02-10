import {BrowserRouter as Router, Route, Routes} from 'react-router-dom';
import WaiterMenuPage from './pages/WaiterMenuPage'
import CustomerMenuPage from './pages/CustomerMenuPage'
import KitchenMenuPage from "./pages/KitchenMenuPage";


function App() {
    return (
        <Router>
            <Routes>
                <Route path="/" element={<WaiterMenuPage/>}/>
                <Route path="/customer" element={<CustomerMenuPage/>}/>
                <Route path="/kitchen" element={<KitchenMenuPage/>}/>
            </Routes>
        </Router>
    );
}

export default App
