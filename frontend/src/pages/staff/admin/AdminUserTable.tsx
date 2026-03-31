import { Table, Button, Card, Modal, Form, Spinner } from 'react-bootstrap';
import { type AdminUser, deleteUser, fetchUsers, updateUserPassword, updateUserRole, updateUserDetails } from '../../../services/userService';
import { useEffect, useState } from "react";
import { useNotification } from '../../../contexts/NotificationContext';

const AdminUserTable = () => {
    const [users, setUsers] = useState<AdminUser[]>([]);
    const [loading, setLoading] = useState(false);
    const [processing, setProcessing] = useState(false);

    const [selectedUser, setSelectedUser] = useState<AdminUser | null>(null);
    const [showDeleteModal, setShowDeleteModal] = useState(false);
    const [showPasswordModal, setShowPasswordModal] = useState(false);
    const [showRoleModal, setShowRoleModal] = useState(false);
    const [showEditModal, setShowEditModal] = useState(false);
    const [newPassword, setNewPassword] = useState('');
    const [newRole, setNewRole] = useState('');
    const [editName, setEditName] = useState('');
    const [editUsername, setEditUsername] = useState('');
    const { showToast } = useNotification();

    useEffect(() => {
        loadUsers();
    }, []);

    const loadUsers = async () => {
        setLoading(true);
        try {
            const data = await fetchUsers();
            setUsers(data);
        } catch (error) {
            console.error("Failed to fetch users:", error);
        } finally {
            setLoading(false);
        }
    };

    const handleDeleteClick = (user: AdminUser) => {
        setSelectedUser(user);
        setShowDeleteModal(true);
    };

    const confirmDelete = async () => {
        if (!selectedUser) return;
        setProcessing(true);
        try {
            await deleteUser(selectedUser.id);
            setUsers(users.filter(u => u.id !== selectedUser.id));
            setShowDeleteModal(false);
            showToast('Success', 'User deleted successfully', 'success');
        } catch (error) {
            showToast('Error', "Failed to delete user", 'danger');
            console.error(error);
        } finally {
            setProcessing(false);
            setSelectedUser(null);
        }
    };

    const handlePasswordClick = (user: AdminUser) => {
        setSelectedUser(user);
        setNewPassword('');
        setShowPasswordModal(true);
    };

    const confirmPasswordChange = async () => {
        if (!selectedUser || !newPassword.trim()) return;
        setProcessing(true);
        try {
            await updateUserPassword(selectedUser.id, newPassword);

            // SUCCESS: Close the modal and clear the user
            setShowPasswordModal(false);
            setSelectedUser(null);
            showToast('Success', `Password successfully updated for ${selectedUser.name}!`, 'success');
        } catch (error: any) {
            // ERROR: Show the toast, but leave the modal open so they can try again!
            const errorMessage = error.response?.data || "Failed to update password.";
            showToast('Error', errorMessage, 'danger');
        } finally {
            // Always turn off the "Updating..." loading spinner
            setProcessing(false);
        }
    };

    const handleRoleClick = (user: AdminUser) => {
        setSelectedUser(user);
        setNewRole(user.role);
        setShowRoleModal(true);
    };

    const confirmRoleChange = async () => {
        if (!selectedUser || !newRole.trim()) return;
        setProcessing(true);
        try {
            await updateUserRole(selectedUser.id, newRole);
            setUsers(users.map(u => u.id === selectedUser.id ? { ...u, role: newRole } : u));
            setShowRoleModal(false);
            showToast('Success', `Role successfully updated for ${selectedUser.name}!`, 'success');
        } catch (error) {
            showToast('Error', "Failed to update role. Check console for details.", 'danger');
            console.error(error);
        } finally {
            setProcessing(false);
            setSelectedUser(null);
        }
    };

    const handleEditClick = (user: AdminUser) => {
        setSelectedUser(user);
        setEditName(user.name);
        setEditUsername(user.username);
        setShowEditModal(true);
    };

    const confirmEdit = async () => {
        if (!selectedUser || !editName.trim() || !editUsername.trim()) return;
        setProcessing(true);
        try {
            await updateUserDetails(selectedUser.id, editName, editUsername);
            setUsers(users.map(u => u.id === selectedUser.id ? { ...u, name: editName, username: editUsername } : u));
            setShowEditModal(false);
            showToast('Success', `Details successfully updated for ${editName}!`, 'success');
        } catch (error: any) {
            showToast('Error', error.message || "Failed to update user details.", 'danger');
            console.error(error);
        } finally {
            setProcessing(false);
            setSelectedUser(null);
        }
    };

    const getRoleBadgeStyle = (role: string) => {
        switch (role.toUpperCase()) {
            case 'ADMIN':
                return { backgroundColor: '#fd7e14', color: 'white' };
            case 'KITCHEN':
                return { backgroundColor: '#0d6efd', color: 'white' };
            case 'WAITER':
                return { backgroundColor: '#198754', color: 'white' };
            case 'MANAGER':
                return { backgroundColor: '#6f42c1', color: 'white' };
            default:
                return { backgroundColor: '#6c757d', color: 'white' };
        }
    };

    return (
        <>
            <Card className="border-0 shadow-sm mt-4">
                <Card.Body className="p-0">
                    {loading ? (
                        <div className="d-flex justify-content-center py-5">
                            <Spinner animation="border" variant="primary" />
                        </div>
                    ) : (
                        <Table hover responsive className="mb-0 align-middle">
                            <thead className="bg-light text-muted" style={{ fontSize: '0.85rem', textTransform: 'uppercase' }}>
                                <tr>
                                    <th className="py-3 px-4 border-0">Name</th>
                                    <th className="py-3 px-4 border-0">Role</th>
                                    <th className="py-3 px-4 border-0 text-end">Actions</th>
                                </tr>
                            </thead>
                            <tbody>
                                {users.map((user) => (
                                    <tr key={user.id} className="border-bottom">
                                        <td className="py-3 px-4">
                                            <div className="d-flex align-items-center">
                                                <img
                                                    src="/profile-picture.jpg"
                                                    alt="User Avatar"
                                                    className="rounded-circle me-3"
                                                    style={{ width: '40px', height: '40px', objectFit: 'cover', border: '1px solid #dee2e6' }}
                                                    onError={(e) => {
                                                        e.currentTarget.src = "https://i.pinimg.com/736x/2c/47/d5/2c47d5dd5b532f83bb55c4cd6f5bd1ef.jpg";
                                                    }}
                                                />
                                                <div>
                                                    <div className="fw-bold text-dark">{user.name}</div>
                                                    <div className="text-muted" style={{ fontSize: '0.85rem' }}>{user.username}</div>
                                                </div>
                                            </div>
                                        </td>
                                        <td className="py-3 px-4">
                                            <span
                                                className="badge px-3 py-2 rounded-pill fw-semibold shadow-sm"
                                                style={{ ...getRoleBadgeStyle(user.role), letterSpacing: '0.5px' }}
                                            >
                                                {user.role}
                                            </span>
                                        </td>
                                        <td className="py-3 px-4 text-end">
                                            <div className="d-flex justify-content-end gap-3">
                                                <Button
                                                    variant="link"
                                                    className="text-decoration-none text-muted p-0 d-flex align-items-center gap-1"
                                                    onClick={() => handleEditClick(user)}
                                                >
                                                    <i className="bi bi-pencil"></i> Edit
                                                </Button>
                                                <Button
                                                    variant="link"
                                                    className="text-decoration-none text-primary p-0 d-flex align-items-center gap-1"
                                                    onClick={() => handlePasswordClick(user)}
                                                >
                                                    <i className="bi bi-key"></i> Change Password
                                                </Button>
                                                <Button
                                                    variant="link"
                                                    className="text-decoration-none text-success p-0 d-flex align-items-center gap-1"
                                                    onClick={() => handleRoleClick(user)}
                                                >
                                                    <i className="bi bi-person-badge"></i> Change Role
                                                </Button>
                                                <Button
                                                    variant="link"
                                                    className="text-decoration-none text-danger p-0 d-flex align-items-center gap-1"
                                                    onClick={() => handleDeleteClick(user)}
                                                >
                                                    <i className="bi bi-trash"></i> Delete
                                                </Button>
                                            </div>
                                        </td>
                                    </tr>
                                ))}
                            </tbody>
                        </Table>
                    )}
                </Card.Body>
            </Card>

            <Modal show={showPasswordModal} onHide={() => setShowPasswordModal(false)} centered>
                <Modal.Header closeButton>
                    <Modal.Title>Change Password</Modal.Title>
                </Modal.Header>
                <Modal.Body>
                    <p>Enter a new password for <strong>{selectedUser?.name}</strong> (@{selectedUser?.username}).</p>
                    <Form.Group>
                        <Form.Label>New Password</Form.Label>
                        <Form.Control
                            type="password"
                            placeholder="Min. 8 characters"
                            value={newPassword}
                            onChange={(e) => setNewPassword(e.target.value)}
                            autoFocus
                        />
                    </Form.Group>
                </Modal.Body>
                <Modal.Footer>
                    <Button variant="secondary" onClick={() => setShowPasswordModal(false)} disabled={processing}>
                        Cancel
                    </Button>
                    <Button variant="primary" onClick={confirmPasswordChange} disabled={!newPassword.trim() || processing}>
                        {processing ? 'Updating...' : 'Save Password'}
                    </Button>
                </Modal.Footer>
            </Modal>

            <Modal show={showDeleteModal} onHide={() => setShowDeleteModal(false)} centered>
                <Modal.Header closeButton>
                    <Modal.Title className="text-danger">Confirm Deletion</Modal.Title>
                </Modal.Header>
                <Modal.Body>
                    <p>Are you sure you want to completely delete the account for <strong>{selectedUser?.name}</strong>?</p>
                    <p className="text-muted small mb-0">This action cannot be undone.</p>
                </Modal.Body>
                <Modal.Footer>
                    <Button variant="secondary" onClick={() => setShowDeleteModal(false)} disabled={processing}>
                        Cancel
                    </Button>
                    <Button variant="danger" onClick={confirmDelete} disabled={processing}>
                        {processing ? 'Deleting...' : 'Yes, Delete User'}
                    </Button>
                </Modal.Footer>
            </Modal>

            <Modal show={showRoleModal} onHide={() => setShowRoleModal(false)} centered>
                <Modal.Header closeButton>
                    <Modal.Title>Change User Role</Modal.Title>
                </Modal.Header>
                <Modal.Body>
                    <p>Select a new role for <strong>{selectedUser?.name}</strong> (@{selectedUser?.username}).</p>
                    <Form.Group>
                        <Form.Label>Role</Form.Label>
                        <Form.Select
                            value={newRole}
                            onChange={(e) => setNewRole(e.target.value)}
                            autoFocus
                        >
                            <option value="ADMIN">ADMIN</option>
                            <option value="WAITER">WAITER</option>
                            <option value="KITCHEN">KITCHEN</option>
                            <option value="MANAGER">MANAGER</option>
                            <option value="CUSTOMER">CUSTOMER</option>
                        </Form.Select>
                    </Form.Group>
                </Modal.Body>
                <Modal.Footer>
                    <Button variant="secondary" onClick={() => setShowRoleModal(false)} disabled={processing}>
                        Cancel
                    </Button>
                    <Button variant="primary" onClick={confirmRoleChange} disabled={!newRole || processing}>
                        {processing ? 'Updating...' : 'Save Role'}
                    </Button>
                </Modal.Footer>
            </Modal>

            <Modal show={showEditModal} onHide={() => setShowEditModal(false)} centered>
                <Modal.Header closeButton>
                    <Modal.Title>Edit User Details</Modal.Title>
                </Modal.Header>
                <Modal.Body>
                    <Form.Group className="mb-3">
                        <Form.Label>Full Name</Form.Label>
                        <Form.Control
                            type="text"
                            placeholder="Enter full name"
                            value={editName}
                            onChange={(e) => setEditName(e.target.value)}
                            autoFocus
                        />
                    </Form.Group>
                    <Form.Group>
                        <Form.Label>Username</Form.Label>
                        <Form.Control
                            type="text"
                            placeholder="Enter username"
                            value={editUsername}
                            onChange={(e) => setEditUsername(e.target.value)}
                        />
                    </Form.Group>
                </Modal.Body>
                <Modal.Footer>
                    <Button variant="secondary" onClick={() => setShowEditModal(false)} disabled={processing}>
                        Cancel
                    </Button>
                    <Button variant="primary" onClick={confirmEdit} disabled={!editName.trim() || !editUsername.trim() || processing}>
                        {processing ? 'Saving...' : 'Save Changes'}
                    </Button>
                </Modal.Footer>
            </Modal>
        </>
    );
};

export default AdminUserTable;