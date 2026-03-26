import { BrowserRouter as Router, Navigate, Route, Routes } from 'react-router-dom';
import ProfilePage from './pages/staff/ProfilePage';
import LoginPage from './pages/auth/LoginPage';
import WaiterMenuPage from './pages/staff/waiter/WaiterMenuPage';
import CustomerMenuPage from './pages/customer/CustomerMenuPage';
import KitchenOrderPage from './pages/staff/kitchen/KitchenOrderPage';
import WaiterOrderPage from './pages/staff/waiter/WaiterOrderPage';
import CustomerOrderStatusPage from './pages/customer/CustomerOrderStatusPage';
import HomePage from './pages/customer/HomePage';
import CustomerPaymentPage from './pages/customer/CustomerPaymentPage';
import CustomerCheckoutPage from './pages/customer/CustomerCheckoutPage';
import ManagerDashboardPage from './pages/staff/manager/ManagerDashboardPage';
import TableManagementPage from './pages/staff/tables/TableManagementPage';
import { getStoredUser } from './services/httpAuth';
import NotificationPage from './pages/staff/notifications/NotificationPage';
import CustomerPaymentSuccessPage from './pages/customer/CustomerPaymentSuccessPage';
import AdminDashboardPage from './pages/staff/admin/AdminDashboardPage';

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
        <Route path="/manager/dashboard" element={<AdminDashboardPage />} />

        {/* Kitchen */}
        <Route
          path="/kitchen"
          element={isWaiter ? <Navigate to="/orders" replace /> : <KitchenOrderPage />}
        />

        {/* Profile */}
        <Route path="/profile" element={<ProfilePage />} />

        {/* Manager */}
        <Route path="/manager/dashboard" element={<ManagerDashboardPage />} />


        {/* Customer */}
        <Route path="/customer" element={<CustomerMenuPage />} />
        <Route path="/customer/orders" element={<CustomerOrderStatusPage />} />
        <Route path="/customer/payment" element={<CustomerPaymentPage />} />
        <Route path="/customer/checkout" element={<CustomerCheckoutPage />} />
        <Route path="/customer/payment/success" element={<CustomerPaymentSuccessPage />} />
      </Routes>
    </Router>
  );
}

export default App;