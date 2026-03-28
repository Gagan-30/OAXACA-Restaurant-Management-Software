import { Card, Badge, ProgressBar } from "react-bootstrap";
import type { KitchenOrder } from "../../types/Order";

interface Props {
    order: KitchenOrder;
    selected: boolean;
    onSelect: (id: string) => void;
}

const OrderCard = ({ order, selected, onSelect }: Props) => {
    const pendingItems = order.items.filter(i => i.status === 'Pending').length;
    const inProgressItems = order.items.filter(i => i.status === 'In Progress').length;
    const readyItems = order.items.filter(i => i.status === 'Ready').length;

    const getUrgencyColor = (minutes: number) =>
        minutes > 45 ? 'danger' : minutes > 25 ? 'warning' : 'info';

    const maxCookTime = Math.max(...order.items.map(i => i.estimatedCookTime), 0);
    const isUrgent = (['Pending', 'In Progress'].includes(order.status)) && 
                     ((order.orderedMinutesAgo + maxCookTime > 15) || (order.orderedMinutesAgo > maxCookTime + 10) || order.priority >= 90);

    return (
        <div 
            className={`kitchen-order-card ${selected ? 'selected' : ''} ${isUrgent ? 'urgent' : ''}`}
            onClick={() => onSelect(order.id)}
        >
            <div className={`order-stripe bg-${getUrgencyColor(order.orderedMinutesAgo)}`} />
            <div className="card-body p-3">
                <div className="order-main-row">
                    <div className="order-info">
                        <div className="order-table-time">
                            <h4 className="table-name">{order.table}</h4>
                            <span className={`status-badge ${getUrgencyColor(order.orderedMinutesAgo)} time-badge`}>
                                {order.orderedMinutesAgo}m
                            </span>
                        </div>
                        <div className="order-meta">
                            {order.customerCount} guests • {order.waiter} • {order.items.length} items
                        </div>
                    </div>
                    <div className="order-progress">
                        <div className="progress-stats">
                            <span className="stat pending">{pendingItems}</span>
                            <span className="stat in-progress">{inProgressItems}</span>
                            <span className="stat ready">{readyItems}</span>
                        </div>
                        <ProgressBar className="order-progress-bar">
                            <ProgressBar variant="success" className="bg-success" now={(readyItems / (order.items.length || 1)) * 100} key={1} />
                            <ProgressBar variant="info" className="bg-info" now={(inProgressItems / (order.items.length || 1)) * 100} key={2} />
                            <ProgressBar variant="warning" className="bg-warning" now={(pendingItems / (order.items.length || 1)) * 100} key={3} />
                        </ProgressBar>
                    </div>
                </div>
            </div>
        </div>
    );
};

export default OrderCard;