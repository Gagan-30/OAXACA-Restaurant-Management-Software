import React, { useEffect, useState } from 'react';
import { TrophyFill } from 'react-bootstrap-icons';
import { getStaffMembers } from '../../../services/managerService';
import type { StaffMember } from '../../../services/managerService';
import './StaffManagementPage.css';

const StaffManagementList: React.FC = () => {
    const [staff, setStaff] = useState<StaffMember[]>([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState<string | null>(null);

    // Fetch staff members
    const fetchStaff = async () => {
        setLoading(true);
        try {
            const data = await getStaffMembers();
            setStaff(data);
            setError(null);
        } catch (err) {
            console.error('Failed to fetch staff:', err);
            setError('Failed to load employee data.');
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        void fetchStaff();
    }, []);

    // Get role color
    const getRoleColor = (role: string) => {
        switch (role.toUpperCase()) {
            case 'MANAGER': return '#f59e0b';
            case 'ADMIN': return '#ef4444';
            case 'WAITER': return '#3b82f6';
            case 'KITCHEN': return '#10b981';
            default: return '#6b7280';
        }
    };

    const [filterRole, setFilterRole] = useState<string>('ALL');
    const [searchTerm, setSearchTerm] = useState<string>('');

    // Filter staff by role and search term
    const filteredStaff = staff.filter(m => {
        const matchesRole = filterRole === 'ALL' || m.role.toUpperCase() === filterRole;
        const matchesSearch = m.name.toLowerCase().includes(searchTerm.toLowerCase());
        return matchesRole && matchesSearch;
    });
    const sortedStaff = [...staff].sort((a, b) => b.salesCount - a.salesCount);
    const topPerformerId = sortedStaff[0]?.id;

    const roleBrk = staff.reduce((acc: Record<string, number>, curr: StaffMember) => {
        const r = curr.role.toUpperCase();
        acc[r] = (acc[r] || 0) + 1;
        return acc;
    }, {});

    return (
        <div className="staff-mgmt-container">
            {error && (
                <div className="alert alert-danger mb-4 rounded-4 border-0 shadow-sm">
                    {error}
                </div>
            )}

            <div className="stats-grid mb-4">
                <div className="stat-card shadow-sm">
                    <div className="stat-value">{staff.length}</div>
                    <div className="stat-label">Total Staff</div>
                </div>
                <div className="stat-card shadow-sm role-breakdown-card">
                    <div className="role-stats-mini">
                        {Object.entries(roleBrk).map(([role, count]) => (
                            <div key={role} className="role-stat-item">
                                <span className={`role-dot ${role.toLowerCase()}`}></span>
                                <strong>{count}</strong> {role.toLowerCase()}s
                            </div>
                        ))}
                    </div>
                    <div className="stat-label">Team Composition</div>
                </div>
                <div className="stat-card shadow-sm highlights-card">
                    <div className="d-flex w-100 justify-content-around">
                        <div className="text-center">
                            <div className="stat-value">
                                £{staff.reduce((acc: number, curr: StaffMember) => acc + curr.totalRevenue, 0).toFixed(2)}
                            </div>
                            <div className="stat-label">Total Revenue</div>
                        </div>
                        <div className="vr mx-3"></div>
                        <div className="text-center">
                            <div className="stat-value text-success">
                                £{staff.reduce((acc: number, curr: StaffMember) => acc + curr.totalProfit, 0).toFixed(2)}
                            </div>
                            <div className="stat-label">Total Profit</div>
                        </div>
                    </div>
                </div>
            </div>

            <div className="table-controls mb-3 d-flex justify-content-between align-items-center">
                <h4 className="m-0 fw-bold">Active Staff List</h4>
                <div className="d-flex gap-2">
                    <input
                        type="text"
                        className="form-control border-0 shadow-sm rounded-pill px-3"
                        placeholder="Search by name..."
                        style={{ width: '240px', backgroundColor: 'white' }}
                        value={searchTerm}
                        onChange={(e) => setSearchTerm(e.target.value)}
                    />
                    <select
                        className="form-select border-0 shadow-sm rounded-pill px-3"
                        style={{ width: '180px', backgroundColor: 'white' }}
                        value={filterRole}
                        onChange={(e) => setFilterRole(e.target.value)}
                    >
                        <option value="ALL">All Roles</option>
                        <option value="WAITER">Waiters</option>
                        <option value="KITCHEN">Kitchen</option>
                        <option value="MANAGER">Managers</option>
                        <option value="ADMIN">Admins</option>
                    </select>
                </div>
            </div>

            <div className="staff-table-container shadow-sm">
                <table className="staff-table">
                    <thead>
                        <tr>
                            <th>Staff Member</th>
                            <th>Role</th>
                            <th>Orders</th>
                            <th>Revenue</th>
                            <th>Profit</th>
                            <th>Margin</th>
                            <th style={{ width: '150px' }}>Contribution</th>
                        </tr>
                    </thead>
                    <tbody>
                        {loading ? (
                            <tr>
                                <td colSpan={7} className="text-center py-5">
                                    <div className="spinner-border text-primary" role="status">
                                        <span className="visually-hidden">Loading...</span>
                                    </div>
                                </td>
                            </tr>
                        ) : filteredStaff.length === 0 ? (
                            <tr>
                                <td colSpan={7} className="text-center py-5 text-muted">
                                    No staff members found matching filter.
                                </td>
                            </tr>
                        ) : (
                            filteredStaff.map((member: StaffMember) => (
                                <tr key={member.id} className={member.id === topPerformerId ? 'top-performer-row' : ''}>
                                    <td className="fw-semibold">
                                        <div className="d-flex align-items-center">
                                            {member.name}
                                            {member.id === topPerformerId && (
                                                <span className="ms-2 badge bg-warning text-dark rounded-pill" style={{ fontSize: '0.65rem' }}><TrophyFill size={10} className="me-1" /> BEST</span>
                                            )}
                                        </div>
                                        <div className="text-muted small">@{member.username}</div>
                                    </td>
                                    <td>
                                        <span
                                            className="role-badge"
                                            style={{ backgroundColor: `${getRoleColor(member.role)}20`, color: getRoleColor(member.role) }}
                                        >
                                            {member.role}
                                        </span>
                                    </td>
                                    <td className="fw-bold">{member.salesCount}</td>
                                    <td className="fw-bold">£{member.totalRevenue.toFixed(2)}</td>
                                    <td className="text-success fw-bold">£{member.totalProfit.toFixed(2)}</td>
                                    <td className="text-muted">
                                        {member.totalRevenue > 0 ? ((member.totalProfit / member.totalRevenue) * 100).toFixed(1) : '0.0'}%
                                    </td>
                                    <td>
                                        <div className="sales-meter-container">
                                            <div className="sales-bar">
                                                <div
                                                    className="sales-fill"
                                                    style={{ width: `${Math.min(100, (member.salesCount / 50) * 100)}%` }}
                                                />
                                            </div>
                                        </div>
                                    </td>
                                </tr>
                            ))
                        )}
                    </tbody>
                </table>
            </div>
        </div>
    );
};

export default StaffManagementList;
