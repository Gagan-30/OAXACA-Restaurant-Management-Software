import { useEffect, useState } from 'react';
import { Modal, Button, Form } from 'react-bootstrap';
import './ManagerDashboardPage.css';
import SideNav from '../../../components/layout/SideNav';
import TableStatusGrid from './TableStatusGrid';
import type { TableStatus } from './TableStatusGrid';
import { useWebSocket } from '../../../hooks/useWebSocket';
import { createTable, updateTable, deleteTable } from '../../../services/tableService';

import OrderStatusList from '../admin/OrderStatusList';
import ServiceRequestList from '../admin/ServiceRequestList';
import StaffManagementList from './StaffManagementPage';
import InventoryAlertList from './InventoryAlertList';
import type { LowStockItem } from './InventoryAlertList';
import { getDashboardData, getMinimumMargin, updateMinimumMargin } from '../../../services/managerService';
import AnalyticsView from './AnalyticsView';
import { mapToFrontend } from '../../../services/menuService';
import type { MenuItem } from '../../../types/MenuItem';

const tabs = [
    'Table Overview',
    'Order Status',
    'Service Requests',
    'Staff Management',
    'Inventory Alerts',
    'Analytics',
];

const ManagerDashboardPage = () => {
    const [activeTab, setActiveTab] = useState(tabs[0]);
    const [tableStatuses, setTableStatuses] = useState<TableStatus[]>([]);
    const [lowStockItems, setLowStockItems] = useState<LowStockItem[]>([]);
    const [menuItems, setMenuItems] = useState<MenuItem[]>([]);
    const [loadingTables, setLoadingTables] = useState(true);
    const [error, setError] = useState<string | null>(null);

    const [lastUpdated, setLastUpdated] = useState<string>('');
    const [minMargin, setMinMargin] = useState(60);
    const [showMarginModal, setShowMarginModal] = useState(false);
    const [tempMargin, setTempMargin] = useState('60');

    const extractTableState = (status?: string): TableStatus['state'] => {
        const normalized = status?.toUpperCase();
        switch (normalized) {
            case 'AVAILABLE': return 'Available';
            case 'ORDERING': return 'Ordering';
            case 'WAITING_FOR_FOOD': return 'Waiting for Food';
            case 'READY_TO_PAY': return 'Ready to Pay';
            case 'SERVICE_REQUEST': return 'Service Request';
            case 'OCCUPIED': return 'Occupied';
            case 'CLEANING': return 'Cleaning';
            case 'RESERVED': return 'Reserved';
            default: return 'Available';
        }
    };

    // Map incoming dashboard data to our TableStatus format
    const mapDashboardPayloadToTableStatus = (dashboard: any): TableStatus[] => {
        const timestamp = new Date().toLocaleTimeString();

        return (dashboard?.tables ?? []).map((table: any) => {
            const tableId = Number(table?.tableNumber || table?.tableNumber || table?.id || 0);
            const tableState = extractTableState(table?.status || table?.tableStatus || 'AVAILABLE');

            return {
                id: Number(table?.id ?? tableId),
                name: `Table ${tableId}`,
                state: tableState,
                guests: Number(table?.currentGuests ?? 0),
                capacity: Number(table?.capacity ?? 0),
                assignedWaiter: table?.assignedWaiter?.username || table?.assignedWaiter?.name,
                lastUpdated: timestamp
            };
        });
    };

    // Initial load of dashboard data
    const loadDashboard = async () => {
        try {
            setLoadingTables(true);
            const data = await getDashboardData();
            const timestamp = new Date().toLocaleTimeString();

            // Map tables
            const mappedTables = mapDashboardPayloadToTableStatus(data);
            setTableStatuses(mappedTables);

            // Map inventory items
            setLowStockItems(data.lowStockItems || []);
            setMenuItems((data.allMenuItems || []).map((item: any) => mapToFrontend(item)));

            setLastUpdated(timestamp);
            setError(null);
        } catch (err) {
            console.error('Error loading dashboard:', err);
            setError('Failed to load dashboard data.');
        } finally {
            setLoadingTables(false);
        }
    };

    // Fetches the restaurant-wide pricing settings on load
    const loadSettings = async () => {
        try {
            const margin = await getMinimumMargin();
            setMinMargin(margin * 100);
        } catch (e) {
            console.error('Failed to load settings:', e);
        }
    };

    // Handle incoming WebSocket updates for dashboard data
    const handleDashboardUpdate = (dashboardData: any) => {
        if (!dashboardData) return;
        try {
            const incomingTables = mapDashboardPayloadToTableStatus(dashboardData);
            setTableStatuses(incomingTables);
            setLowStockItems(dashboardData.lowStockItems || []);
            setMenuItems((dashboardData.allMenuItems || []).map((item: any) => mapToFrontend(item)));
            setLastUpdated(new Date().toLocaleTimeString());
            setError(null);
        } catch (err) {
            console.error('Failed to map dashboard data:', err);
        }
    };

    useEffect(() => {
        loadDashboard();
        loadSettings();
    }, []);

    useWebSocket(() => { }, handleDashboardUpdate); // orders updates unused here

    // Updates the capacity of a table after confirmation
    const handleEditCapacity = async (tableId: number, currentCap: number) => {
        const newCap = parseInt(window.prompt('Enter new capacity:', currentCap.toString()) || '0', 10);
        if (newCap > 0 && newCap !== currentCap) {
            try {
                await updateTable(tableId, { capacity: newCap });
                await loadDashboard();
            } catch (e) {
                setError('Failed to update capacity.');
            }
        }
    };

    // Adds a new table after collecting input
    const handleAddTable = async () => {
        const tableNumber = parseInt(window.prompt('Enter new table number:') || '0', 10);
        const capacity = parseInt(window.prompt('Enter table capacity:') || '0', 10);
        if (tableNumber > 0 && capacity > 0) {
            try {
                await createTable({ tableNumber, capacity, section: 'Main' });
                await loadDashboard();
            } catch (e) {
                setError('Failed to create table. It might already exist.');
            }
        }
    };

    // Deletes a table after confirmation
    const handleDeleteTable = async (tableId: number) => {
        if (window.confirm('Are you sure you want to delete this table?')) {
            try {
                await deleteTable(tableId);
                await loadDashboard();
            } catch (e) {
                setError('Failed to delete table.');
            }
        }
    };

    // Updates the restaurant-wide profit margin via the manager service
    const handleUpdateMargin = async () => {
        const parsed = parseFloat(tempMargin);
        if (!isNaN(parsed) && parsed >= 0 && parsed <= 100) {
            try {
                await updateMinimumMargin(parsed / 100);
                setMinMargin(parsed);
                setShowMarginModal(false);
            } catch (e) {
                setError('Failed to update profit margin.');
            }
        } else {
            alert('Please enter a valid percentage between 0 and 100.');
        }
    };

    // Render content based on active tab
    const renderContent = () => {
        switch (activeTab) {
            case 'Table Overview':
                if (loadingTables) return <p>Loading table statuses...</p>;
                if (error) return <p className="error-text">{error}</p>;
                if (tableStatuses.length === 0) return (
                    <div className="text-center p-5">
                        <p>No tables found.</p>
                        <button className="btn btn-success" onClick={handleAddTable}>+ Add First Table</button>
                    </div>
                );
                return (
                    <TableStatusGrid
                        tables={tableStatuses}
                        onRefresh={loadDashboard}
                        onCreate={handleAddTable}
                        onEdit={handleEditCapacity}
                        onDelete={handleDeleteTable}
                    />
                );
            case 'Order Status':
                return <OrderStatusList />;
            case 'Service Requests':
                return <ServiceRequestList />;
            case 'Staff Management':
                return <StaffManagementList />;
            case 'Inventory Alerts':
                return <InventoryAlertList items={lowStockItems} menuItems={menuItems} onRefresh={loadDashboard} />;
            case 'Analytics':
                return <AnalyticsView />;
            default:
                return <p>Select a tab.</p>;
        }
    };

    return (
        <div className="manager-dashboard-page">
            <SideNav />

            <main className="manager-dashboard-content">
                <div className="dashboard-header-row">
                    <div>
                        <h1>Manager Dashboard</h1>
                        <p>Monitor tables, order status, service requests and inventory in real time.</p>
                    </div>
                    {lastUpdated && (
                        <div className="last-updated-badge">
                            Last Refreshed: {lastUpdated}
                        </div>
                    )}
                    <div className="ms-auto d-flex align-items-center gap-3">
                        <div className="bg-light p-2 rounded border small">
                            Min Profit Margin: <strong>{minMargin}%</strong>
                        </div>
                        <button className="btn btn-outline-primary btn-sm" onClick={() => {
                            setTempMargin(minMargin.toString());
                            setShowMarginModal(true);
                        }}>
                            Adjust Margin
                        </button>
                    </div>
                </div>

                <div className="dashboard-tabs">
                    {tabs.map((tab) => (
                        <button
                            key={tab} type="button"
                            className={`dashboard-tab ${activeTab === tab ? 'active' : ''}`}
                            onClick={() => setActiveTab(tab)}
                        >
                            {tab}
                        </button>
                    ))}
                </div>

                <section className="dashboard-content">
                    <h2>{activeTab}</h2>
                    {renderContent()}
                </section>
            </main>

            {/* Profit Margin Adjustment Modal */}
            <Modal show={showMarginModal} onHide={() => setShowMarginModal(false)} centered>
                <Modal.Header closeButton>
                    <Modal.Title>Adjust Profit Margin</Modal.Title>
                </Modal.Header>
                <Modal.Body>
                    <Form>
                        <Form.Group>
                            <Form.Label>Minimum Profit Margin (%)</Form.Label>
                            <Form.Control
                                type="number"
                                value={tempMargin}
                                onChange={(e) => setTempMargin(e.target.value)}
                                min="0" max="100"
                                placeholder="e.g. 60"
                            />
                            <Form.Text className="text-muted">
                                This will apply to all new and updated menu items.
                            </Form.Text>
                        </Form.Group>
                    </Form>
                </Modal.Body>
                <Modal.Footer>
                    <Button variant="secondary" onClick={() => setShowMarginModal(false)}>
                        Cancel
                    </Button>
                    <Button variant="primary" onClick={handleUpdateMargin}>
                        Save Changes
                    </Button>
                </Modal.Footer>
            </Modal>
        </div>
    );
};

export default ManagerDashboardPage;