import { useEffect, useState } from "react";
import { ClipboardCheck, Clock } from "react-bootstrap-icons";
import "./OrderStatusList.css";
import type { KitchenOrder } from "../../../types/Order";
import { getWaiterOrders } from "../../../services/orderService";

const OrderStatusList = () => {
  const [orders, setOrders] = useState<KitchenOrder[]>([]);
  const [filter, setFilter] = useState<string>("ALL");
  const [expandedOrders, setExpandedOrders] = useState<Set<string>>(new Set());

  useEffect(() => {
    loadOrders();
    const interval = setInterval(loadOrders, 5000);
    return () => clearInterval(interval);
  }, []);

  // Load orders from the server
  const loadOrders = async () => {
    try {
      const data = await getWaiterOrders();
      setOrders(data);
    } catch (error) {
      console.error("Failed to load orders:", error);
    }
  };

  // Get CSS class for status tags
  const getStatusClass = (status: string) => {
    const normalized = status.toLowerCase().replace(/\s+/g, '-');
    return `status-${normalized}`;
  };

  // Toggle expand/collapse of order details
  const toggleExpand = (id: string) => {
    const newExpanded = new Set(expandedOrders);
    if (newExpanded.has(id)) newExpanded.delete(id);
    else newExpanded.add(id);
    setExpandedOrders(newExpanded);
  };

  // Filter orders based on selected status
  const filteredOrders = orders.filter(order => {
    if (filter === "ALL") return true;
    return order.status.toUpperCase().replace(/\s+/g, '_') === filter;
  });

  // Count orders by status for filter badges
  const statusCounts = orders.reduce((acc: any, order) => {
    const s = order.status.toUpperCase().replace(/\s+/g, '_');
    acc[s] = (acc[s] || 0) + 1;
    return acc;
  }, {});

  return (
    <div className="orders-monitor-container">
        {/* Filters and Stats */}
        <div className="orders-header-actions mb-4">
            <div className="status-filters">
                {["ALL", "PENDING", "IN_PROGRESS", "READY", "SERVED"].map(s => (
                    <button 
                        key={s}
                        className={`filter-btn ${filter === s ? 'active' : ''}`}
                        onClick={() => setFilter(s)}
                    >
                        {s.replace(/_/g, ' ')} 
                        <span className="count-badge">{s === "ALL" ? orders.length : (statusCounts[s] || 0)}</span>
                    </button>
                ))}
            </div>
        </div>

        {/* Orders Grid */}
        {filteredOrders.length === 0 ? (
            <div className="text-center p-5 bg-white rounded-4 border shadow-sm">
                <div className="display-1 text-muted mb-3"><ClipboardCheck size={64} /></div>
                <h4 className="text-muted mb-0">No active {filter.toLowerCase().replace(/_/g, ' ')} orders</h4>
            </div>
        ) : (
          <div className="order-cards-grid">
            {filteredOrders.map((order) => (
              <div 
                key={order.id} 
                className={`order-monitor-card ${expandedOrders.has(order.id) ? 'expanded' : ''}`}
                onClick={() => toggleExpand(order.id)}
              >
                <div className="order-card-main">
                    <div className="order-info-group">
                        <div className="order-card-header">
                            <span className="table-number-chip">Table {order.table}</span>
                            <span className="order-id-tiny">#{order.id.slice(-4).toUpperCase()}</span>
                        </div>
                        <div className={`order-status-tag ${getStatusClass(order.status)}`}>
                            {order.status}
                        </div>
                    </div>

                    <div className="order-right-meta">
                        <div className="order-time-display d-flex align-items-center">
                           <Clock size={12} className="me-1" /> {order.orderedMinutesAgo}m
                        </div>
                        <div className="item-count-indicator">
                            {order.items?.length || 0} items
                        </div>
                    </div>
                </div>

                {expandedOrders.has(order.id) && (
                    <div className="order-items-detail" onClick={e => e.stopPropagation()}>
                        <div className="items-list-header">Order Contents</div>
                        <div className="items-list">
                            {order.items?.map((item, idx) => (
                                <div key={idx} className="item-row">
                                    <span className="item-qty">{item.quantity}x</span>
                                    <span className="item-name">{item.name}</span>
                                    <span className={`item-status-mini ${getStatusClass(item.status)}`}>{item.status}</span>
                                </div>
                            ))}
                        </div>
                    </div>
                )}
              </div>
            ))}
          </div>
        )}
    </div>
  );
};

export default OrderStatusList;