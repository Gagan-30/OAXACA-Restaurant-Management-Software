import { Card, Button } from 'react-bootstrap';
import { CheckCircleFill } from 'react-bootstrap-icons';
import { useNavigate } from 'react-router-dom';
import Header from '../../components/layout/Header';
import SideNav from '../../components/layout/SideNav';
import { getStoredUser, logoutUser } from '../../services/httpAuth';
import './CustomerPaymentPage.css';

const CustomerPaymentSuccessPage = () => {
  const navigate = useNavigate();

  const handleReturnHome = async () => {
    const user = getStoredUser();
    const role = user?.role ? String(user.role).toUpperCase().replace('ROLE_', '') : null;

    // If it's a staff member returning home from this page, logout for security
    // Usually, customers/guests don't have roles besides GUEST/CUSTOMER or null
    const staffRoles = ['WAITER', 'KITCHEN', 'MANAGER', 'ADMIN'];
    if (role && staffRoles.includes(role)) {
      await logoutUser();
    }

    navigate('/');
  };

  return (
    <div className="customer-payment-page">
      <SideNav />
      <main className="customer-payment-content">
        <Header title="Payment Success" subtitle="Transaction Complete" />

        <Card className="payment-card text-center py-5 mt-4">
          <Card.Body>
            <CheckCircleFill color="#28a745" size={64} className="mb-4" />
            <h2 className="mb-3">Payment successful</h2>
            <p className="lead text-muted mb-5">Thank you for dining with us</p>
            <Button variant="primary" size="lg" onClick={handleReturnHome}>
              Return Home
            </Button>
          </Card.Body>
        </Card>
      </main>
    </div>
  );
};

export default CustomerPaymentSuccessPage;