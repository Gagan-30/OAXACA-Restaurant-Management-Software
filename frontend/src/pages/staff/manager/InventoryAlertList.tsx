import React, { useState } from 'react';
import { CheckCircleFill, PencilSquare, PlusCircleFill } from 'react-bootstrap-icons';
import { useNotification } from '../../../contexts/NotificationContext';
import ItemModal from '../../../components/menu/ItemModal';
import { addMenuItem, updateMenuItem } from '../../../services/menuService';
import type { MenuItem } from '../../../types/MenuItem';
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
    const { showToast, sendNotification } = useNotification();
    const [showModal, setShowModal] = useState(false);
    const [selectedItem, setSelectedItem] = useState<any>(null);

    const handleEdit = (item: any) => {
        setSelectedItem(item);
        setShowModal(true);
    };

    const handleAddNew = () => {
        setSelectedItem(null);
        setShowModal(true);
    };

    // Save menu item
    const handleSave = async (menuItemData: Omit<MenuItem, 'id'>) => {
        try {
            if (selectedItem) {
                await updateMenuItem(selectedItem.id, { ...menuItemData, id: selectedItem.id } as MenuItem);
                showToast('Success', 'Item updated successfully', 'success');
            } else {
                await addMenuItem(menuItemData);
                showToast('Success', 'New item added successfully', 'success');
            }
            if (onRefresh) await onRefresh();
            setShowModal(false);
        } catch (err: any) {
            showToast('Error', err.message || 'Failed to save menu item', 'danger');
        }
    };

    // Get status label
    const getStatusLabel = (item: LowStockItem) => {
        if (item.stockLevel <= 0 || item.available === false) return 'Out of Stock / Unavailable';
        if (item.percentageOfThreshold <= 20) return 'Critical';
        return 'Low Stock';
    };

    // Get status class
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

            {/* Low stock items list */}
            {items.length === 0 ? (
                <div className="all-stocked-message">
                    <div className="success-icon"><CheckCircleFill size={32} /></div>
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
                                onClick={() => sendNotification('Inventory Request', `Restock request sent for ${item.name}`, 'ALERT')}
                            >
                                Order More
                            </button>
                        </div>
                    ))}
                </div>
            )}

            {/* Menu items list */}
            {menuItems && menuItems.length > 0 && (() => {
                return (
                    <div className="menu-inventory-section mt-5">
                        <div className="inventory-analytics-header mb-4 border-bottom pb-3 d-flex justify-content-between align-items-end">
                            <div className="section-header">
                                <h3>Menu Performance & Inventory</h3>
                                <p>Complete list of menu items with lifetime profitability and current stock.</p>
                            </div>
                            <button className="btn btn-primary d-flex align-items-center gap-2 mb-2" onClick={handleAddNew}>
                                <PlusCircleFill /> Add New Item
                            </button>
                        </div>

                        {/* Menu items table */}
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
                                        <th>Actions</th>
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
                                                <td>
                                                    <button
                                                        className="btn btn-outline-secondary btn-sm d-flex align-items-center gap-1"
                                                        onClick={() => handleEdit(item)}
                                                    >
                                                        <PencilSquare size={14} /> Edit
                                                    </button>
                                                </td>
                                            </tr>
                                        );
                                    })}
                                </tbody>
                            </table>
                        </div>

                        {/* Edit/Add Item Modal */}
                        {showModal && (
                            <ItemModal
                                show={showModal}
                                onHide={() => setShowModal(false)}
                                item={selectedItem}
                                onSave={handleSave}
                            />
                        )}
                    </div>
                );
            })()}
        </div>
    );
};

export default InventoryAlertList;
