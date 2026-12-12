import { ArrowRight } from 'lucide-react';

export default function AuthForm({
    mode, setMode, onSubmit, busy
}) {
    const register = mode === 'register'
    return <>
        <div className="modal-eyebrow"><span className="eyebrow-dot"/> A SEAT AT THE TABLE</div>
        <h2>{register ? <>Good to have<br/><em>you here.</em></> : <>Welcome<br/><em>back.</em></>}</h2><p
        className="modal-subtitle">{register ? 'Your next great night is just around the corner.' : 'Your people and plans are right where you left them.'}</p>
        <form onSubmit={e => {
            e.preventDefault();
            onSubmit(Object.fromEntries(new FormData(e.currentTarget)), mode)
        }} className="stack-form">{register &&
            <label>Your name<input name="username" required autoComplete="name" placeholder="How should we call you?"/></label>}<label>Email
            address<input name="email" type="email" required autoComplete="email"
                          placeholder="you@example.com"/></label><label>Password<input name="password" type="password"
                                                                                       required minLength="6"
                                                                                       autoComplete={register ? 'new-password' : 'current-password'}
                                                                                       placeholder="At least 6 characters"/></label>
            <button className="form-submit"
                    disabled={busy}>{busy ? 'One moment...' : register ? 'Create my account' : 'Log in'} <ArrowRight
                size={16}/></button>
        </form>
        <div className="auth-switch">{register ? 'Already part of the crew?' : 'New around here?'}
            <button
                onClick={() => setMode(register ? 'login' : 'register')}>{register ? 'Log in' : 'Create an account'}</button>
        </div>
    </>
}
