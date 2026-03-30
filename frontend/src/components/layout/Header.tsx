import { useState } from "react";
import { BellFill } from "react-bootstrap-icons";
import { getCustomerTableNumber } from "../../services/orderService";
import { createNotification } from "../../services/notificationService";
import NotificationBell from "../notifications/NotificationBell";
import "./Header.css";

interface HeaderProps {
    title: string;
    subtitle?: string;
    showCallWaiter?: boolean;
}

const Header = ({ title, subtitle, showCallWaiter }: HeaderProps) => {
    const tableNumber = getCustomerTableNumber();
    const [calling, setCalling] = useState(false);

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
            alert('A waiter has been called to your table.');
        } catch (e) {
            console.error('Failed to call waiter', e);
            alert('Failed to call the waiter. Please try catching their attention.');
        } finally {
            setCalling(false);
        }
    };

    return (
        <div className="page-header">
            <div className="page-header-text">
                <h1>{title}</h1>
                {subtitle && <p>{subtitle}</p>}
            </div>
            {showCallWaiter && tableNumber && (
                <div className="page-header-actions">
                    <NotificationBell
                        onClickAction={callWaiter}
                        iconOverride={<BellFill size={18} />}
                        titleOverride="Call Waiter"
                    />
                </div>
            )}
        </div>
    );
};

export default Header;