import { BrowserRouter as Router, Route, Routes } from 'react-router-dom';
import ProfilePage from './pages/ProfilePage';
import MainDashboardPage from './pages/MainDashboardPage';
import WaiterMenuPage from './pages/WaiterMenuPage';
import CustomerMenuPage from './pages/CustomerMenuPage';
import KitchenOrderPage from './pages/KitchenOrderPage';
import WaiterOrderPage from './pages/WaiterOrderPage';
import CustomerOrderStatusPage from './pages/CustomerOrderStatusPage';
import HomePage from './pages/HomePage';

function App() {
  return (
    <Router>
      <Routes>
        {/* Home Page */}
        <Route path="/" element={<HomePage/>} />

        {/* Auth */}
        <Route path="/login" element={<MainDashboardPage />} />

        {/* Waiter */}
        <Route path="/waiter" element={<WaiterMenuPage />} />
        <Route path="/orders" element={<WaiterOrderPage />} />

        {/* Kitchen */}
        <Route path="/kitchen" element={<KitchenOrderPage />} />

        {/* Profile */}
        <Route path="/profile" element={<ProfilePage />} />

        {/* Customer */}
        <Route path="/customer" element={<CustomerMenuPage />} />
        <Route path="/customer/orders" element={<CustomerOrderStatusPage />} />
      </Routes>
    </Router>
  );
}

export default App;