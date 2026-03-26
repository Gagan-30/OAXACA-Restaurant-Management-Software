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
}

interface TableStatusGridProps {
    tables: TableStatus[];
    onRefresh?: () => Promise<void>;
}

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

const TableStatusGrid: React.FC<TableStatusGridProps> = ({ tables, onRefresh }) => {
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
                                <strong>Guests:</strong> {table.guests}
                            </div>
                        </div>
                        <div className="table-card-footer">
                            <small className="text-muted">ID: {table.id}</small>
                        </div>
                    </div>
                ))}
            </div>
        </div>
    );
};

export default TableStatusGrid;