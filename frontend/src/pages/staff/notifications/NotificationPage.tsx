import SideNav from '../../../components/layout/SideNav';
import './NotificationPage.css';

const NotificationPage = () => {
  return ( <div className="notification-page-container">
        <SideNav/>
        
        <div className="notification-page-content">
            <h1>Notification History</h1>
            <p>This page will display the history of notifications for the user.</p>
        </div>
    </div>
  );
};

export default NotificationPage;