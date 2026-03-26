import { useEffect, useState } from "react";
import "./OrderStatusList.css";
import type { KitchenOrder } from "../../../types/Order";
import { getWaiterOrders } from "../../../services/orderService";

const OrderStatusList = () => {
  const [orders, setOrders] = useState<KitchenOrder[]>([]);
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    loadOrders();
    const interval = setInterval(loadOrders, 5000);
    return () => clearInterval(interval);
  }, []);

  const loadOrders = async () => {
    setLoading(false);
    try {
      const data = await getWaiterOrders();
      setOrders(data);
    } catch (error) {
      console.error("Failed to load orders:", error);
    } finally {
      setLoading(false);
    }
  };

  const getStatusClass = (status: string) => {
    const normalized = status.toLowerCase().replace(/\s+/g, '-');
    return `status-${normalized}`;
  };

  return (
    <div className="orders-monitor-container">
        {loading && orders.length === 0 ? (
          <p className="text-center p-5">Loading orders...</p>
        ) : orders.length === 0 ? (
            <div className="text-center p-5 bg-light rounded-4 border">
                <p className="text-muted mb-0">No active orders being monitored.</p>
            </div>
        ) : (
          <div className="d-flex flex-column gap-3">
            {orders.map((order) => (
              <div key={order.id} className="order-monitor-item">
                <div className="order-table-name">
                  Table {order.table}
                </div>

                <div className={`order-status-tag ${getStatusClass(order.status)}`}>
                  {order.status}
                </div>

                <div className="order-time-ago">
                  🕒 {order.orderedMinutesAgo} mins ago
                </div>
              </div>
            ))}
          </div>
        )}
    </div>
  );
};

export default OrderStatusList;