import { useState } from "react";
import { Navigate } from "react-router-dom";
import { useAuth } from "../context/AuthContext";
import { ErrorNote } from "../components/ui";

export default function Login() {
  const { user, ready, login } = useAuth();
  const [email, setEmail] = useState("tanja@nexusbs.co.za");
  const [password, setPassword] = useState("nexus2026");
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);

  if (ready && user) return <Navigate to="/" replace />;

  async function submit(event) {
    event.preventDefault();
    setBusy(true);
    setError("");
    try {
      await login(email.trim(), password);
    } catch (err) {
      setError(err.message);
    } finally {
      setBusy(false);
    }
  }

  return (
    <div className="app-bg login-bg">
      <form className="login-card" onSubmit={submit}>
        <img src={`${import.meta.env.BASE_URL}Nexus-logo.png`} alt="" className="login-mark" />
        <p className="eyebrow">Nexus Business Solutions</p>
        <h1>Intelligent client management</h1>
        <p className="lede">Client records, follow-ups, and next steps.</p>
        <label className="field">
          <span>Email</span>
          <input type="email" value={email} onChange={(event) => setEmail(event.target.value)} autoComplete="username" required />
        </label>
        <label className="field">
          <span>Password</span>
          <input type="password" value={password} onChange={(event) => setPassword(event.target.value)} autoComplete="current-password" required />
        </label>
        <ErrorNote>{error}</ErrorNote>
        <button className="btn btn-glow" type="submit" disabled={busy}>{busy ? "Signing in…" : "Sign in"}</button>
        <p className="hint">Demo sign-in is already filled in. Password: nexus2026</p>
      </form>
    </div>
  );
}
