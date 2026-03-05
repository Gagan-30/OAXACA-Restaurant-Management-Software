import {useEffect, useState } from 'react';
import { Card, Container, Row, Col} from 'react-bootstrap';
import {getStoredUser, type AuthUser} from "../services/httpAuth.ts";
import SideNav from '../components/layout/SideNav';
import Header from '../components/layout/Header';
import './CustomerMenuPage.css';


const ProfilePage = () => {
    const [userInfo, setUserInfo] = useState<AuthUser | null>(null);

    useEffect(() => {
        const user = getStoredUser();
        setUserInfo(user);
    }, []);
    if (!userInfo) {
        return (
            <div className="customer-menu-page">
                <SideNav />
                <main className="customer-menu-content bg-light d-flex justify-content-center align-items-center">
                    <h4>Loading profile...</h4>
                </main>
            </div>
        )
    }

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
                                    <h3 className="mb-0">{userInfo.name}</h3>
                                    <p className="text-white-50 mb-0">@{userInfo.username}</p>
                                </Card.Header>

                                <Card.Body className="p-4">
                                    {/* Staff ID Section */}
                                    <div className="d-flex align-items-center mb-4 border-bottom pb-3">
                                        <div className="bg-light rounded p-3 me-3 text-primary">
                                            <i className="bi bi-person-vcard fs-4"></i>
                                        </div>
                                        <div>
                                            <p className="text-muted mb-0 fw-semibold text-uppercase" style={{ fontSize: '0.85rem' }}>Staff ID</p>
                                            <h5 className="mb-0 fw-bold">EMP-{userInfo.staffId}</h5>
                                        </div>
                                    </div>

                                    {/* Role Section */}
                                    <div className="d-flex align-items-center">
                                        <div className="bg-light rounded p-3 me-3 text-success">
                                            <i className="bi bi-shield-lock fs-4"></i>
                                        </div>
                                        <div>
                                            <p className="text-muted mb-0 fw-semibold text-uppercase" style={{ fontSize: '0.85rem' }}>Assigned Role</p>
                                            <h5 className="mb-0 fw-bold text-uppercase">{userInfo.role}</h5>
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