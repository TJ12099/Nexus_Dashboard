import { useEffect, useState } from "react";
import { NavLink, Outlet, useNavigate } from "react-router-dom";
import { api } from "../api";
import { useAuth } from "../context/AuthContext";
import { Icon } from "../icons";
import { isMockMode } from "../mock/handlers";
import { formatWhen } from "../utils";
import { Avatar } from "./ui";

const GROUPS = [
  [
    { to: "/", label: "Dashboard", icon: "dashboard", end: true, alerts: true },
    { to: "/clients", label: "Clients", icon: "clients" },
  ],
  [
    { to: "/tasks", label: "Tasks", icon: "tasks" },
    { to: "/ai", label: "AI Assistant", icon: "spark" },
    { to: "/reports", label: "Reports", icon: "chart" },
  ],
  [
    { to: "/settings", label: "Settings", icon: "settings" },
  ],
];

function readCollapsed() {
  try {
    return localStorage.getItem("nexus-nav") === "collapsed";
  } catch {
    return false;
  }
}

export default function Shell() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();
  const [query, setQuery] = useState("");
  const [openNav, setOpenNav] = useState(false);
  const [collapsed, setCollapsed] = useState(readCollapsed);
  const [alerts, setAlerts] = useState([]);
  const [showAlerts, setShowAlerts] = useState(false);
  const [menu, setMenu] = useState(false);

  useEffect(() => {
    try {
      localStorage.setItem("nexus-nav", collapsed ? "collapsed" : "expanded");
    } catch {
      /* ignore private-mode storage failures */
    }
  }, [collapsed]);

  async function loadAlerts() {
    try {
      setAlerts(await api("/api/notifications"));
    } catch {
      setAlerts([]);
    }
  }

  useEffect(() => {
    loadAlerts();
  }, []);

  const unread = alerts.filter((item) => !item.read).length;

  async function openAlert(item) {
    if (!item.read) {
      const updated = await api(`/api/notifications/${item.id}/read`, { method: "POST" });
      setAlerts((current) => current.map((row) => (row.id === updated.id ? updated : row)));
    }
    setShowAlerts(false);
    if (item.clientId) navigate(`/clients/${item.clientId}`);
  }

  function search(event) {
    event.preventDefault();
    const term = query.trim();
    navigate(term ? `/clients?q=${encodeURIComponent(term)}` : "/clients");
    setOpenNav(false);
  }

  return (
    <div className="app-bg">
      {isMockMode() && (
        <div className="demo-banner" role="status">
          Portfolio demo — sample data only. Changes stay in this browser.
        </div>
      )}
      <div className={`shell${collapsed ? " collapsed" : ""}`}>
        <aside className={`sidebar ${openNav ? "open" : ""}`}>
          <div className="brand">
            <img src={`${import.meta.env.BASE_URL}Nexus-logo.png`} alt="Nexus" title="Nexus" />
            <div className="brand-copy">
              <strong>Nexus</strong>
              <span>Business Solutions</span>
            </div>
            <button
              type="button"
              className="nav-toggle"
              aria-pressed={collapsed}
              title={collapsed ? "Expand sidebar" : "Collapse sidebar"}
              aria-label={collapsed ? "Expand sidebar" : "Collapse sidebar"}
              onClick={() => setCollapsed((value) => !value)}
            >
              <Icon name="panel" size={16} />
            </button>
          </div>
          <nav className="side-nav">
            {GROUPS.map((group, index) => (
              <div key={group[0].to} className={`nav-group${index === GROUPS.length - 1 ? " nav-foot" : ""}`}>
                {group.map((link) => (
                  <NavLink
                    key={link.to}
                    to={link.to}
                    end={link.end}
                    title={link.label}
                    aria-label={link.alerts && unread > 0 ? `${link.label}, ${unread} alerts` : link.label}
                    className={({ isActive }) => `nav-link ${isActive ? "active" : ""}`}
                    onClick={() => setOpenNav(false)}
                  >
                    <Icon name={link.icon} />
                    <span className="nav-label">{link.label}</span>
                    {link.alerts && unread > 0 && <em className="nav-count" title={`${unread} alerts`}>{unread}</em>}
                  </NavLink>
                ))}
                {index === GROUPS.length - 1 && (
                  <button
                    type="button"
                    className="nav-link side-logout"
                    title="Log out"
                    onClick={async () => {
                      await logout();
                      navigate("/login");
                    }}
                  >
                    <Icon name="logout" />
                    <span className="nav-label">Log out</span>
                  </button>
                )}
              </div>
            ))}
          </nav>
        </aside>

        <div className="workspace">
          <header className="topbar">
            <button className="icon-btn menu-btn" onClick={() => setOpenNav((value) => !value)} aria-label="Menu">
              <Icon name="dashboard" />
            </button>
            <form className="search" onSubmit={search}>
              <Icon name="search" />
              <input
                value={query}
                onChange={(event) => setQuery(event.target.value)}
                placeholder="Search clients"
                aria-label="Search clients"
              />
            </form>
            <div className="top-actions">
              <div className="pop">
                <button className="icon-btn" aria-label="Alerts" onClick={() => { setShowAlerts((value) => !value); setMenu(false); }}>
                  <Icon name="bell" />
                  {unread > 0 && <em>{unread}</em>}
                </button>
                {showAlerts && (
                  <div className="popover alerts">
                    <strong>Alerts</strong>
                    {alerts.length === 0 && <p className="muted">No alerts right now.</p>}
                    {alerts.map((item) => (
                      <button key={item.id} className={`alert ${item.read ? "read" : ""}`} onClick={() => openAlert(item)}>
                        <span className={`dot ${item.tone}`} />
                        <span>
                          {item.message}
                          <small>{formatWhen(item.createdAt)}</small>
                        </span>
                      </button>
                    ))}
                  </div>
                )}
              </div>
              <div className="pop">
                <button className="user-chip" onClick={() => { setMenu((value) => !value); setShowAlerts(false); }}>
                  <Avatar name={user.name} size={34} />
                  <span>
                    <strong>{user.name}</strong>
                    <small>{user.title}</small>
                  </span>
                </button>
                {menu && (
                  <div className="popover menu">
                    <button onClick={() => { setMenu(false); navigate("/settings"); }}>Settings</button>
                    <button onClick={async () => { await logout(); navigate("/login"); }}>Log out</button>
                  </div>
                )}
              </div>
            </div>
          </header>
          <main className="page" onClick={() => { setShowAlerts(false); setMenu(false); }}>
            <Outlet context={{ reloadAlerts: loadAlerts }} />
          </main>
        </div>
      </div>
    </div>
  );
}
