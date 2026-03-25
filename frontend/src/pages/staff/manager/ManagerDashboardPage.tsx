import { useState } from 'react';
import './ManagerDashboardPage.css';
import SideNav from '../../../components/layout/SideNav';
import TableStatusGrid from '../../../components/staff/manager/TableStatusGrid';
import type { TableStatus } from '../../../components/staff/manager/TableStatusGrid';

const tabs = [
  'Table Overview',
  'Order Status',
  'Service Requests',
  'Inventory Alerts',
];

const ManagerDashboardPage = () => {
  const [activeTab, setActiveTab] = useState(tabs[0]);

  const sampleTables: TableStatus[] = [
    { id: 1, name: 'Table 1', state: 'Available', guests: 0 },
    { id: 2, name: 'Table 2', state: 'Ordering', guests: 3 },
    { id: 3, name: 'Table 3', state: 'Waiting for Food', guests: 4 },
    { id: 4, name: 'Table 4', state: 'Ready to Pay', guests: 2 },
    { id: 5, name: 'Table 5', state: 'Service Request', guests: 5 },
    { id: 6, name: 'Table 6', state: 'Available', guests: 0 },
    { id: 7, name: 'Table 7', state: 'Ordering', guests: 2 },
  ];

  const renderContent = () => {
    switch (activeTab) {
      case 'Table Overview':
        return <TableStatusGrid tables={sampleTables} />;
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
      <SideNav />

      <main className="manager-dashboard-content">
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
    </main>
    </div>
  );
};

export default ManagerDashboardPage;
