import { useEffect, useMemo, useState } from 'react';
import { Alert, Button, Card, Form, Spinner, Table } from 'react-bootstrap';
import { useLocation, useNavigate } from 'react-router-dom';
import { CardElement, Elements, useElements, useStripe } from '@stripe/react-stripe-js';
import { loadStripe } from '@stripe/stripe-js';
import Header from '../../components/layout/Header';
import SideNav from '../../components/layout/SideNav';
import {
  confirmOrderPayment,
  createOrderPayment,
  getCustomerOrders,
  getCustomerTableNumber,
  getTableBill,
  type BillResponse,
} from '../../services/orderService';
import { getTables } from '../../services/tableService';
import { stripeConfig } from '../../config/stripeConfig';
import './CustomerPaymentPage.css';

const stripePromise = stripeConfig.publishableKey ? loadStripe(stripeConfig.publishableKey) : null;

type CheckoutLocationState = {
  tableNumber?: string;
  tableId?: number;
};

type StripePaymentFormProps = {
  tableNumber: string;
  totalAmount: number;
  onSuccess: (message: string) => void;
  onError: (message: string) => void;
  onPaymentCompleted: () => Promise<void>;
  onPaymentSucceeded: () => void;
};

const StripePaymentForm = ({
  tableNumber,
  totalAmount,
  onSuccess,
  onError,
  onPaymentCompleted,
  onPaymentSucceeded,
}: StripePaymentFormProps) => {
  const stripe = useStripe();
  const elements = useElements();
  const [processingPayment, setProcessingPayment] = useState(false);

  // Handle card payment
  const handleCardPayment = async () => {
    if (!stripe || !elements) {
      onError('Stripe is still loading. Please try again in a moment.');
      return;
    }

    const cardElement = elements.getElement(CardElement);
    if (!cardElement) {
      onError('Payment form is not ready. Please refresh and try again.');
      return;
    }

    try {
      setProcessingPayment(true);
      onError('');

      const customerOrders = await getCustomerOrders(tableNumber);
      const payableOrder = customerOrders.find(order => order.status !== 'COMPLETED') || customerOrders[0];

      if (!payableOrder) {
        onError('No payable order found for this table.');
        return;
      }

      const orderId = Number(payableOrder.id);
      if (!orderId) {
        onError('Invalid order selected for payment.');
        return;
      }

      const paymentIntent = await createOrderPayment(orderId, totalAmount);

      const paymentMethodResult = await stripe.createPaymentMethod({
        type: 'card',
        card: cardElement,
      });

      if (paymentMethodResult.error || !paymentMethodResult.paymentMethod?.id) {
        onError(paymentMethodResult.error?.message || 'Failed to create payment method.');
        return;
      }

      const confirmedPayment = await confirmOrderPayment(orderId, {
        paymentIntentId: paymentIntent.paymentIntentId,
        paymentMethodId: paymentMethodResult.paymentMethod.id,
      });

      if (confirmedPayment.status === 'PAID') {
        onPaymentSucceeded();
      } else {
        onSuccess('Payment is being processed. Please wait a moment and refresh bill status.');
      }

      await onPaymentCompleted();
    } catch (error) {
      console.error('Stripe payment failed:', error);
      onError('Payment failed. Please try again or ask staff for help.');
    } finally {
      setProcessingPayment(false);
    }
  };

  return (
    <div className="mt-3">
      <Form.Group className="mb-3" controlId="cardElementInput">
        <Form.Label>Card Details</Form.Label>
        <div className="form-control" style={{ paddingTop: '0.75rem', paddingBottom: '0.75rem' }}>
          <CardElement
            options={{
              hidePostalCode: true,
              style: {
                base: {
                  fontSize: '16px',
                },
              },
            }}
          />
        </div>
      </Form.Group>

      <Button
        variant="outline-success"
        onClick={handleCardPayment}
        disabled={processingPayment || totalAmount <= 0}
      >
        {processingPayment ? 'Processing Payment...' : 'Pay with Card'}
      </Button>
    </div>
  );
};

