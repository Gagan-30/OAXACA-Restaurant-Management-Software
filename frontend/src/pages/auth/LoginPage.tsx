import { type SubmitEvent, useMemo, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { loginUser, signupUser } from '../../services/httpAuth';
import './LoginPage.css';

type AuthMode = 'signin' | 'signup';

const normalizeRole = (value: unknown): string => {
    const role = String(value || '').toUpperCase();
    return role.startsWith('ROLE_') ? role.slice(5) : role;
};

function LoginPage() {
    const navigate = useNavigate();

    const [mode, setMode] = useState<AuthMode>('signin');
    const [name, setName] = useState('');
    const [email, setEmail] = useState('');
    const [password, setPassword] = useState('');
    const [confirmPassword, setConfirmPassword] = useState('');
    const [signupRole, setSignupRole] = useState<'WAITER' | 'KITCHEN' | 'MANAGER'>('WAITER');

    const [authError, setAuthError] = useState<string | null>(null);
    const [isSubmitting, setIsSubmitting] = useState(false);

    const pageTitle = useMemo(
        () => (mode === 'signin' ? 'Sign in to Dashboard' : 'Create an Account'),
        [mode]
    );

    // Handle form submission
    const handleSubmit = async (event: SubmitEvent<HTMLFormElement>) => {
        event.preventDefault();
        setAuthError(null);

        if (mode === 'signin') {
            setIsSubmitting(true);
            try {
                const username = email.trim();

                const user = await loginUser(username, password);
                const role = normalizeRole(user?.role);

                if (role === 'WAITER') {
                    navigate('/waiter');
                } else if (role === 'KITCHEN') {
                    navigate('/kitchen');
                } else if (role === 'MANAGER') {
                    navigate('/tables');
                } else if (role === 'ADMIN') {
                    navigate('/waiter');
                } else {
                    navigate('/customer');
                }
            } catch (error) {
                const message =
                    error instanceof Error ? error.message : 'Sign in failed.';
                setAuthError(message);
            } finally {
                setIsSubmitting(false);
            }
            return;
        }

        if (!name.trim() || !email.trim() || !password || !confirmPassword) {
            setAuthError('Please complete all sign up fields.');
            return;
        }

        if (password !== confirmPassword) {
            setAuthError('Passwords do not match.');
            return;
        }

        setIsSubmitting(true);
        try {
            await signupUser(name.trim(), email.trim(), password, signupRole);
            setMode('signin');
            setName('');
            setPassword('');
            setConfirmPassword('');
            setSignupRole('WAITER');
            setAuthError('Account created. Please sign in.');
        } catch (error) {
            const message = error instanceof Error ? error.message : 'Sign up failed.';
            setAuthError(message);
        } finally {
            setIsSubmitting(false);
        }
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
                                type="text" className="form-control" value={name}
                                onChange={(e) => setName(e.target.value)}
                                placeholder="Lalo Salamanca" required
                            />
                        </div>
                    )}

                    <div>
                        <label className="form-label">Username</label>
                        <input
                            type="text"
                            className="form-control" value={email}
                            onChange={(e) => setEmail(e.target.value)}
                            placeholder={mode === 'signin' ? 'waiter' : 'new username'}
                            required
                        />
                    </div>

                    <div>
                        <label className="form-label">Password</label>
                        <input
                            type="password" className="form-control" value={password}
                            onChange={(event) => setPassword(event.target.value)}
                            placeholder="********" required
                        />
                    </div>

                    {mode === 'signup' && (
                        <div>
                            <label className="form-label">Confirm password</label>
                            <input
                                type="password" className="form-control" value={confirmPassword}
                                onChange={(event) => setConfirmPassword(event.target.value)}
                                placeholder="********" required
                            />
                        </div>
                    )}

                    {mode === 'signup' && (
                        <div>
                            <label className="form-label">Role</label>
                            <select
                                className="form-select"
                                value={signupRole}
                                onChange={(event) => setSignupRole(event.target.value as 'WAITER' | 'KITCHEN' | 'MANAGER')}
                                required
                            >
                                <option value="WAITER">Waiter</option>
                                <option value="KITCHEN">Kitchen</option>
                                <option value="MANAGER">Manager</option>
                            </select>
                        </div>
                    )}

                    {authError && (
                        <p className="text-danger mb-0" role="alert"> {authError} </p>
                    )}

                    <button
                        type="submit"
                        className="btn btn-primary auth-submit-btn"
                        disabled={isSubmitting}
                    >
                        {mode === 'signin' ? 'Continue to Dashboard' : 'Create Account'}
                    </button>
                </form>

                <button
                    type="button"
                    className="btn btn-outline-secondary w-100 mt-2"
                    onClick={() => navigate('/')}
                >
                    Back to Home
                </button>
            </div>
        </div>
    );
}

export default LoginPage;