import React, { useEffect, useState } from 'react';
import { Card, Container, Row, Col } from 'react-bootstrap';
import SideNav from '../components/layout/SideNav';
import Header from '../components/layout/Header';
import './CustomerMenuPage.css';

const ProfilePage = () => {
    const [staffId, setStaffId] = useState<string>('Loading...');
    const [role, setRole] = useState<string>('Loading...');

    useEffect(() => {
        const storedId = localStorage.getItem('staffId') || 'EMP-1042';
        const storedRole = localStorage.getItem('role') || 'WAITER';

        setStaffId(storedId);
        setRole(storedRole);
    }, []);

    return (
        <div className="customer-menu-page">
            {/* Sidebar Navigation */}
            <SideNav />

            {/* Main Content Area */}
            <main className="customer-menu-content bg-light">
                <Header title="Profile" subtitle="View your account information" />

                <Container className="mt-5">
                    <Row className="justify-content-center">
                        <Col md={8} lg={6}>
                            <Card className="shadow-sm border-0 rounded-3">
                                <Card.Header className="bg-primary text-white text-center py-4">
                                    <div className="display-1 mb-2">
                                        <i className="bi bi-person-circle"></i>
                                    </div>
                                    <h3 className="mb-0">Staff Profile</h3>
                                </Card.Header>

                                <Card.Body className="p-4">
                                    {/* Staff ID Section */}
                                    <div className="d-flex align-items-center mb-4 border-bottom pb-3">
                                        <div className="bg-light rounded p-3 me-3 text-primary">
                                            <i className="bi bi-person-vcard fs-4"></i>
                                        </div>
                                        <div>
                                            <p className="text-muted mb-0 fw-semibold text-uppercase" style={{ fontSize: '0.85rem' }}>Staff ID</p>
                                            <h5 className="mb-0 fw-bold">{staffId}</h5>
                                        </div>
                                    </div>

                                    {/* Role Section */}
                                    <div className="d-flex align-items-center">
                                        <div className="bg-light rounded p-3 me-3 text-success">
                                            <i className="bi bi-shield-lock fs-4"></i>
                                        </div>
                                        <div>
                                            <p className="text-muted mb-0 fw-semibold text-uppercase" style={{ fontSize: '0.85rem' }}>Assigned Role</p>
                                            <h5 className="mb-0 fw-bold text-uppercase">{role}</h5>
                                        </div>
                                    </div>
                                </Card.Body>
                            </Card>
                        </Col>
                    </Row>
                </Container>
            </main>
        </div>
    );
};

export default ProfilePage;