import { useEffect, useMemo, useState } from 'react';
import { Alert, Button, Card, Form, Spinner, Table } from 'react-bootstrap';
import Header from '../../components/layout/Header';
import SideNav from '../../components/layout/SideNav';
import { getCustomerTableNumber, getTableBill, type BillResponse } from '../../services/orderService';
import { getTables } from '../../services/tableService';
import { stripeConfig } from '../../config/stripeConfig';
import './CustomerPaymentPage.css';

const CustomerPaymentPage = () => {
  const [tableNumber, setTableNumber] = useState<string>('');
  const [bill, setBill] = useState<BillResponse | null>(null);
  const [loadingBill, setLoadingBill] = useState(false);
  const [redirectingToStripe, setRedirectingToStripe] = useState(false);
  const [successMessage, setSuccessMessage] = useState<string | null>(null);
  const [errorMessage, setErrorMessage] = useState<string | null>(null);

  useEffect(() => {
    const initialTableNumber = getCustomerTableNumber();
    if (initialTableNumber) {
      setTableNumber(initialTableNumber);
    }
  }, []);

  const loadBill = async (selectedTableId: number) => {
    try {
      setLoadingBill(true);
      setErrorMessage(null);
      setSuccessMessage(null);
      const fetchedBill = await getTableBill(selectedTableId);
      setBill(fetchedBill);
    } catch (error) {
      console.error('Failed to fetch bill:', error);
      setErrorMessage('Failed to fetch bill. Please try again.');
      setBill(null);
    } finally {
      setLoadingBill(false);
    }
  };

  const handleFetchBill = async () => {
    const parsedTableNumber = Number(tableNumber);
    if (!parsedTableNumber || parsedTableNumber <= 0) {
      setErrorMessage('No valid table number found for your session. Please place an order first.');
      return;
    }

    try {
      setErrorMessage(null);
      const tables = await getTables();
      const selectedTable = tables.find(table => Number(table.tableNumber) === parsedTableNumber);

      if (!selectedTable?.id) {
        setErrorMessage('Unable to find your table. Please ask staff for help.');
        return;
      }

      await loadBill(selectedTable.id);
    } catch {
      setErrorMessage('Unable to find your table. Please try again.');
    }
  };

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

  const handlePayment = () => {
    if (!bill || totalAmount <= 0) {
      setErrorMessage('No payable bill found. Please request your bill first.');
      return;
    }

    if (!stripeConfig.checkoutUrl) {
      setErrorMessage('Stripe checkout is not configured. Please contact staff.');
      return;
    }

    try {
      setErrorMessage(null);
      setRedirectingToStripe(true);
      const checkoutUrl = new URL(stripeConfig.checkoutUrl);
      checkoutUrl.searchParams.set('tableNumber', tableNumber || '');
      checkoutUrl.searchParams.set('tableId', String(bill.tableId));
      checkoutUrl.searchParams.set('amount', totalAmount.toFixed(2));
      window.location.assign(checkoutUrl.toString());
    } catch {
      setRedirectingToStripe(false);
      setErrorMessage('Invalid Stripe checkout URL configuration.');
    }
  };

  return (
    <div className="customer-payment-page">
      <SideNav />

      <main className="customer-payment-content">
        <Header title="Payment" subtitle="View your bill and request payment" />

        <Card className="payment-card mb-4">
          <Card.Body>
            <Form className="payment-form" onSubmit={(event) => event.preventDefault()}>
              <Button variant="primary" onClick={handleFetchBill} disabled={loadingBill}>
                {loadingBill ? 'Loading...' : 'Request Bill'}
              </Button>
            </Form>
          </Card.Body>
        </Card>

        {successMessage && <Alert variant="success" className="mb-4">{successMessage}</Alert>}
        {errorMessage && <Alert variant="danger" className="mb-4">{errorMessage}</Alert>}

        <Card className="payment-card">
          <Card.Body>
            <div className="bill-header">
              <h5 className="mb-0">Bill Summary</h5>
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

            <div className="mt-3">
              <Button
                variant="outline-success"
                onClick={handlePayment}
                disabled={loadingBill || redirectingToStripe || !bill || totalAmount <= 0}
              >
                {redirectingToStripe ? 'Redirecting...' : 'Payment'}
              </Button>
            </div>
          </Card.Body>
        </Card>
      </main>
    </div>
  );
};

export default CustomerPaymentPage;
