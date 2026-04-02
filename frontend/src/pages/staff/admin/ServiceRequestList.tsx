import { useEffect, useState } from "react";
import { Clock } from "react-bootstrap-icons";
import "./ServiceRequestList.css";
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
    const interval = setInterval(loadRequests, 1000);
    return () => clearInterval(interval);
  }, []);

  // Load requests from the server
  const loadRequests = async () => {
    setLoading(false); // Don't show spinner every poll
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

  // Handle resolving a request
  const handleResolve = async (id: number) => {
    try {
      await markNotificationRead(id);
      setRequests(requests.filter((request) => request.id !== id));
    } catch (error) {
      console.error("Failed to resolve service request:", error);
    }
  };

  return (
    <div className="service-requests-container">
      {loading && requests.length === 0 ? (
        <p className="text-center p-5">Loading pending requests...</p>
      ) : requests.length === 0 ? (
        <div className="text-center p-5 bg-light rounded-4 border">
          <h4 className="text-muted mb-0">No pending service requests</h4>
          <p className="text-muted small mt-2">All customers are currently satisfied.</p>
        </div>
      ) : (
        requests.map((request) => (
          <div key={request.id} className="request-card pulse-red">
            <div className="request-main-info">
              <span className="request-type-pill">{request.type.replace(/_/g, ' ')}</span>
              <div className="request-message" style={{ fontSize: '1.2rem' }}>
                {request.title || 'Table Request'}
              </div>
              <div className="text-muted small mb-2">{request.message}</div>
              <div className="request-meta d-flex align-items-center">
                <Clock size={12} className="me-1" /> {new Date(request.createdAt).toLocaleTimeString()}
              </div>
            </div>

            <button
              onClick={() => handleResolve(request.id)}
              className="request-action-btn"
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