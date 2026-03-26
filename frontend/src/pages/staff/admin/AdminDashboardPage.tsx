import AdminUserTable from "./AdminUserTable";
import ServiceRequestList from "./ServiceRequestList";
import OrderStatusList from "./OrderStatusList";

const AdminDashboardPage = () => {
  return (
    <div style={{ padding: "20px" }}>
      <h1>Manager Dashboard</h1>

       <OrderStatusList />
      <ServiceRequestList />
      <AdminUserTable />
    </div>
  );
};

export default AdminDashboardPage;