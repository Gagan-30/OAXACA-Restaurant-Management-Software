import React from 'react';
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
    capacity: number;
    assignedWaiter?: string;
}

interface TableStatusGridProps {
    tables: TableStatus[];
    onRefresh?: () => Promise<void>;
    onCreate?: () => Promise<void>;
    onEdit?: (id: number, currentCap: number) => Promise<void>;
    onDelete?: (id: number) => Promise<void>;
}

// Map table states to CSS classes for styling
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

const TableStatusGrid: React.FC<TableStatusGridProps> = ({ tables, onRefresh, onCreate, onEdit, onDelete }) => {
    const [searchTerm, setSearchTerm] = React.useState('');

    const filteredTables = tables.filter(t =>
        t.name.toLowerCase().includes(searchTerm.toLowerCase()) ||
        t.state.toLowerCase().includes(searchTerm.toLowerCase())
    );

    return (
        <div className="table-status-container">
            <div className="table-grid-header">
                <div className="table-legend">
                    {Object.keys(STATE_COLOR).slice(0, 5).map(state => (
                        <div key={state} className="legend-item">
                            <div className={`legend-dot ${STATE_COLOR[state as TableState]}`}
                                style={{ backgroundColor: `var(--status-${STATE_COLOR[state as TableState]})` }} />
                            <span>{state}</span>
                        </div>
                    ))}
                </div>
                <div className="status-grid-controls">
                    <input
                        type="text"
                        placeholder="Search tables..."
                        className="table-search-input"
                        value={searchTerm}
                        onChange={(e) => setSearchTerm(e.target.value)}
                    />
                    {onCreate && (
                        <button className="btn btn-success btn-sm" onClick={onCreate}>
                            + Add Table
                        </button>
                    )}
                    {onRefresh && (
                        <button className="btn btn-outline-primary btn-sm" onClick={onRefresh}>
                            Refresh
                        </button>
                    )}
                </div>
            </div>

            <div className="table-status-grid">
                {filteredTables.map((table) => (
                    <div key={table.id} className={`table-card ${STATE_COLOR[table.state]}`}>
                        <div className="table-card-header">
                            <span className="table-number">{table.name}</span>
                            <span className="table-status-badge">{table.state}</span>
                        </div>
                        <div className="table-card-body">
                            <div className="table-info-item">
                                <strong>Guests:</strong> {table.guests} / {table.capacity}
                            </div>
                            <div className="table-info-item">
                                <strong>Waiter:</strong> {table.assignedWaiter || 'None'}
                            </div>
                        </div>
                        <div className="table-card-footer">
                            <small className="text-muted">Table ID: {table.id}</small>
                            <div className="card-actions flex-column w-100 mt-2">
                                {onEdit && (
                                    <button
                                        className="btn btn-warning btn-sm w-100 mb-2"
                                        onClick={() => onEdit(table.id, table.capacity)}
                                    >
                                        Edit Capacity
                                    </button>
                                )}
                                {onDelete && (
                                    <button
                                        className="btn btn-danger btn-sm w-100"
                                        onClick={() => onDelete(table.id)}
                                    >
                                        Delete Table
                                    </button>
                                )}
                            </div>
                        </div>
                    </div>
                ))}
            </div>
        </div>
    );
};

export default TableStatusGrid;