const CustomerCheckoutPage = () => {
  const navigate = useNavigate();
  const location = useLocation();
  const locationState = (location.state as CheckoutLocationState | null) ?? null;

  const [tableNumber, setTableNumber] = useState<string>(locationState?.tableNumber || '');
  const [tableId, setTableId] = useState<number | null>(locationState?.tableId ?? null);
  const [bill, setBill] = useState<BillResponse | null>(null);
  const [loadingBill, setLoadingBill] = useState(false);
  const [successMessage, setSuccessMessage] = useState<string | null>(null);
  const [errorMessage, setErrorMessage] = useState<string | null>(null);

  const resolveTableAndLoadBill = async () => {
    const resolvedTableNumber = (tableNumber || getCustomerTableNumber() || '').trim();
    if (!resolvedTableNumber) {
      setErrorMessage('No valid table number found for your session. Please place an order first.');
      return;
    }

    setTableNumber(resolvedTableNumber);

    try {
      setErrorMessage(null);
      setLoadingBill(true);

      let resolvedTableId = tableId;
      if (!resolvedTableId) {
        const tables = await getTables();
        const selectedTable = tables.find(table => Number(table.tableNumber) === Number(resolvedTableNumber));
        if (!selectedTable?.id) {
          setErrorMessage('Unable to find your table. Please ask staff for help.');
          return;
        }
        resolvedTableId = selectedTable.id;
        setTableId(selectedTable.id);
      }

      const fetchedBill = await getTableBill(resolvedTableId);
      setBill(fetchedBill);
    } catch (error) {
      console.error('Failed to load checkout bill:', error);
      setBill(null);
      setErrorMessage('Failed to load bill for checkout. Please try again.');
    } finally {
      setLoadingBill(false);
    }
  };

  useEffect(() => {
    void resolveTableAndLoadBill();
  }, []);

  const totalAmount = useMemo(
    () => bill?.totalAmount ?? 0,
    [bill]
  );

  const aggregatedBillItems = useMemo(() => {
    if (!bill?.items?.length) {
      return [];
    }

    const itemMap = new Map<number, { menuItemId: number; name: string; quantity: number; unitPrice: number; lineTotal: number }>();

    for (const item of bill.items) {
      const existing = itemMap.get(item.menuItemId);
      if (existing) {
        existing.quantity += Number(item.quantity || 0);
        existing.lineTotal += Number(item.lineTotal || 0);
      } else {
        itemMap.set(item.menuItemId, {
          menuItemId: item.menuItemId,
          name: item.name,
          quantity: Number(item.quantity || 0),
          unitPrice: Number(item.unitPrice || 0),
          lineTotal: Number(item.lineTotal || 0),
        });
      }
    }

    return Array.from(itemMap.values());
  }, [bill]);

  return (
    <div className="customer-payment-page">
      <SideNav />

      <main className="customer-payment-content">
        <Header title="Checkout" subtitle="Enter your card details to complete payment" />

        <Card className="payment-card mb-4">
          <Card.Body>
            <div className="d-flex gap-2">
              <Button variant="secondary" onClick={() => navigate('/customer/payment')}>
                Back to Bill
              </Button>
              <Button variant="primary" onClick={() => void resolveTableAndLoadBill()} disabled={loadingBill}>
                {loadingBill ? 'Refreshing...' : 'Refresh Bill'}
              </Button>
            </div>
          </Card.Body>
        </Card>

        {successMessage && <Alert variant="success" className="mb-4">{successMessage}</Alert>}
        {errorMessage && <Alert variant="danger" className="mb-4">{errorMessage}</Alert>}

        <Card className="payment-card">
          <Card.Body>
            <div className="bill-header">
              <h5 className="mb-0">Checkout Summary</h5>
              <span className="text-muted">Status: {bill?.status || 'OPEN'}</span>
            </div>

            <div className="text-muted mt-2">
              Table Number: {tableNumber || '-'}
            </div>

            {loadingBill ? (
              <div className="text-center py-4">
                <Spinner animation="border" size="sm" />
              </div>
            ) : (
              <Table responsive striped hover className="mt-3">
                <thead>
                  <tr>
                    <th>Item</th>
                    <th>Qty</th>
                    <th>Unit (£)</th>
                    <th>Line Total (£)</th>
                  </tr>
                </thead>
                <tbody>
                  {aggregatedBillItems.length ? (
                    aggregatedBillItems.map((item) => (
                      <tr key={item.menuItemId}>
                        <td>{item.name}</td>
                        <td>{item.quantity}</td>
                        <td>{Number(item.unitPrice).toFixed(2)}</td>
                        <td>{Number(item.lineTotal).toFixed(2)}</td>
                      </tr>
                    ))
                  ) : (
                    <tr>
                      <td colSpan={4} className="text-center text-muted">No bill items found.</td>
                    </tr>
                  )}
                </tbody>
              </Table>
            )}

            <div className="bill-total">Total: £{totalAmount.toFixed(2)}</div>

            {bill && totalAmount > 0 && stripePromise ? (
              <Elements stripe={stripePromise}>
                <StripePaymentForm
                  tableNumber={tableNumber}
                  totalAmount={totalAmount}
                  onSuccess={(message) => setSuccessMessage(message)}
                  onError={(message) => setErrorMessage(message || null)}
                  onPaymentCompleted={resolveTableAndLoadBill}
                  onPaymentSucceeded={() => navigate('/customer/payment/success')}
                />
              </Elements>
            ) : (
              <div className="mt-3">
                <Button variant="outline-success" disabled>
                  Pay with Card
                </Button>
              </div>
            )}

            {bill && totalAmount > 0 && !stripePromise && (
              <Alert variant="warning" className="mt-3 mb-0">
                Stripe is not configured in the frontend environment.
              </Alert>
            )}
          </Card.Body>
        </Card>
      </main>
    </div>
  );
};

export default CustomerCheckoutPage;
