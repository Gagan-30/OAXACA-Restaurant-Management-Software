import { useNavigate } from 'react-router-dom';
import './HomePage.css';

const HomePage = () => {
    const navigate = useNavigate();

    return (
        <div className="home-page">
            <div className="home-card shadow-sm">
                <h1 className="home-title">Welcome to Team 28 Restaurant</h1>
                <p className="home-subtitle">Choose how you want to continue</p>

                <div className="home-actions">
                    <button
                        type="button"
                        className="btn btn-primary"
                        onClick={() => navigate('/customer')}
                    >
                        Continue as Customer
                    </button>
                    <button
                        type="button"
                        className="btn btn-outline-dark"
                        onClick={() => navigate('/login')}
                    >
                        Staff Login
                    </button>
                </div>
            </div>
        </div>
    );
};

export default HomePage;
