import { useEffect, useState } from "react";
import {
  fetchNotifications,
  markNotificationRead
} from "../../../services/notificationService";
import type { Notification } from "../../../types/Notification";

const ServiceRequestList = () => {
  const [requests, setRequests] = useState<Notification[]>([]);
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    loadRequests();
  }, []);

  const loadRequests = async () => {
    setLoading(true);
    try {
      const data = await fetchNotifications();

      const filteredRequests = data.filter(
        (notification) =>
          notification.type === "ASSISTANCE_REQUIRED" && !notification.read
      );

      setRequests(filteredRequests);
    } catch (error) {
      console.error("Failed to fetch service requests:", error);
    } finally {
      setLoading(false);
    }
  };

  const handleResolve = async (id: number) => {
    try {
      await markNotificationRead(id);

      setRequests(requests.filter((request) => request.id !== id));
    } catch (error) {
      console.error("Failed to resolve service request:", error);
      alert("Failed to mark request as resolved.");
    }
  };

  return (
    <div style={{ marginBottom: "30px" }}>
      <h2>Service Requests</h2>

      {loading ? (
        <p>Loading requests...</p>
      ) : requests.length === 0 ? (
        <p>No pending requests</p>
      ) : (
        requests.map((request) => (
          <div
            key={request.id}
            style={{
              border: "1px solid #ccc",
              borderRadius: "8px",
              padding: "10px",
              marginBottom: "10px"
            }}
          >
            <p><strong>Message:</strong> {request.message}</p>
            <p><strong>Type:</strong> {request.type}</p>
            <p>
              <strong>Created:</strong>{" "}
              {new Date(request.createdAt).toLocaleString()}
            </p>

            <button
              onClick={() => handleResolve(request.id)}
              style={{
                padding: "6px 12px",
                borderRadius: "6px",
                border: "none",
                backgroundColor: "#198754",
                color: "white",
                cursor: "pointer"
              }}
            >
              Mark Resolved
            </button>
          </div>
        ))
      )}
    </div>
  );
};

export default ServiceRequestList;