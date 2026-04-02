import { useNavigate } from 'react-router-dom';
import './HomePage.css';

const HomePage = () => {
    const navigate = useNavigate();

    return (
        <div className="home-container">
            <div className="hero-section">
                <div className="hero-overlay"></div>
                <div className="hero-content">
                    <img src="/images/logo.png" alt="Oaxaca Logo" className="home-logo" />
                    <h1 className="home-title">Experience the Heart of Mexico</h1>
                    <p className="home-subtitle">Authentic flavors, modern vibes, and unforgettable moments at Oaxaca.</p>

                    <div className="home-actions mt-4">
                        <button
                            type="button"
                            className="btn btn-primary btn-lg px-5 py-3 rounded-pill"
                            onClick={() => navigate('/customer')}
                        >
                            Order Now
                        </button>
                        <button
                            type="button"
                            className="btn btn-outline-light btn-lg px-5 py-3 rounded-pill ms-3"
                            onClick={() => navigate('/login')}
                        >
                            Staff Portal
                        </button>
                    </div>
                </div>
            </div>

            <section className="info-section">
                <div className="container">
                    <div className="row align-items-center">
                        <div className="col-md-6 order-md-2 mb-4 mb-md-0">
                            <img src="/images/food.png" alt="Mexican Tacos" className="img-fluid rounded-4 shadow-lg" />
                        </div>
                        <div className="col-md-6 order-md-1">
                            <h2 className="section-title">Fresh Ingredients, Authentic Recipes</h2>
                            <p className="section-text">
                                At Oaxaca, we bring the vibrant flavors of Mexico to your table.
                                Our chefs use only the freshest ingredients and time-honored recipes
                                to create a dining experience that's both traditional and innovative.
                            </p>

                        </div>
                    </div>
                </div>
            </section>
        </div>
    );
};

export default HomePage;
