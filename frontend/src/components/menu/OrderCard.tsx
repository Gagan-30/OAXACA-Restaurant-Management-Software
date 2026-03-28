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

    return (
        <Card className={`kitchen-order-card ${selected ? 'selected' : ''} 
            ${order.priority >= 90 ? 'urgent' : ''}`} onClick={() => onSelect(order.id)}>
            <div className={`order-stripe bg-${getUrgencyColor(order.orderedMinutesAgo)}`} />
            <Card.Body className="p-3">
                <div className="order-main-row">
                    <div className="order-info">
                        <div className="order-table-time">
                            <h4 className="table-name">{order.table}</h4>
                            <Badge bg={getUrgencyColor(order.orderedMinutesAgo)} className="time-badge">
                                {order.orderedMinutesAgo}m
                            </Badge>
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
                            <ProgressBar variant="success" className="bg-success" now={(readyItems / order.items.length) * 100} key={1} />
                            <ProgressBar variant="info" className="bg-info" now={(inProgressItems / order.items.length) * 100} key={2} />
                            <ProgressBar variant="warning" className="bg-warning" now={(pendingItems / order.items.length) * 100} key={3} />
                        </ProgressBar>
                    </div>
                </div>
            </Card.Body>
        </Card>
    );
};

export default OrderCard;