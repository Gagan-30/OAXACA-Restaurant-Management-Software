import { useMemo, useState } from 'react';
import { Alert, Button, Card, Form, Table } from 'react-bootstrap';
import Header from '../../components/layout/Header';
import SideNav from '../../components/layout/SideNav';
import './CustomerPaymentPage.css';

type BasicBillItem = {
  id: number;
  name: string;
  quantity: number;
  unitPrice: number;
};

const mockItems: BasicBillItem[] = [
  { id: 1, name: 'Margherita Pizza', quantity: 1, unitPrice: 11.5 },
  { id: 2, name: 'Lemonade', quantity: 2, unitPrice: 3.0 },
  { id: 3, name: 'Chocolate Brownie', quantity: 1, unitPrice: 5.5 },
];

const CustomerPaymentPage = () => {
  const [tableId, setTableId] = useState('4');
  const [billRequested, setBillRequested] = useState(false);

  const totalAmount = useMemo(
    () => mockItems.reduce((sum, item) => sum + item.quantity * item.unitPrice, 0),
    []
  );

  return (
    <div className="customer-payment-page">
      <SideNav />

      <main className="customer-payment-content">
        <Header title="Payment" subtitle="Basic payment page (local demo)" />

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

              <Button variant="success" onClick={() => setBillRequested(true)}>
                Request Bill / Pay
              </Button>
            </Form>
          </Card.Body>
        </Card>

        {billRequested && (
          <Alert variant="success" className="mb-4">
            Request sent for table {tableId || '-'}.
          </Alert>
        )}

        <Card className="payment-card">
          <Card.Body>
            <div className="bill-header">
              <h5 className="mb-0">Bill Summary</h5>
              <span className="text-muted">Status: OPEN</span>
            </div>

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
                {mockItems.map((item) => (
                  <tr key={item.id}>
                    <td>{item.name}</td>
                    <td>{item.quantity}</td>
                    <td>{item.unitPrice.toFixed(2)}</td>
                    <td>{(item.quantity * item.unitPrice).toFixed(2)}</td>
                  </tr>
                ))}
              </tbody>
            </Table>

            <div className="bill-total">Total: £{totalAmount.toFixed(2)}</div>
          </Card.Body>
        </Card>
      </main>
    </div>
  );
};

export default CustomerPaymentPage;
