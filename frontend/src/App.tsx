import { BrowserRouter as Router, Navigate, Route, Routes } from 'react-router-dom';
import ProfilePage from './pages/ProfilePage';
import LoginPage from './pages/LoginPage';
import WaiterMenuPage from './pages/WaiterMenuPage';
import CustomerMenuPage from './pages/CustomerMenuPage';
import KitchenOrderPage from './pages/KitchenOrderPage';
import WaiterOrderPage from './pages/WaiterOrderPage';
import CustomerOrderStatusPage from './pages/CustomerOrderStatusPage';
import HomePage from './pages/HomePage';
import TableManagementPage from './pages/TableManagementPage';
import { getStoredUser } from './services/httpAuth';
import NotificationPage from './pages/NotificationPage';

const normalizeRole = (value: unknown): string => {
  const role = String(value || '').toUpperCase();
  return role.startsWith('ROLE_') ? role.slice(5) : role;
};

function App() {
  const role = normalizeRole(getStoredUser()?.role);
  const isWaiter = role === 'WAITER';

  return (
    <Router>
      <Routes>
        {/* Home Page */}
        <Route path="/" element={<HomePage/>} />

        {/* Auth */}
        <Route path="/login" element={<LoginPage />} />

        {/* Waiter */}
        <Route path="/waiter" element={<WaiterMenuPage />} />
        <Route path="/orders" element={<WaiterOrderPage />} />
        <Route path="/tables" element={<TableManagementPage />} />
        <Route path="/notifications" element={<NotificationPage />} />

        {/* Kitchen */}
        <Route
          path="/kitchen"
          element={isWaiter ? <Navigate to="/orders" replace /> : <KitchenOrderPage />}
        />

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