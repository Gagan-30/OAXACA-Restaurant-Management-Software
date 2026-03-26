import AdminUserTable from "./AdminUserTable";
import ServiceRequestList from "./ServiceRequestList";

const AdminDashboardPage = () => {
  return (
    <div style={{ padding: "20px" }}>
      <h1>Manager Dashboard</h1>
      <ServiceRequestList />
      <AdminUserTable />
    </div>
  );
};

export default AdminDashboardPage;