import { useEffect, useState } from 'react';
import { getAnalyticsData } from '../../../services/managerService';
import {
    XAxis, YAxis, CartesianGrid, Tooltip, Legend, ResponsiveContainer, BarChart, Bar, Cell, AreaChart, Area
} from 'recharts';
import { Spinner, Card, Row, Col } from 'react-bootstrap';
import './AnalyticsView.css';

const COLORS = ['#6366f1', '#10b981', '#f59e0b', '#ef4444', '#8b5cf6', '#ec4899'];

const AnalyticsView = () => {
    const [data, setData] = useState<any>(null);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState<string | null>(null);

    useEffect(() => {
        // Fetch analytics data from the server
        const fetchAnalytics = async () => {
            try {
                setLoading(true);
                const analytics = await getAnalyticsData();
                setData(analytics);
            } catch (err) {
                setError('Failed to load chart data. Please try again.');
            } finally {
                setLoading(false);
            }
        };

        fetchAnalytics();
    }, []);

    // Show loading spinner while fetching data
    if (loading) {
        return (
            <div className="d-flex justify-content-center align-items-center py-5">
                <Spinner animation="border" variant="primary" />
            </div>
        );
    }

    if (error || !data) {
        return <p className="text-danger">{error || 'No data available.'}</p>;
    }

    const totalRevenue = data.dailyStats.reduce((acc: number, d: any) => acc + d.revenue, 0);
    const totalProfit = data.dailyStats.reduce((acc: number, d: any) => acc + d.profit, 0);

    return (
        <div className="analytics-view">
            <Row className="mb-4">
                <Col md={6}>
                    <Card className="summary-card gold-grad h-100">
                        <Card.Body>
                            <Card.Subtitle>Total Revenue (All Time)</Card.Subtitle>
                            <Card.Title>£{totalRevenue.toFixed(2)}</Card.Title>
                        </Card.Body>
                    </Card>
                </Col>
                <Col md={6}>
                    <Card className="summary-card emerald-grad h-100">
                        <Card.Body>
                            <Card.Subtitle>Total Profit (All Time)</Card.Subtitle>
                            <Card.Title>£{totalProfit.toFixed(2)}</Card.Title>
                        </Card.Body>
                    </Card>
                </Col>
            </Row>

            <Card className="chart-card mb-4">
                <Card.Body>
                    <Card.Title className="mb-4">Revenue vs Profit Trend</Card.Title>
                    <div className="chart-container">
                        <ResponsiveContainer width="100%" height={400}>
                            <AreaChart data={data.dailyStats}>
                                <defs>
                                    <linearGradient id="colorRevenue" x1="0" y1="0" x2="0" y2="1">
                                        <stop offset="5%" stopColor="#6366f1" stopOpacity={0.8} />
                                        <stop offset="95%" stopColor="#6366f1" stopOpacity={0} />
                                    </linearGradient>
                                    <linearGradient id="colorProfit" x1="0" y1="0" x2="0" y2="1">
                                        <stop offset="5%" stopColor="#10b981" stopOpacity={0.8} />
                                        <stop offset="95%" stopColor="#10b981" stopOpacity={0} />
                                    </linearGradient>
                                </defs>
                                <CartesianGrid strokeDasharray="3 3" stroke="#f1f5f9" vertical={false} />
                                <XAxis
                                    dataKey="date"
                                    stroke="#94a3b8"
                                    fontSize={12}
                                    tickLine={false}
                                    axisLine={false}
                                />
                                <YAxis
                                    stroke="#94a3b8"
                                    fontSize={12}
                                    tickLine={false}
                                    axisLine={false}
                                    tickFormatter={(val) => `£${Number(val).toFixed(2)}`}
                                />
                                <Tooltip
                                    contentStyle={{ borderRadius: '12px', border: 'none', boxShadow: '0 4px 12px rgba(0,0,0,0.1)' }}
                                    formatter={(val: any) => [`£${Number(val).toFixed(2)}`, '']}
                                />
                                <Legend />
                                <Area type="monotone" dataKey="revenue" stroke="#6366f1" fillOpacity={1} fill="url(#colorRevenue)" strokeWidth={3} name="Revenue" />
                                <Area type="monotone" dataKey="profit" stroke="#10b981" fillOpacity={1} fill="url(#colorProfit)" strokeWidth={3} name="Profit" />
                            </AreaChart>
                        </ResponsiveContainer>
                    </div>
                </Card.Body>
            </Card>

            <Row>
                <Col lg={6}>
                    <Card className="chart-card h-100">
                        <Card.Body>
                            <Card.Title className="mb-4">Profit by Category</Card.Title>
                            <div className="chart-container">
                                <ResponsiveContainer width="100%" height={300}>
                                    <BarChart data={data.categoryStats}>
                                        <CartesianGrid strokeDasharray="3 3" vertical={false} stroke="#f1f5f9" />
                                        <XAxis dataKey="category" stroke="#94a3b8" fontSize={11} tickLine={false} axisLine={false} />
                                        <YAxis stroke="#94a3b8" fontSize={11} tickLine={false} axisLine={false} tickFormatter={(val) => `£${Number(val).toFixed(2)}`} />
                                        <Tooltip cursor={{ fill: 'transparent' }} contentStyle={{ borderRadius: '10px', border: 'none' }} formatter={(val: any) => [`£${Number(val).toFixed(2)}`, 'Profit']} />
                                        <Bar dataKey="profit" name="Profit" radius={[8, 8, 0, 0]}>
                                            {data.categoryStats.map((_: any, index: number) => (
                                                <Cell key={`cell-${index}`} fill={COLORS[index % COLORS.length]} />
                                            ))}
                                        </Bar>
                                    </BarChart>
                                </ResponsiveContainer>
                            </div>
                        </Card.Body>
                    </Card>
                </Col>
                <Col lg={6}>
                    <Card className="chart-card h-100">
                        <Card.Body>
                            <Card.Title className="mb-4">Top 10 Profitable Items</Card.Title>
                            <div className="chart-container">
                                <ResponsiveContainer width="100%" height={300}>
                                    <BarChart layout="vertical" data={data.topItems}>
                                        <CartesianGrid strokeDasharray="3 3" horizontal={false} stroke="#f1f5f9" />
                                        <XAxis type="number" stroke="#94a3b8" fontSize={11} tickLine={false} axisLine={false} tickFormatter={(val) => `£${Number(val).toFixed(2)}`} />
                                        <YAxis dataKey="name" type="category" stroke="#94a3b8" fontSize={10} width={100} tickLine={false} axisLine={false} />
                                        <Tooltip contentStyle={{ borderRadius: '10px', border: 'none' }} formatter={(val: any) => [`£${Number(val).toFixed(2)}`, 'Profit']} />
                                        <Bar dataKey="profit" name="Unit Profit" fill="#8b5cf6" radius={[0, 8, 8, 0]} />
                                    </BarChart>
                                </ResponsiveContainer>
                            </div>
                        </Card.Body>
                    </Card>
                </Col>
            </Row>
        </div>
    );
};

export default AnalyticsView;
