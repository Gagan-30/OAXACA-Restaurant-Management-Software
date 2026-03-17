import { useEffect, useMemo, useState } from 'react';
import { Alert, Button, Card, Form, Spinner, Table } from 'react-bootstrap';
import Header from '../../components/layout/Header';
import SideNav from '../../components/layout/SideNav';
import { getCustomerTableNumber, getTableBill, requestTablePayment, type BillResponse } from '../../services/orderService';
import { getTables } from '../../services/tableService';
import './CustomerPaymentPage.css';

const CustomerPaymentPage = () => {
  const [tableId, setTableId] = useState('');
  const [tableNumber, setTableNumber] = useState<string>('');
  const [bill, setBill] = useState<BillResponse | null>(null);
  const [loadingBill, setLoadingBill] = useState(false);
  const [requestingBill, setRequestingBill] = useState(false);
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
      setErrorMessage('Failed to fetch bill. Please check your table ID and try again.');
      setBill(null);
    } finally {
      setLoadingBill(false);
    }
  };

  const resolveTableDetails = async (selectedTableId: number) => {
    try {
      const tables = await getTables();
      const selectedTable = tables.find(table => table.id === selectedTableId);
      if (selectedTable) {
        setTableNumber(String(selectedTable.tableNumber));
      } else {
        setTableNumber('');
      }
    } catch {
      setTableNumber('');
    }
  };

  const handleFetchBill = async () => {
    const parsedTableId = Number(tableId);
    if (!parsedTableId || parsedTableId <= 0) {
      setErrorMessage('Please enter a valid table ID.');
      return;
    }

    await Promise.all([
      loadBill(parsedTableId),
      resolveTableDetails(parsedTableId),
    ]);
  };

  const handleRequestBill = async () => {
    const parsedTableId = Number(tableId);
    if (!parsedTableId || parsedTableId <= 0) {
      setErrorMessage('Please enter a valid table ID.');
      return;
    }

    try {
      setRequestingBill(true);
      setErrorMessage(null);
      const response = await requestTablePayment(parsedTableId);
      setSuccessMessage(response?.message || `Bill requested for table ${parsedTableId}. Waiter has been notified.`);
      await loadBill(parsedTableId);
    } catch (error) {
      console.error('Failed to request bill:', error);
      setErrorMessage('Failed to request bill. Please try again.');
    } finally {
      setRequestingBill(false);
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

  return (
    <div className="customer-payment-page">
      <SideNav />

      <main className="customer-payment-content">
        <Header title="Payment" subtitle="View your bill and request payment" />

        <Card className="payment-card mb-4">
          <Card.Body>
            <Form className="payment-form" onSubmit={(event) => event.preventDefault()}>
              <Form.Group controlId="tableIdInput">
                <Form.Label>Table ID</Form.Label>
                <Form.Control
                  type="number"
                  min={1}
                  value={tableId}
                  onChange={(event) => setTableId(event.target.value)}
                />
              </Form.Group>

              <Button variant="primary" onClick={handleFetchBill} disabled={loadingBill}>
                {loadingBill ? 'Loading...' : 'Fetch Current Bill'}
              </Button>

              <Button variant="success" onClick={handleRequestBill} disabled={requestingBill}>
                {requestingBill ? 'Requesting...' : 'Request Bill'}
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
              <Button variant="outline-success" disabled>
                Payment
              </Button>
            </div>
          </Card.Body>
        </Card>
      </main>
    </div>
  );
};

export default CustomerPaymentPage;
