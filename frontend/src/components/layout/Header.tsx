import { useState } from "react";
import { BellFill } from "react-bootstrap-icons";
import { getCustomerTableNumber } from "../../services/orderService";
import { createNotification } from "../../services/notificationService";
import NotificationBell from "../notifications/NotificationBell";
import { useNotification } from "../../contexts/NotificationContext";
import "./Header.css";

interface HeaderProps {
    title: string;
    subtitle?: string;
    showCallWaiter?: boolean;
    actions?: React.ReactNode;
    children?: React.ReactNode;
}

const Header = ({ title, subtitle, showCallWaiter, actions, children }: HeaderProps) => {
    const tableNumber = getCustomerTableNumber();
    const [calling, setCalling] = useState(false);
    const { showToast } = useNotification();

    // Calls the waiter for assistance
    const callWaiter = async () => {
        if (!tableNumber || calling) return;
        setCalling(true);
        try {
            await createNotification({
                id: 0,
                userId: 0,
                title: 'Assistance Needed',
                type: 'ASSISTANCE_REQUIRED',
                message: `Table ${tableNumber} is requesting assistance!`,
                createdAt: new Date(),
                read: false,
            });
            // Toast will be shown by NotificationProvider when WebSocket event arrives
        } catch (e) {
            console.error('Failed to call waiter', e);
            showToast('Error', 'Failed to call the waiter. Please try catching their attention.', 'danger');
        } finally {
            setCalling(false);
        }
    };

    return (
        <div className="page-header">
            <div className="page-header-text">
                <h1>{title}</h1>
                {subtitle && <p>{subtitle}</p>}
                {children}
            </div>
            <div className="page-header-actions d-flex align-items-center gap-3">
                {showCallWaiter && tableNumber && (
                    <NotificationBell
                        onClickAction={callWaiter}
                        iconOverride={<BellFill size={18} />}
                        titleOverride="Call Waiter"
                    />
                )}
                {actions}
            </div>
        </div>
    );
};

export default Header;