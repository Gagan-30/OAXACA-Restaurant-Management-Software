import { type SubmitEvent, useMemo, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { loginWithBasic } from '../services/httpAuth';
import './MainDashboardPage.css';

type UserRole = 'waiter' | 'kitchen';
type AuthMode = 'signin' | 'signup';

function MainDashboardPage() {
    const navigate = useNavigate();
    const [mode, setMode] = useState<AuthMode>('signin');
    const [name, setName] = useState('');
    const [email, setEmail] = useState('');
    const [password, setPassword] = useState('');
    const [role, setRole] = useState<UserRole>('waiter');
    const [activeUser, setActiveUser] = useState<{ name: string; role: UserRole } | null>(null);
    const [authError, setAuthError] = useState<string | null>(null);
    const [isSubmitting, setIsSubmitting] = useState(false);

    const pageTitle = useMemo(() => {
        return mode === 'signin' ? 'Sign in to Dashboard' : 'Create an Account';
    }, [mode]);

    const handleSubmit = async (event: SubmitEvent<HTMLFormElement>) => {
        event.preventDefault();

        if (mode === 'signin') {
            setAuthError(null);
            setIsSubmitting(true);

            try {
                const username = email.trim();
                await loginWithBasic(username, password);
                navigate(role === 'waiter' ? '/waiter' : '/kitchen');
                return;
            } catch (error) {
                const message = error instanceof Error ? error.message : 'Sign in failed.';
                setAuthError(message);
            } finally {
                setIsSubmitting(false);
            }
        }

        const displayName = name.trim() || email.split('@')[0] || 'Team Member';
        setActiveUser({ name: displayName, role });
    };

    return (
        <div className="main-dashboard-page">
            <div className="auth-card shadow-sm">
                <div className="auth-switch">
                    <button
                        type="button"
                        className={`btn ${mode === 'signin' ? 'btn-dark' : 'btn-outline-dark'}`}
                        onClick={() => setMode('signin')}
                    >
                        Sign In
                    </button>
                    <button
                        type="button"
                        className={`btn ${mode === 'signup' ? 'btn-dark' : 'btn-outline-dark'}`}
                        onClick={() => setMode('signup')}
                    >
                        Sign Up
                    </button>
                </div>

                <h1 className="auth-title">{pageTitle}</h1>

                <form onSubmit={handleSubmit} className="auth-form">
                    {mode === 'signup' && (
                        <div>
                            <label className="form-label">Full name</label>
                            <input
                                type="text" className="form-control"  value={name}
                                onChange={(event) => setName(event.target.value)}
                                placeholder="Lalo Salamanca"
                            />
                        </div>
                    )}

                    <div>
                        <label className="form-label">{mode === 'signin' ? 'Username' : 'Email'}</label>
                        <input
                            type={mode === 'signin' ? 'text' : 'email'} className="form-control"  value={email}
                            onChange={(event) => setEmail(event.target.value)}
                            placeholder={mode === 'signin' ? 'waiter' : 'name@restaurant.com'} required
                        />
                    </div>

                    <div>
                        <label className="form-label">Password</label>
                        <input
                            type="password" className="form-control"value={password}
                            onChange={(event) => setPassword(event.target.value)}
                            placeholder="********" required
                        />
                    </div>

                    <div>
                        <label className="form-label">Role</label>
                        <select
                            className="form-select" value={role}
                            onChange={(event) => setRole(event.target.value as UserRole)}
                        >
                            <option value="waiter">Waiter</option>
                            <option value="kitchen">Kitchen</option>
                        </select>
                    </div>

                    {authError && mode === 'signin' && (
                        <p className="text-danger mb-0" role="alert">{authError}</p>
                    )}

                    <button type="submit" className="btn btn-primary auth-submit-btn" disabled={isSubmitting}>
                        {mode === 'signin' ? 'Continue to Dashboard' : 'Create Account'}
                    </button>
                </form>

                <div className="dashboard-preview">
                    {!activeUser && <p>Sign in or sign up to preview your role dashboard.</p>}
                    {activeUser && (
                        <div className="dashboard-user-info">
                            <p> Welcome, <strong>{activeUser.name}</strong> </p>
                            <p> Role: <span className="text-uppercase">{activeUser.role}</span> </p>
                            <button className="btn btn-outline-secondary" onClick={() => setActiveUser(null)}>
                                Sign Out
                            </button>
                        </div>
                    )}
                </div>
            </div>
        </div>
    );
}

export default MainDashboardPage;