import { useEffect, useMemo, useState } from 'react';
import SideNav from '../../../components/layout/SideNav';
import Header from '../../../components/layout/Header';
import { getStoredUser } from '../../../services/httpAuth';
import {
	assignWaiterToTable,
	getTables,
	unassignWaiterFromTable,
	updateTableOccupancy,
} from '../../../services/tableService';
import { useWebSocket } from '../../../hooks/useWebSocket';
import './TableManagementPage.css';

export type TableState =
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
	state: TableState;
};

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

const STATE_COLOR: Record<TableState, string> = {
	Available: 'bg-success text-white',
	Ordering: 'bg-warning text-dark',
	'Waiting for Food': 'text-white',
	'Ready to Pay': 'bg-primary text-white',
	'Service Request': 'bg-danger text-white',
	Occupied: 'bg-secondary text-white',
	Cleaning: 'bg-success text-white',
	Reserved: 'bg-warning text-dark',
};

const STATE_STYLE: Record<TableState, React.CSSProperties> = {
    Available: {},
    Ordering: {},
    'Waiting for Food': { backgroundColor: '#fd7e14' }, // Orange
    'Ready to Pay': {},
    'Service Request': {},
    Occupied: {},
    Cleaning: {},
    Reserved: {}
};

const mapBackendTable = (table: any): TableData => ({
	id: table.id,
	tableNumber: table.tableNumber,
	capacity: table.capacity ?? 0,
	seatedGuests: table.currentGuests ?? 0,
	assignedWaiter: table.assignedWaiter?.username || table.assignedWaiter?.name || table.assignedWaiterName,
	state: extractTableState(table.tableStatus || table.status || 'AVAILABLE')
});

const TableManagementPage = () => {
	const currentWaiter = getStoredUser()?.username || 'waiter';
	const currentWaiterId = Number(getStoredUser()?.staffId);
	const [tables, setTables] = useState<TableData[]>([]);
	const [loading, setLoading] = useState(true);
	const [error, setError] = useState<string | null>(null);

	const loadTables = async () => {
		setLoading(true);
		setError(null);
		try {
			const backendTables = await getTables();
			setTables(backendTables.map(mapBackendTable));
		} catch {
			setError('Failed to load tables.');
		} finally {
			setLoading(false);
		}
	};

	useEffect(() => {
		loadTables();
	}, []);

	useWebSocket(() => {}, (dashboardData: any) => {
		if (!dashboardData) return;
		try {
			const serviceTableIds = new Set<number>((dashboardData.serviceRequests ?? [])
				.filter((sr: any) => sr?.status && sr?.status !== 'RESOLVED')
				.map((sr: any) => Number(sr?.tableId || sr?.tableID || 0)));

			const incomingTables = (dashboardData.tables ?? []).map((table: any) => {
				const mapped = mapBackendTable(table);
				if (serviceTableIds.has(mapped.tableNumber)) {
					mapped.state = 'Service Request';
				}
				return mapped;
			});

			if (incomingTables.length > 0) {
				setTables(() => {
					// We replace with incoming tables
					const newTables = [...incomingTables];
					return newTables;
				});
			}
		} catch (error) {
			console.error("Dashboard update failed", error);
		}
	});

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

	const unassign = async (tableId: number) => {
		setError(null);
		try {
			await unassignWaiterFromTable(tableId);
			await loadTables();
		} catch {
			setError('Failed to release table.');
		}
	};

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
					subtitle="12-table floor plan • Assign yourself to avoid overlap with other waiters"
				/>

				<div className="table-management-summary">
					<div>
						<strong>Current waiter:</strong> {currentWaiter}
					</div>
					<div>
						<strong>My assigned tables:</strong> {myTablesCount}
					</div>
				</div>

				{loading && <p>Loading tables...</p>}
				{error && <p className="text-danger">{error}</p>}

				<section className="table-grid" aria-label="Restaurant tables">
					{tables.map((table) => {
						const isMine = table.assignedWaiter === currentWaiter;
						const isTakenByOther = Boolean(table.assignedWaiter) && !isMine;
						const canEditGuests = isMine || !table.assignedWaiter;

						return (
							<article
								key={table.id}
								className={`table-card ${isMine ? 'mine' : ''} ${isTakenByOther ? 'taken' : ''}`}
							>
								<div className="table-number d-flex justify-content-between align-items-center mb-2">
									<span>Table {table.tableNumber}</span>
									<span className={`badge ${STATE_COLOR[table.state]}`} style={STATE_STYLE[table.state]}>
										{table.state}
									</span>
								</div>
								<div className="table-info">
									<span>{table.seatedGuests} guests</span>
									<span>Capacity {table.capacity}</span>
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
										<button type="button" className="btn btn-primary btn-sm" onClick={() => assignToMe(table.id)}>
											Assign to me
										</button>
									)}

									{isMine && (
										<button type="button" className="btn btn-outline-secondary btn-sm" onClick={() => unassign(table.id)}>
											Release
										</button>
									)}

									{isTakenByOther && (
										<button type="button" className="btn btn-outline-secondary btn-sm" disabled>
											Taken
										</button>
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
