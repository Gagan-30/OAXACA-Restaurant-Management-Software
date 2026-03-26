import { useState } from 'react';
import './ManagerDashboardPage.css';

const tabs = [
    'Table Overview',
    'Order Status',
    'Service Requests',
    'Inventory Alerts',
];

const ManagerDashboardPage = () => {
    const [activeTab, setActiveTab] = useState(tabs[0]);

    const renderContent = () => {
        switch (activeTab) {
            case 'Table Overview':
                return <p>Table overview details will appear here (real-time data in progress).</p>;
            case 'Order Status':
                return <p>Order status panel content will appear here (real-time data in progress).</p>;
            case 'Service Requests':
                return <p>Service requests panel content will appear here (real-time updates in progress).</p>;
            case 'Inventory Alerts':
                return <p>Inventory alerts panel content will appear here (real-time alerts in progress).</p>;
            default:
                return <p>Select a tab.</p>;
        }
    };

    return (
        <div className="manager-dashboard-page">
            <h1>Manager Dashboard</h1>
            <p>Monitor tables, order status, service requests and inventory in real time.</p>

            <div className="dashboard-tabs">
                {tabs.map((tab) => (
                    <button
                        key={tab}
                        type="button"
                        className={`dashboard-tab ${activeTab === tab ? 'active' : ''}`}
                        onClick={() => setActiveTab(tab)}
                    >
                        {tab}
                    </button>
                ))}
            </div>

            <section className="dashboard-content">
                <h2>{activeTab}</h2>
                {renderContent()}
            </section>
        </div>
    );
};

export default ManagerDashboardPage;
