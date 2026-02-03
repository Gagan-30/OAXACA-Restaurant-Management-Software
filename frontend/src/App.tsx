import {BrowserRouter as Router, Route, Routes} from 'react-router-dom';
import WaiterMenuPage from './pages/WaiterMenuPage'
import CustomerMenuPage from './pages/CustomerMenuPage'


function App() {
    return (
        <Router>
            <Routes>
                <Route path="/" element={<WaiterMenuPage/>}/>
                <Route path="/customer" element={<CustomerMenuPage/>}/>
            </Routes>
        </Router>
    );
}

export default App
