import './TableStatusGrid.css';

export type TableState =
    | 'Available'
    | 'Ordering'
    | 'Waiting for Food'
    | 'Ready to Pay'
    | 'Service Request'
    | 'Occupied'
    | 'Cleaning'
    | 'Reserved';

export interface TableStatus {
    id: number;
    name: string;
    state: TableState;
    guests: number;
}

interface TableStatusGridProps {
    tables: TableStatus[];
    onRefresh?: () => Promise<void>;
}

// Map backend status to our TableState
const STATE_COLOR: Record<TableState, string> = {
    Available: 'available',
    Ordering: 'ordering',
    'Waiting for Food': 'waiting-food',
    'Ready to Pay': 'ready-to-pay',
    'Service Request': 'service-request',
    Occupied: 'ordering',
    Cleaning: 'available',
    Reserved: 'waiting-food',
};

// Map backend status to our TableState
const TableStatusGrid: React.FC<TableStatusGridProps> = ({ tables, onRefresh }) => (
    <div className="table-status-grid">
        <div className="table-status-toolbar">
            {onRefresh && (
                <button type="button" onClick={onRefresh}>
                    Refresh tables
                </button>
            )}
        </div>
        {tables.map((table) => (
            <div key={table.id} className={`table-card ${STATE_COLOR[table.state]}`}>
                <div className="table-card-header">
                    <span>{table.name}</span>
                    <span className="table-card-state">{table.state}</span>
                </div>
                <div className="table-card-body">
                    <span>Guests: {table.guests}</span>
                </div>
            </div>
        ))}
    </div>
);

export default TableStatusGrid;