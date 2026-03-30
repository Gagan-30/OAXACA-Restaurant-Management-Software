import { useEffect, useMemo, useState } from 'react';
import { Button, Card, Form, Spinner, Table } from 'react-bootstrap';
import { useNavigate } from 'react-router-dom';
import Header from '../../components/layout/Header';
import SideNav from '../../components/layout/SideNav';
import { getCustomerTableNumber, getTableBill, setCustomerTableNumber, requestTablePayment, type BillResponse } from '../../services/orderService';
import { getTables } from '../../services/tableService';
import { useNotification } from '../../contexts/NotificationContext';
import './CustomerPaymentPage.css';

const CustomerPaymentPage = () => {
  const navigate = useNavigate();
  const [tableNumber, setTableNumber] = useState<string>('');
  const { showToast } = useNotification();

  const handleTableNumberChange = (value: string) => {
    setTableNumber(value);
    // Persist it if it's a valid number for convenience across pages
    if (value && !isNaN(Number(value))) {
      setCustomerTableNumber(value);
    }
  };
  const [bill, setBill] = useState<BillResponse | null>(null);
  const [loadingBill, setLoadingBill] = useState(false);
  const [requestingTerminal, setRequestingTerminal] = useState(false);

  useEffect(() => {
    const initialTableNumber = getCustomerTableNumber();
    if (initialTableNumber) {
      setTableNumber(initialTableNumber);
    }
  }, []);

  // Load bill
  const loadBill = async (selectedTableId: number) => {
    try {
      setLoadingBill(true);
      const fetchedBill = await getTableBill(selectedTableId);
      setBill(fetchedBill);
      return fetchedBill;
    } catch (error) {
      console.error('Failed to fetch bill:', error);
      showToast('Error', 'Failed to fetch bill. Please try again.', 'danger');
      setBill(null);
      return null;
    } finally {
      setLoadingBill(false);
    }
  };

  // Handle fetch bill
  const handleFetchBill = async () => {
    const parsedTableNumber = Number(tableNumber);
    if (!parsedTableNumber || parsedTableNumber <= 0) {
      showToast('Error', 'Please enter a valid table number.', 'danger');
      return;
    }

    try {
      const tables = await getTables();
      const selectedTable = tables.find(table => Number(table.tableNumber) === parsedTableNumber);

      if (!selectedTable?.id) {
        showToast('Error', 'Unable to find your table. Please ask staff for help.', 'danger');
        return;
      }

      const fetchedBill = await loadBill(selectedTable.id);

      if (fetchedBill && fetchedBill.status === 'OPEN') {
        showToast('Info', 'Your order is not fully completed yet.', 'info');
        return;
      }

      // Call backend to request payment (this will trigger server-side notification)
      // A WebSocket message will arrive soon in green!
      await requestTablePayment(selectedTable.id);

    } catch (error: any) {
      console.error(error);
      showToast('Error', 'Unable to find your table or process request. Please try again.', 'danger');
    }
  };

  // Handle request pay terminal
  const handleRequestPayTerminal = async () => {
    const parsedTableNumber = Number(tableNumber);
    if (!parsedTableNumber || parsedTableNumber <= 0) {
      showToast('Error', 'No valid table number found for your session.', 'danger');
      return;
    }

    try {
      setRequestingTerminal(true);

      const tables = await getTables();
      const selectedTable = tables.find(table => Number(table.tableNumber) === parsedTableNumber);

      if (!selectedTable?.id) {
        showToast('Error', 'Unable to find your table. Please ask staff for help.', 'danger');
        return;
      }

      const fetchedBill = await loadBill(selectedTable.id);

      if (fetchedBill && fetchedBill.status === 'OPEN') {
        showToast('Info', 'Your order is not fully completed yet.', 'info');
        return;
      }

      // Request terminal also triggers a backend notification or the same payment requested one.
      await requestTablePayment(selectedTable.id);

      // We rely on the WebSocket to show the confirmation toast to the customer.
    } catch {
      showToast('Error', 'Failed to request the pay terminal. Please ask staff directly.', 'danger');
    } finally {
      setRequestingTerminal(false);
    }
  };

  // Calculate total amount
  const totalAmount = useMemo(
    () => bill?.totalAmount ?? 0,
    [bill]
  );

  // Aggregate bill items by menu item ID to handle multiple orders of the same item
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
        <Header title="Payment" subtitle="View your bill and request payment" showCallWaiter />

        <Card className="payment-card mb-4">
          <Card.Body>
            <Form className="payment-form" onSubmit={(event) => event.preventDefault()}>
              <Form.Group className="mb-3">
                <Form.Label className="fw-bold">Table Number</Form.Label>
                <Form.Control
                  type="text"
                  placeholder="Enter your table number (e.g. 5)"
                  value={tableNumber}
                  onChange={(e) => handleTableNumberChange(e.target.value)}
                />
              </Form.Group>
              <div className="d-flex gap-2">
                <Button variant="primary" onClick={handleFetchBill} disabled={loadingBill || requestingTerminal || !tableNumber}>
                  {loadingBill ? 'Loading...' : 'Request Bill'}
                </Button>
                <Button variant="outline-primary" onClick={handleRequestPayTerminal} disabled={loadingBill || requestingTerminal || !tableNumber}>
                  {requestingTerminal ? 'Requesting...' : 'Request for Pay Terminal'}
                </Button>
              </div>
            </Form>
          </Card.Body>
        </Card>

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
                disabled={!bill || totalAmount <= 0}
                onClick={() => navigate('/customer/checkout', {
                  state: {
                    tableNumber,
                    tableId: bill?.tableId,
                  },
                })}
              >
                Proceed to Checkout
              </Button>
            </div>
          </Card.Body>
        </Card>
      </main>
    </div>
  );
};

export default CustomerPaymentPage;
