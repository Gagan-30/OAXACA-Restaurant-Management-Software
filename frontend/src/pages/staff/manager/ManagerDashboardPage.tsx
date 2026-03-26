import { useEffect, useState } from 'react';
import './ManagerDashboardPage.css';
import SideNav from '../../../components/layout/SideNav';
import TableStatusGrid from './TableStatusGrid';
import type { TableStatus } from './TableStatusGrid';
import { useWebSocket } from '../../../hooks/useWebSocket';
import { getTables } from '../../../services/tableService';

const tabs = [
    'Table Overview',
    'Order Status',
    'Service Requests',
    'Inventory Alerts',
];

const ManagerDashboardPage = () => {
    const [activeTab, setActiveTab] = useState(tabs[0]);
    const [tableStatuses, setTableStatuses] = useState<TableStatus[]>([]);
    const [loadingTables, setLoadingTables] = useState(true);
    const [error, setError] = useState<string | null>(null);

    const [lastUpdated, setLastUpdated] = useState<string>('');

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
        const serviceTableIds = new Set<number>((dashboard?.serviceRequests ?? [])
            .filter((sr: any) => sr?.status && sr?.status !== 'RESOLVED')
            .map((sr: any) => Number(sr?.tableId || sr?.tableID || 0)));

        return (dashboard?.tables ?? []).map((table: any) => {
            const tableId = Number(table?.tableNumber || table?.tableNumber || table?.id || 0);
            const tableState = serviceTableIds.has(tableId)
                ? 'Service Request'
                : extractTableState(table?.status || table?.tableStatus || 'AVAILABLE');

            return {
                id: Number(table?.id ?? tableId),
                name: `Table ${tableId}`,
                state: tableState,
                guests: Number(table?.currentGuests ?? 0),
                lastUpdated: timestamp
            };
        });
    };

    // Initial load of table statuses
    const loadTables = async () => {
        try {
            setLoadingTables(true);
            const tables = await getTables();
            const timestamp = new Date().toLocaleTimeString();
            const mappedTables: TableStatus[] = tables.map((table) => ({
                id: table.id,
                name: `Table ${table.tableNumber}`,
                state: extractTableState((table as any).tableStatus || (table as any).status || 'AVAILABLE'),
                guests: table.currentGuests ?? 0,
                lastUpdated: timestamp
            }));

            setTableStatuses(mappedTables);
            setLastUpdated(timestamp);
            setError(null);
        } catch (err) {
            console.error('Error loading tables:', err);
            setError('Failed to load table data.');
        } finally {
            setLoadingTables(false);
        }
    };

    // Handle incoming WebSocket updates for dashboard data
    const handleDashboardUpdate = (dashboardData: any) => {
        if (!dashboardData) return;
        try {
            const incomingTables = mapDashboardPayloadToTableStatus(dashboardData);
            setTableStatuses(incomingTables);
            setLastUpdated(new Date().toLocaleTimeString());
            setError(null);
        } catch (err) {
            console.error('Failed to map dashboard data:', err);
        }
    };

    useEffect(() => {
        loadTables();
    }, []);

    useWebSocket(() => { }, handleDashboardUpdate); // orders updates unused here

    // Render content based on active tab
    const renderContent = () => {
        switch (activeTab) {
            case 'Table Overview':
                if (loadingTables) return <p>Loading table statuses...</p>;
                if (error) return <p className="error-text">{error}</p>;
                if (tableStatuses.length === 0) return <p>No tables found.</p>;
                return <TableStatusGrid tables={tableStatuses} onRefresh={loadTables} />;
            case 'Order Status':
                return <p>Order status panel content will appear here (real-time data in progress).</p>;
            case 'Service Requests':
                return <p>Service requests panel content will appear here (real-time updates in progress).</p>;
            case 'Inventory Alerts':
                return <p>Inventory alerts panel content will appear here (real-time alerts in progress).</p>;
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
        </div>
    );
};

export default ManagerDashboardPage;