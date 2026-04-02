import { useEffect, useMemo, useState } from 'react';
import SideNav from '../../../components/layout/SideNav';
import Header from '../../../components/layout/Header';
import { getStoredUser } from '../../../services/httpAuth';
import { getTables, assignWaiterToTable, unassignWaiterFromTable, updateTableOccupancy, createTable, updateTable, deleteTable } from '../../../services/tableService';
import { getWaiterOrders } from '../../../services/orderService';
import { createNotification } from '../../../services/notificationService';
import { useNotification } from '../../../contexts/NotificationContext';
import { useWebSocket } from '../../../hooks/useWebSocket';
import {
	Receipt, People,
} from 'react-bootstrap-icons';
import type { RestaurantTable } from '../../../types/Table';
import './TableManagementPage.css';

type TableState =
	| 'Available'
	| 'Ordering'
	| 'Waiting for Food'
	| 'Ready to Pay'
	| 'Service Request'
	| 'Occupied'
	| 'Cleaning'
	| 'Reserved';

type TableData = {
	id: number;
	tableNumber: number;
	capacity: number;
	seatedGuests: number;
	assignedWaiter?: string;
	status: TableState;
	activeOrderCount: number;
};

// Helper function to extract table state from backend status
const extractTableState = (status?: string): TableState => {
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

// Helper function to map backend table to frontend TableData
const mapBackendTable = (table: RestaurantTable, orderCount: number = 0): TableData => ({
	id: table.id,
	tableNumber: table.tableNumber,
	capacity: table.capacity ?? 0,
	seatedGuests: table.currentGuests ?? 0,
	assignedWaiter: table.assignedWaiter?.username || table.assignedWaiter?.name,
	status: extractTableState((table as any).tableStatus || (table as any).status || 'AVAILABLE'),
	activeOrderCount: orderCount,
});

const TableManagementPage = () => {
	const currentWaiter = getStoredUser()?.username || 'waiter';
	const currentWaiterId = Number(getStoredUser()?.staffId);
	const userRole = getStoredUser()?.role;
	const isManager = userRole === 'MANAGER' || userRole === 'ADMIN';
	const [tables, setTables] = useState<TableData[]>([]);
	const [loading, setLoading] = useState(true);
	const [error, setError] = useState<string | null>(null);
	const [searchTerm, setSearchTerm] = useState('');
	const [lastUpdated, setLastUpdated] = useState<string>('');
	const { addNotification } = useNotification();

	const STATUS_COLORS: Record<TableState, string> = {
		Available: '#2ecc71',
		Ordering: '#f1c40f',
		'Waiting for Food': '#e67e22',
		'Ready to Pay': '#3498db',
		'Service Request': '#e74c3c',
		Occupied: '#f1c40f',
		Cleaning: '#2ecc71',
		Reserved: '#e67e22',
	};

	// Load tables from backend
	const loadTables = async () => {
		setLoading(true);
		setError(null);
		try {
			const [backendTables, activeOrders] = await Promise.all([
				getTables(),
				getWaiterOrders()
			]);
			setTables(backendTables.map(t => {
				const orderCount = activeOrders.filter(o => o.table === `T-${t.tableNumber}`).length;
				return mapBackendTable(t, orderCount);
			}));
			setLastUpdated(new Date().toLocaleTimeString());
		} catch {
			setError('Failed to load tables.');
		} finally {
			setLoading(false);
		}
	};

	// Handle dashboard updates from websocket
	const handleDashboardUpdate = (dashboardData: any) => {
		if (!dashboardData?.tables) return;
		try {
			const serviceTableIds = new Set<number>((dashboardData?.serviceRequests ?? [])
				.filter((sr: any) => sr?.status && sr?.status !== 'RESOLVED')
				.map((sr: any) => Number(sr?.tableId || sr?.tableID || 0)));

			const updatedTables = dashboardData.tables.map((table: any) => {
				const tableNumber = table.tableNumber;
				const orderCount = (dashboardData.orders || []).filter((o: any) => o.tableNumber === tableNumber).length;
				const base = mapBackendTable(table, orderCount);
				const tableId = Number(table.tableNumber || table.id || 0);
				if (serviceTableIds.has(tableId)) {
					base.status = 'Service Request';
				}
				return base;
			});
			setTables(updatedTables);
			setLastUpdated(new Date().toLocaleTimeString());
		} catch (err) {
			console.error('Failed to update tables from websocket:', err);
		}
	};

	useEffect(() => {
		loadTables();
	}, []);

	useWebSocket(() => { }, handleDashboardUpdate);

	// Assign table to current waiter
	const assignToMe = async (tableId: number) => {
		if (!currentWaiterId || Number.isNaN(currentWaiterId)) {
			setError('Your waiter account is missing a valid staff id.');
			return;
		}

		setError(null);
		try {
			await assignWaiterToTable(tableId, currentWaiterId);
			await loadTables();
		} catch {
			setError('Failed to assign table.');
		}
	};

	// Unassign table from current waiter
	const unassign = async (tableId: number) => {
		setError(null);
		try {
			await unassignWaiterFromTable(tableId);
			await loadTables();
		} catch {
			setError('Failed to release table.');
		}
	};

	// Set guest count locally
	const setGuestCountLocal = (tableId: number, nextValue: string) => {
		setTables((prev) =>
			prev.map((table) => {
				if (table.id !== tableId) return table;

				const parsed = Number(nextValue);
				const maxGuests = table.capacity > 0 ? table.capacity : parsed;
				const safeGuests = Number.isNaN(parsed) ? 0 : Math.max(0, Math.min(parsed, maxGuests));

				return {
					...table,
					seatedGuests: safeGuests,
				};
			})
		);
	};

	// Save guest count to backend
	const saveGuestCount = async (tableId: number) => {
		const table = tables.find((item) => item.id === tableId);
		if (!table) return;

		setError(null);
		try {
			await updateTableOccupancy(tableId, table.seatedGuests > 0, table.seatedGuests);
			await loadTables();
		} catch {
			setError('Failed to save guest count.');
		}
	};

	// Request assistance
	const requestAssistance = async (tableNumber: number) => {
		setError(null);
		const notificationPayload = {
			id: 0,
			userId: 0,
			title: `Assistance Required - Table ${tableNumber}`,
			type: 'ASSISTANCE_REQUIRED' as const,
			message: `${currentWaiter} requested assistance at Table ${tableNumber}.`,
			createdAt: new Date(),
			read: false,
		};
		try {
			await createNotification(notificationPayload);
			addNotification({ ...notificationPayload, id: Date.now() });
		} catch {
			setError('Failed to send assistance alert.');
		}
	};

	// Add table
	const handleAddTable = async () => {
		const tableNumber = parseInt(window.prompt('Enter new table number:') || '0', 10);
		const capacity = parseInt(window.prompt('Enter table capacity:') || '0', 10);
		if (tableNumber > 0 && capacity > 0) {
			try {
				await createTable({ tableNumber, capacity, section: 'Main' });
				await loadTables();
			} catch (e) {
				setError('Failed to create table. It might already exist.');
			}
		}
	};

	// Edit table capacity
	const handleEditCapacity = async (tableId: number, currentCap: number) => {
		const newCap = parseInt(window.prompt('Enter new capacity:', currentCap.toString()) || '0', 10);
		if (newCap > 0 && newCap !== currentCap) {
			try {
				await updateTable(tableId, { capacity: newCap });
				await loadTables();
			} catch (e) {
				setError('Failed to update capacity.');
			}
		}
	};

	// Delete table
	const handleDeleteTable = async (tableId: number) => {
		if (window.confirm('Are you sure you want to delete this table?')) {
			try {
				await deleteTable(tableId);
				await loadTables();
			} catch (e) {
				setError('Failed to delete table.');
			}
		}
	};

	// Filter tables by search term
	const filteredTables = useMemo(() => {
		return tables.filter((table) => {
			const searchLower = searchTerm.toLowerCase();
			return (
				table.tableNumber.toString().includes(searchLower) ||
				table.status.toLowerCase().includes(searchLower) ||
				(table.assignedWaiter && table.assignedWaiter.toLowerCase().includes(searchLower))
			);
		});
	}, [tables, searchTerm]);

	// Count tables assigned to current waiter
	const myTablesCount = useMemo(
		() => tables.filter((table) => table.assignedWaiter === currentWaiter).length,
		[tables, currentWaiter]
	);

	return (
		<div className="table-management-page">
			<SideNav />

			<main className="table-management-content">
				<Header
					title="Table Assignment"
					subtitle="Manage seating and assignments • Real-time status"
				/>

				<div className="table-management-summary">
					<div className="d-flex flex-column gap-3 w-100">
						<div className="d-flex justify-content-between align-items-center">
							<div className="d-flex align-items-center gap-4">
								<div>
									<strong>Current waiter:</strong> {currentWaiter}
									{isManager && <span className="badge bg-danger ms-2">Manager Access</span>}
								</div>
								<div className="search-bar">
									<input
										type="text"
										className="form-control form-control-sm"
										placeholder="Filter tables..."
										value={searchTerm}
										onChange={(e) => setSearchTerm(e.target.value)}
									/>
								</div>
							</div>
							{lastUpdated && (
								<div className="last-updated-badge">
									Last Refreshed: {lastUpdated}
								</div>
							)}
						</div>

						<div className="d-flex justify-content-between align-items-center">
							<div className="status-legend d-flex gap-3">
								{Object.entries(STATUS_COLORS).slice(0, 5).map(([state, color]) => (
									<div key={state} className="legend-item d-flex align-items-center gap-1">
										<div className="legend-dot" style={{ backgroundColor: color, width: '10px', height: '10px', borderRadius: '50%' }} />
										<small style={{ fontSize: '0.75rem' }}>{state}</small>
									</div>
								))}
							</div>
							<div className="d-flex align-items-center gap-3">
								<span><strong>My assigned tables:</strong> {myTablesCount}</span>
								<button className="btn btn-sm btn-outline-primary" onClick={loadTables}>
									Refresh
								</button>
								{isManager && (
									<button className="btn btn-sm btn-success" onClick={handleAddTable}>
										+ Add Table
									</button>
								)}
							</div>
						</div>
					</div>
				</div>

				{loading && tables.length === 0 && <p>Loading tables...</p>}
				{error && <p className="text-danger">{error}</p>}

				<section className="table-grid" aria-label="Restaurant tables">
					{filteredTables.map((table) => {
						const isMine = table.assignedWaiter === currentWaiter;
						const isTakenByOther = Boolean(table.assignedWaiter) && !isMine;
						const canEditGuests = isMine || !table.assignedWaiter;
						const statusClass = table.status.toLowerCase().replace(/\s+/g, '-');

						return (
							<article
								key={table.id}
								className={`table-card ${isMine ? 'mine' : ''} ${isTakenByOther ? 'taken' : ''} status-${statusClass}`}
							>
								<div className="table-card-top">
									<div className="table-number">Table {table.tableNumber}</div>
									<div className={`table-status-pill ${statusClass}`}>{table.status}</div>
								</div>
								<div className="table-info">
									<span title="Current Guests"><People size={16} className="me-1" /> {table.seatedGuests} / {table.capacity}</span>
									<span className={`order-count ${table.activeOrderCount > 0 ? 'has-orders' : ''}`} title="Active Orders">
										<Receipt size={16} className="me-1" /> {table.activeOrderCount}
									</span>
								</div>
								<div className="d-flex align-items-center gap-2">
									<label htmlFor={`guests-${table.id}`} className="form-label mb-0">Guests</label>
									<input
										id={`guests-${table.id}`}
										type="number"
										className="form-control form-control-sm"
										min={0}
										max={table.capacity > 0 ? table.capacity : undefined}
										value={table.seatedGuests}
										disabled={!canEditGuests}
										onChange={(event) => setGuestCountLocal(table.id, event.target.value)}
									/>
									<button
										type="button"
										className="btn btn-outline-primary btn-sm"
										disabled={!canEditGuests}
										onClick={() => saveGuestCount(table.id)}
									>
										Save
									</button>
								</div>
								<div className="table-assignee">
									{table.assignedWaiter
										? `Assigned: ${table.assignedWaiter}`
										: 'Unassigned'}
								</div>

								<div className="table-actions">
									{!table.assignedWaiter && (
										<button type="button" className="btn btn-primary btn-sm w-100 mb-2" onClick={() => assignToMe(table.id)}>
											Assign to me
										</button>
									)}

									{isMine && (
										<button type="button" className="btn btn-outline-secondary btn-sm w-100 mb-2" onClick={() => unassign(table.id)}>
											Release
										</button>
									)}

									<button
										type="button"
										className="btn btn-danger btn-sm w-100 mb-2"
										onClick={() => requestAssistance(table.tableNumber)}
										title="Notify team members that assistance is needed at this table"
									>
										Help Alert
									</button>

									{isManager && (
										<div className="manager-extras">
											<button
												type="button"
												className="btn btn-warning btn-sm w-100 mb-2"
												onClick={() => handleEditCapacity(table.id, table.capacity)}
											>
												Edit Capacity
											</button>
											<button
												type="button"
												className="btn btn-danger btn-sm w-100"
												onClick={() => handleDeleteTable(table.id)}
											>
												Delete Table
											</button>
										</div>
									)}
								</div>
							</article>
						);
					})}
				</section>
			</main>
		</div>
	);
};

export default TableManagementPage;

