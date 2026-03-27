import React, { useEffect, useState } from 'react';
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

    const getRoleColor = (role: string) => {
        switch (role.toUpperCase()) {
            case 'MANAGER': return '#f59e0b';
            case 'ADMIN': return '#ef4444';
            case 'WAITER': return '#3b82f6';
            case 'KITCHEN': return '#10b981';
            default: return '#6b7280';
        }
    };

    const sortedStaff = [...staff].sort((a, b) => b.salesCount - a.salesCount);
    const topPerformerId = sortedStaff[0]?.id;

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
                <div className="stat-card shadow-sm">
                    <div className="stat-value">
                        {staff.reduce((acc: number, curr: StaffMember) => acc + curr.salesCount, 0)}
                    </div>
                    <div className="stat-label">Total Sales Fulfilled</div>
                </div>
                <div className="stat-card shadow-sm highlights-card">
                    <div className="stat-value">
                        £{staff.reduce((acc: number, curr: StaffMember) => acc + curr.totalRevenue, 0).toFixed(2)}
                    </div>
                    <div className="stat-label">Total Revenue Generated</div>
                </div>
            </div>

            <div className="staff-table-container shadow-sm">
                <table className="staff-table">
                    <thead>
                        <tr>
                            <th>Staff Member</th>
                            <th>Username</th>
                            <th>Role</th>
                            <th>Orders</th>
                            <th>Revenue</th>
                            <th>Performance</th>
                        </tr>
                    </thead>
                    <tbody>
                        {loading ? (
                            <tr>
                                <td colSpan={6} className="text-center py-5">
                                    <div className="spinner-border text-primary" role="status">
                                        <span className="visually-hidden">Loading...</span>
                                    </div>
                                </td>
                            </tr>
                        ) : staff.length === 0 ? (
                            <tr>
                                <td colSpan={6} className="text-center py-5 text-muted">
                                    No staff members found.
                                </td>
                            </tr>
                        ) : (
                            staff.map((member: StaffMember) => (
                                <tr key={member.id} className={member.id === topPerformerId ? 'top-performer-row' : ''}>
                                    <td className="fw-semibold">
                                        <div className="d-flex align-items-center">
                                            {member.name}
                                            {member.id === topPerformerId && (
                                                <span className="ms-2 badge bg-warning text-dark rounded-pill" style={{fontSize: '0.65rem'}}>🏆 BEST</span>
                                            )}
                                        </div>
                                    </td>
                                    <td className="text-muted">@{member.username}</td>
                                    <td>
                                        <span 
                                            className="role-badge"
                                            style={{ backgroundColor: `${getRoleColor(member.role)}20`, color: getRoleColor(member.role) }}
                                        >
                                            {member.role}
                                        </span>
                                    </td>
                                    <td className="fw-bold">{member.salesCount}</td>
                                    <td className="text-success fw-bold">£{member.totalRevenue.toFixed(2)}</td>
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
