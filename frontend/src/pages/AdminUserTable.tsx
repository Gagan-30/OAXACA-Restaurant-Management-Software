import { Table, Badge, Button, Card } from 'react-bootstrap';
import type { AdminUser } from '../services/userService';

// --- DUMMY DATA  ---
const DUMMY_USERS: AdminUser[] = [
    { id: 1, name: 'Gagan Ghatahora', username: 'Gagan30', role: 'WAITER' },
    { id: 2, name: 'Bilal Khan', username: 'BKhan', role: 'ADMIN' },
    { id: 3, name: 'Faheem Miah', username: 'FaheemM123', role: 'KITCHEN' },
    { id: 4, name: 'Lalo Salamanca', username: 'lalo', role: 'WAITER' }
];

const AdminUserTable = () => {

    const getRoleBadgeColor = (role: string) => {
        switch (role.toUpperCase()) {
            case 'ADMIN': return 'danger';
            case 'KITCHEN': return 'warning';
            case 'WAITER': return 'success';
            default: return 'secondary';
        }
    };

    return (
        <Card className="border-0 shadow-sm mt-4">
            <Card.Body className="p-0">
                <Table hover responsive className="mb-0 align-middle">
                    <thead className="bg-light text-muted" style={{ fontSize: '0.85rem', textTransform: 'uppercase' }}>
                    <tr>
                        <th className="py-3 px-4 border-0">Name</th>
                        <th className="py-3 px-4 border-0">Role</th>
                        <th className="py-3 px-4 border-0 text-end">Actions</th>
                    </tr>
                    </thead>
                    <tbody>
                    {DUMMY_USERS.map((user) => (
                        <tr key={user.id} className="border-bottom">
                            {/* Name & Username Column */}
                            <td className="py-3 px-4">
                                <div className="d-flex align-items-center">
                                    <div className="bg-light rounded-circle d-flex justify-content-center align-items-center text-secondary me-3" style={{ width: '40px', height: '40px' }}>
                                        <i className="bi bi-person-fill fs-5"></i>
                                    </div>
                                    <div>
                                        <div className="fw-bold text-dark">{user.name}</div>
                                        <div className="text-muted" style={{ fontSize: '0.85rem' }}>{user.username}</div>
                                    </div>
                                </div>
                            </td>

                            {/* Role Badge Column */}
                            <td className="py-3 px-4">
                                <Badge
                                    bg={getRoleBadgeColor(user.role)}
                                    className="px-3 py-2 rounded-pill fw-normal"
                                    style={{ letterSpacing: '0.5px' }}
                                >
                                    {user.role}
                                </Badge>
                            </td>

                            {/* Actions Column */}
                            <td className="py-3 px-4 text-end">
                                <div className="d-flex justify-content-end gap-3">
                                    <Button
                                        variant="link"
                                        className="text-decoration-none text-primary p-0 d-flex align-items-center gap-1"
                                        onClick={() => console.log(`Change password clicked for ${user.id}`)}
                                    >
                                        <i className="bi bi-key"></i> Change Password
                                    </Button>

                                    <Button
                                        variant="link"
                                        className="text-decoration-none text-secondary p-0 d-flex align-items-center gap-1"
                                        onClick={() => console.log(`Delete clicked for ${user.id}`)}
                                    >
                                        <i className="bi bi-trash"></i> Delete
                                    </Button>
                                </div>
                            </td>
                        </tr>
                    ))}
                    </tbody>
                </Table>
            </Card.Body>
        </Card>
    );
};

export default AdminUserTable;