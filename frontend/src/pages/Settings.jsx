import { useState } from "react";
import { api } from "../api";
import { useAuth } from "../context/AuthContext";
import { Avatar, ErrorNote, Field, Select } from "../components/ui";
import { Icon } from "../icons";

const SECTIONS = [
  ["profile", "My profile", "user"],
  ["security", "Password", "lock"],
  ["notifications", "Notifications", "bell"],
  ["preferences", "Preferences", "settings"],
];

export default function Settings() {
  const { user, refresh } = useAuth();
  const [section, setSection] = useState("profile");
  const [form, setForm] = useState({
    name: user.name,
    phone: user.phone || "",
    title: user.title || "",
    department: user.department || "",
    notifyFollowUps: user.notifyFollowUps,
    notifyMeetings: user.notifyMeetings,
    notifyAi: user.notifyAi,
    language: user.language || "English (UK)",
    dateFormat: user.dateFormat || "DD MMM YYYY",
  });
  const [passwords, setPasswords] = useState({ current: "", next: "" });
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);

  function set(key, value) {
    setForm((current) => ({ ...current, [key]: value }));
  }

  async function saveProfile(event) {
    event.preventDefault();
    setBusy(true);
    setError("");
    setMessage("");
    try {
      await api("/api/auth/me", { method: "PUT", body: form });
      await refresh();
      setMessage("Profile saved.");
    } catch (err) {
      setError(err.message);
    } finally {
      setBusy(false);
    }
  }

  async function savePassword(event) {
    event.preventDefault();
    setBusy(true);
    setError("");
    setMessage("");
    try {
      await api("/api/auth/me/password", { method: "POST", body: passwords });
      setPasswords({ current: "", next: "" });
      setMessage("Password updated.");
    } catch (err) {
      setError(err.message);
    } finally {
      setBusy(false);
    }
  }

  return (
    <div className="stack">
      <div className="page-head">
        <div>
          <h1>Settings</h1>
          <p>Profile, alerts, and dates.</p>
        </div>
      </div>
      <div className="settings-grid">
        <nav className="card settings-nav">
          {SECTIONS.map(([id, label, icon]) => (
            <button key={id} className={section === id ? "on" : ""} onClick={() => { setSection(id); setMessage(""); setError(""); }}>
              <Icon name={icon} size={16} />
              {label}
            </button>
          ))}
        </nav>

        <div className="stack">
          {message && <p className="success-note">{message}</p>}
          <ErrorNote>{error}</ErrorNote>

          {section === "profile" && (
            <form className="card stack" onSubmit={saveProfile}>
              <div className="who large">
                <Avatar name={form.name} size={64} />
                <div>
                  <h2>{form.name}</h2>
                  <p className="muted">{user.email}</p>
                </div>
              </div>
              <div className="form-grid">
                <Field label="Full name"><input value={form.name} onChange={(event) => set("name", event.target.value)} required /></Field>
                <Field label="Job title"><input value={form.title} onChange={(event) => set("title", event.target.value)} /></Field>
                <Field label="Phone"><input value={form.phone} onChange={(event) => set("phone", event.target.value)} /></Field>
                <Field label="Department"><input value={form.department} onChange={(event) => set("department", event.target.value)} /></Field>
              </div>
              <button className="btn btn-glow" disabled={busy}>Save profile</button>
            </form>
          )}

          {section === "security" && (
            <form className="card stack" onSubmit={savePassword}>
              <h2>Password</h2>
              <Field label="Current password"><input type="password" value={passwords.current} onChange={(event) => setPasswords({ ...passwords, current: event.target.value })} required /></Field>
              <Field label="New password"><input type="password" value={passwords.next} onChange={(event) => setPasswords({ ...passwords, next: event.target.value })} required /></Field>
              <button className="btn btn-glow" disabled={busy}>Change password</button>
            </form>
          )}

          {section === "notifications" && (
            <form className="card stack" onSubmit={saveProfile}>
              <h2>Notifications</h2>
              <Toggle label="Overdue follow-ups" checked={form.notifyFollowUps} onChange={(value) => set("notifyFollowUps", value)} />
              <Toggle label="Upcoming meetings" checked={form.notifyMeetings} onChange={(value) => set("notifyMeetings", value)} />
              <Toggle label="New AI recommendations" checked={form.notifyAi} onChange={(value) => set("notifyAi", value)} />
              <p className="muted">Saved on your account. The bell lists alerts until you read them.</p>
              <button className="btn btn-glow" disabled={busy}>Save notifications</button>
            </form>
          )}

          {section === "preferences" && (
            <form className="card stack" onSubmit={saveProfile}>
              <h2>Preferences</h2>
              <Field label="Language">
                <Select value={form.language} onChange={(event) => set("language", event.target.value)}>
                  <option>English (UK)</option>
                  <option>English (US)</option>
                </Select>
              </Field>
              <Field label="Date format">
                <Select value={form.dateFormat} onChange={(event) => set("dateFormat", event.target.value)}>
                  <option>DD MMM YYYY</option>
                  <option>MM/DD/YYYY</option>
                  <option>YYYY-MM-DD</option>
                </Select>
              </Field>
              <button className="btn btn-glow" disabled={busy}>Save preferences</button>
            </form>
          )}

          <article className="card">
            <h2>Integrations</h2>
            <p className="muted">Email, calendar, and Teams come later.</p>
            <ul className="plain-list">
              <li><strong>Microsoft Teams</strong><span>Not connected</span></li>
              <li><strong>Outlook</strong><span>Not connected</span></li>
              <li><strong>Calendar</strong><span>Not connected</span></li>
            </ul>
          </article>
        </div>
      </div>
    </div>
  );
}

function Toggle({ label, checked, onChange }) {
  return (
    <label className="checkline">
      <input type="checkbox" checked={checked} onChange={(event) => onChange(event.target.checked)} />
      {label}
    </label>
  );
}
