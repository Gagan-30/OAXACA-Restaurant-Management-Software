import React from 'react';
import './InventoryAlertList.css';

export interface LowStockItem {
    id: number;
    name: string;
    stockLevel: number;
    lowStockThreshold: number;
    unit: string;
    percentageOfThreshold: number;
    available?: boolean;
}

interface InventoryAlertListProps {
    items: LowStockItem[];
    menuItems?: any[];
    onRefresh?: () => Promise<void>;
}

const InventoryAlertList: React.FC<InventoryAlertListProps> = ({ items, menuItems, onRefresh }) => {
    const getStatusLabel = (item: LowStockItem) => {
        if (item.stockLevel <= 0 || item.available === false) return 'Out of Stock / Unavailable';
        if (item.percentageOfThreshold <= 20) return 'Critical';
        return 'Low Stock';
    };

    const getStatusClass = (item: LowStockItem) => {
        if (item.stockLevel <= 0 || item.available === false) return 'status-out';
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

            {menuItems && menuItems.length > 0 && (() => {
                const sortedByProfit = [...menuItems].sort((a, b) => (b.totalProfitRealized || 0) - (a.totalProfitRealized || 0));
                const mostProfitable = sortedByProfit[0];
                return (
                    <div className="menu-inventory-section mt-5">
                        <div className="inventory-analytics-row mb-4">
                            <div className="section-header">
                                <h3>Menu Performance & Inventory</h3>
                                <p>Complete list of menu items with lifetime profitability and current stock.</p>
                            </div>
                            <div className="analytics-cards-group">
                                {mostProfitable && (mostProfitable.totalQuantitySold || 0) > 0 && (
                                    <div className="most-profitable-card animate__animated animate__fadeInRight">
                                        <div className="profit-card-badge">Top Performer</div>
                                        <div className="profit-card-content">
                                            <div className="profit-card-icon">⭐</div>
                                            <div className="profit-card-data">
                                                <span className="profit-item-title">Most Profitable Dish</span>
                                                <span className="profit-item-name">{mostProfitable.name}</span>
                                                <div className="profit-item-stats">
                                                    <span><strong>{mostProfitable.totalQuantitySold || 0}</strong> Sold</span>
                                                    <span className="text-divider">|</span>
                                                    <span className="text-success"><strong>£{(mostProfitable.totalProfitRealized || 0).toFixed(2)}</strong> Net Profit</span>
                                                </div>
                                            </div>
                                        </div>
                                    </div>
                                )}
                                
                                {(() => {
                                    const bulkEfficiencyItem = [...menuItems].sort((a, b) => (b.quantityPerBulk || 0) - (a.quantityPerBulk || 0))[0];
                                    if (!bulkEfficiencyItem || !bulkEfficiencyItem.quantityPerBulk) return null;
                                    return (
                                        <div className="most-profitable-card bulk-card animate__animated animate__fadeInRight" style={{ animationDelay: '0.1s' }}>
                                            <div className="profit-card-badge bg-info">Bulk Scale</div>
                                            <div className="profit-card-content">
                                                <div className="profit-card-icon">📦</div>
                                                <div className="profit-card-data">
                                                    <span className="profit-item-title">Best Bulk Yield</span>
                                                    <span className="profit-item-name">{bulkEfficiencyItem.name}</span>
                                                    <div className="profit-item-stats">
                                                        <span><strong>{bulkEfficiencyItem.quantityPerBulk}</strong> Units/Bulk</span>
                                                        <span className="text-divider">|</span>
                                                        <span className="text-info">Scale Purchase</span>
                                                    </div>
                                                </div>
                                            </div>
                                        </div>
                                    );
                                })()}
                            </div>
                        </div>
                        
                        <div className="table-responsive inventory-table-wrapper shadow-sm rounded">
                            <table className="table table-hover mb-0 inventory-table">
                                <thead className="table-light">
                                    <tr>
                                        <th>Item Name</th>
                                        <th>Category</th>
                                        <th>Status</th>
                                        <th>In Stock</th>
                                        <th>Sold</th>
                                        <th>Bulk Qty</th>
                                        <th>Cost</th>
                                        <th>Price</th>
                                        <th>Margin</th>
                                        <th>Tot. Profit</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    {menuItems.map((item) => {
                                        const isLow = item.quantity <= item.lowStockThreshold;
                                        const isOut = item.quantity <= 0 || item.available === false;
                                        return (
                                            <tr key={item.id}>
                                                <td className="fw-bold">{item.name}</td>
                                                <td>
                                                    <span className="badge bg-light text-dark border">{item.category}</span>
                                                </td>
                                                <td>
                                                    <span className={`badge ${isOut ? 'bg-danger' : isLow ? 'bg-warning text-dark' : 'bg-success'}`}>
                                                        {item.available === false ? 'Unavailable' : isOut ? 'Out of Stock' : isLow ? 'Low Stock' : 'Healthy'}
                                                    </span>
                                                </td>
                                                <td className={isLow ? 'text-danger fw-bold' : ''}>
                                                    {item.quantity} units
                                                </td>
                                                <td className="fw-bold text-muted">{item.totalQuantitySold || 0}</td>
                                                <td className="text-center">
                                                    <span className="badge bg-info-subtle text-info border border-info-subtle">
                                                        {item.quantityPerBulk || 0}
                                                    </span>
                                                </td>
                                                <td>£{(item.unitCostPrice || 0).toFixed(2)}</td>
                                                <td className="fw-bold text-primary">£{(item.sellingPrice || 0).toFixed(2)}</td>
                                                <td className={(item.profitMargin || 0) > 0.5 ? 'text-success' : ''}>
                                                    {((item.profitMargin || 0) * 100).toFixed(1)}%
                                                </td>
                                                <td className="fw-bold text-success">£{(item.totalProfitRealized || 0).toFixed(2)}</td>
                                            </tr>
                                        );
                                    })}
                                </tbody>
                            </table>
                        </div>
                    </div>
                );
            })()}
        </div>
    );
};

export default InventoryAlertList;
