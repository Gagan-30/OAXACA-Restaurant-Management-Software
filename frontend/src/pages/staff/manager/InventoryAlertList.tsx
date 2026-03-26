import React from 'react';
import './InventoryAlertList.css';

export interface LowStockItem {
    id: number;
    name: string;
    stockLevel: number;
    lowStockThreshold: number;
    unit: string;
    percentageOfThreshold: number;
}

interface InventoryAlertListProps {
    items: LowStockItem[];
    onRefresh?: () => Promise<void>;
}

const InventoryAlertList: React.FC<InventoryAlertListProps> = ({ items, onRefresh }) => {
    const getStatusLabel = (item: LowStockItem) => {
        if (item.stockLevel <= 0) return 'Out of Stock';
        if (item.percentageOfThreshold <= 20) return 'Critical';
        return 'Low Stock';
    };

    const getStatusClass = (item: LowStockItem) => {
        if (item.stockLevel <= 0) return 'status-out';
        if (item.percentageOfThreshold <= 20) return 'status-critical';
        return 'status-low';
    };

    return (
        <div className="inventory-alerts-container">
            <div className="alerts-header">
                <div className="header-info">
                    <h3>Low Stock Inventory</h3>
                    <p>Items requiring replenishment as soon as possible.</p>
                </div>
                {onRefresh && (
                    <button className="btn btn-outline-primary btn-sm" onClick={onRefresh}>
                        Refresh List
                    </button>
                )}
            </div>

            {items.length === 0 ? (
                <div className="all-stocked-message">
                    <div className="success-icon">✓</div>
                    <h4>All items adequately stocked</h4>
                    <p>No inventory alerts at this time.</p>
                </div>
            ) : (
                <div className="alerts-list">
                    {items.map((item) => (
                        <div key={item.id} className={`alert-card ${getStatusClass(item)}`}>
                            <div className="alert-item-info">
                                <span className="item-name">{item.name}</span>
                                <span className="status-label">{getStatusLabel(item)}</span>
                            </div>
                            <div className="alert-stock-details">
                                <div className="stock-meter">
                                    <div
                                        className="meter-fill"
                                        style={{ width: `${Math.min(100, item.percentageOfThreshold)}%` }}
                                    />
                                </div>
                                <div className="stock-count">
                                    <strong>{item.stockLevel}</strong> / {item.lowStockThreshold} {item.unit}
                                </div>
                            </div>
                            <button
                                className="btn btn-sm order-more-btn"
                                onClick={() => window.alert(`Order request sent for ${item.name}`)}
                            >
                                Order More
                            </button>
                        </div>
                    ))}
                </div>
            )}
        </div>
    );
};

export default InventoryAlertList;
