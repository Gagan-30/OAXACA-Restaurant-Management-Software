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
import React from 'react';

const normalizeRole = (value: unknown): string => {
  const role = String(value || '').toUpperCase();
  return role.startsWith('ROLE_') ? role.slice(5) : role;
};

interface ProtectedRouteProps {
  children: React.ReactNode;
  allowedRoles: string[];
}

const ProtectedRoute = ({ children, allowedRoles }: ProtectedRouteProps) => {
  const user = getStoredUser();
  const role = normalizeRole(user?.role);

  if (!user) {
    return <Navigate to="/login" replace />;
  }

  if (allowedRoles.length > 0 && !allowedRoles.includes(role)) {
    // If they have a role but not the right one, send to their "home"
    if (role === 'WAITER') return <Navigate to="/orders" replace />;
    if (role === 'KITCHEN') return <Navigate to="/kitchen" replace />;
    if (role === 'MANAGER') return <Navigate to="/manager/dashboard" replace />;
    return <Navigate to="/" replace />;
  }

  return <>{children}</>;
};

function App() {
  return (
    <Router>
      <Routes>
        {/* Home Page */}
        <Route path="/" element={<HomePage/>} />

        {/* Auth */}
        <Route path="/login" element={<LoginPage />} />

        {/* Waiter */}
        <Route 
          path="/waiter" 
          element={<ProtectedRoute allowedRoles={['WAITER', 'ADMIN']}><WaiterMenuPage /></ProtectedRoute>} 
        />
        <Route 
          path="/orders" 
          element={<ProtectedRoute allowedRoles={['WAITER', 'ADMIN']}><WaiterOrderPage /></ProtectedRoute>} 
        />
        <Route 
          path="/tables" 
          element={<ProtectedRoute allowedRoles={['WAITER', 'MANAGER', 'ADMIN']}><TableManagementPage /></ProtectedRoute>} 
        />
        <Route 
          path="/notifications" 
          element={<ProtectedRoute allowedRoles={['WAITER', 'MANAGER', 'ADMIN']}><NotificationPage /></ProtectedRoute>} 
        />

        {/* Kitchen */}
        <Route
          path="/kitchen"
          element={<ProtectedRoute allowedRoles={['KITCHEN', 'ADMIN']}><KitchenOrderPage /></ProtectedRoute>}
        />

        {/* Profile */}
        <Route 
          path="/profile" 
          element={<ProtectedRoute allowedRoles={['WAITER', 'KITCHEN', 'MANAGER', 'ADMIN']}><ProfilePage /></ProtectedRoute>} 
        />

        {/* Manager */}
        <Route 
          path="/manager/dashboard" 
          element={<ProtectedRoute allowedRoles={['MANAGER', 'ADMIN']}><ManagerDashboardPage /></ProtectedRoute>} 
        />


        {/* Customer */}
        <Route path="/customer" element={<CustomerMenuPage />} />
        <Route path="/customer/orders" element={<CustomerOrderStatusPage />} />
        <Route path="/customer/payment" element={<CustomerPaymentPage />} />
        <Route path="/customer/checkout" element={<CustomerCheckoutPage />} />
        <Route path="/customer/payment/success" element={<CustomerPaymentSuccessPage />} />
        
        {/* Fallback */}
        <Route path="*" element={<Navigate to="/" replace />} />
      </Routes>
    </Router>
  );
}

export default App;