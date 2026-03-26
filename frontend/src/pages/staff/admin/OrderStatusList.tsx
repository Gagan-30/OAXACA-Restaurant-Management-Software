import { useEffect, useState } from "react";
import { Card, Spinner } from "react-bootstrap";
import type { KitchenOrder } from "../../../types/Order";
import { getWaiterOrders } from "../../../services/orderService";

const OrderStatusList = () => {
  const [orders, setOrders] = useState<KitchenOrder[]>([]);
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    loadOrders();
  }, []);

  const loadOrders = async () => {
    setLoading(true);
    try {
      const data = await getWaiterOrders();
      setOrders(data);
    } catch (error) {
      console.error("Failed to load orders:", error);
    } finally {
      setLoading(false);
    }
  };

  return (
    <Card className="border-0 shadow-sm mt-4">
      <Card.Body>
        <h5 className="mb-3">Order Monitoring</h5>

        {loading ? (
          <div className="d-flex justify-content-center py-4">
            <Spinner animation="border" variant="primary" />
          </div>
        ) : orders.length === 0 ? (
          <p className="text-muted mb-0">No active orders</p>
        ) : (
          <div>
            {orders.map((order) => (
              <div
                key={order.id}
                className="d-flex justify-content-between align-items-center border-bottom py-3"
              >
                <div>
                  <div className="fw-bold">{order.table}</div>
                </div>

                <div>{order.status}</div>

                <div className="text-muted">
                  {order.orderedMinutesAgo} mins ago
                </div>
              </div>
            ))}
          </div>
        )}
      </Card.Body>
    </Card>
  );
};

export default OrderStatusList;