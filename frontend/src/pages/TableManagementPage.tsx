import { useMemo, useState } from 'react';
import SideNav from '../components/layout/SideNav';
import Header from '../components/layout/Header';
import { getStoredUser } from '../services/httpAuth';
import './TableManagementPage.css';

type TableData = {
	id: number;
	capacity: number;
	seatedGuests: number;
	assignedWaiter?: string;
};

const STORAGE_KEY = 'team28.tableAssignments.v1';

const defaultTables: TableData[] = [
	{ id: 1, capacity: 2, seatedGuests: 2 },
	{ id: 2, capacity: 2, seatedGuests: 1 },
	{ id: 3, capacity: 4, seatedGuests: 3 },
	{ id: 4, capacity: 4, seatedGuests: 2 },
	{ id: 5, capacity: 4, seatedGuests: 4 },
	{ id: 6, capacity: 4, seatedGuests: 2 },
	{ id: 7, capacity: 6, seatedGuests: 5 },
	{ id: 8, capacity: 6, seatedGuests: 4 },
	{ id: 9, capacity: 6, seatedGuests: 2 },
	{ id: 10, capacity: 8, seatedGuests: 6 },
	{ id: 11, capacity: 8, seatedGuests: 7 },
	{ id: 12, capacity: 8, seatedGuests: 3 },
];

const readInitialTables = (): TableData[] => {
	const raw = localStorage.getItem(STORAGE_KEY);
	if (!raw) {
		return defaultTables;
	}

	try {
		const parsed = JSON.parse(raw) as TableData[];
		if (!Array.isArray(parsed) || parsed.length !== 12) {
			return defaultTables;
		}

		return defaultTables.map((table) => {
			const found = parsed.find((saved) => saved.id === table.id);
			if (!found) return table;
			return {
				...table,
				assignedWaiter: found.assignedWaiter,
			};
		});
	} catch {
		return defaultTables;
	}
};

const TableManagementPage = () => {
	const currentWaiter = getStoredUser()?.username || 'waiter';
	const [tables, setTables] = useState<TableData[]>(() => readInitialTables());

	const saveTables = (next: TableData[]) => {
		setTables(next);
		localStorage.setItem(STORAGE_KEY, JSON.stringify(next));
	};

	const assignToMe = (tableId: number) => {
		const next = tables.map((table) =>
			table.id === tableId ? { ...table, assignedWaiter: currentWaiter } : table
		);
		saveTables(next);
	};

	const unassign = (tableId: number) => {
		const next = tables.map((table) =>
			table.id === tableId ? { ...table, assignedWaiter: undefined } : table
		);
		saveTables(next);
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

				<section className="table-grid" aria-label="Restaurant tables">
					{tables.map((table) => {
						const isMine = table.assignedWaiter === currentWaiter;
						const isTakenByOther = Boolean(table.assignedWaiter) && !isMine;

						return (
							<article
								key={table.id}
								className={`table-card ${isMine ? 'mine' : ''} ${isTakenByOther ? 'taken' : ''}`}
							>
								<div className="table-number">Table {table.id}</div>
								<div className="table-info">
									<span>{table.seatedGuests} guests</span>
									<span>Capacity {table.capacity}</span>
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
