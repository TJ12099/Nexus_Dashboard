import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { Area, AreaChart, Cell, Pie, PieChart, ResponsiveContainer, Tooltip, XAxis, YAxis } from "recharts";
import { api } from "../api";
import { Avatar, Badge, Empty } from "../components/ui";
import { Icon } from "../icons";

const TABS = [
  { id: "urgent", label: "Most urgent" },
  { id: "risk", label: "At risk" },
  { id: "opportunity", label: "Opportunities" },
];

const STATUS_COLOURS = {
  Active: "#5eb0ff",
  Pending: "#fcd34d",
  "At Risk": "#ff8b9d",
  New: "#a78bfa",
  Completed: "#4ae0aa",
  Inactive: "#6b7488",
};

export default function Dashboard() {
  const [data, setData] = useState(null);
  const [error, setError] = useState("");
  const [tab, setTab] = useState("urgent");
  const [point, setPoint] = useState(null);

  useEffect(() => {
    api("/api/dashboard").then(setData).catch((err) => setError(err.message));
  }, []);

  if (error) return <p className="error-note">{error}</p>;
  if (!data) return <p className="muted">Loading the client book…</p>;

  const kpis = data.kpis || {};
  const watch = data.watchlist.filter((item) => item.group === tab);
  const seen = new Set();
  const uniqueWatch = watch.filter((item) => {
    if (seen.has(item.id)) return false;
    seen.add(item.id);
    return true;
  });
  const hour = new Date().getHours();
  const hello = hour < 12 ? "Good morning" : hour < 17 ? "Good afternoon" : "Good evening";
  const today = new Date().toLocaleDateString("en-GB", { weekday: "long", day: "numeric", month: "long" });

  const health = (data.statusBreakdown || []).filter((row) => row.value > 0);
  const totalClients = health.reduce((sum, row) => sum + row.value, 0);
  const trend = data.activityTrend || [];
  const interactions = trend.reduce((sum, row) => sum + row.value, 0);
  const peak = trend.reduce((best, row) => (row.value > (best?.value ?? -1) ? row : best), null);

  return (
    <div className="stack">
      <section className="dash-hero">
        <article className="card hero-card">
          <p className="eyebrow">{today}</p>
          <h1>{hello}, {data.greetingName}</h1>
          <p className="lede">
            {kpis.outstandingTasks ?? 0} open tasks, {kpis.upcomingMeetings ?? 0} meetings coming up, and{" "}
            {kpis.atRiskClients ?? 0} clients who need attention.
          </p>
          {data.insights?.length > 0 && (
            <ul className="hero-insights">
              {data.insights.slice(0, 3).map((line) => (
                <li key={line.text}>
                  <span className={`dot ${line.tone}`} />
                  {line.clientId ? <Link to={`/clients/${line.clientId}`}>{line.text}</Link> : <span>{line.text}</span>}
                </li>
              ))}
            </ul>
          )}
          <div className="hero-links">
            <Link className="btn btn-glow" to="/ai"><Icon name="spark" size={16} /> Ask the AI assistant</Link>
            <Link className="btn btn-ghost" to="/tasks"><Icon name="tasks" size={16} /> Tasks</Link>
            <Link className="btn btn-ghost" to="/clients"><Icon name="clients" size={16} /> Client book</Link>
          </div>
        </article>

        <article className="card health-card">
          <div className="card-head">
            <h2>Client health</h2>
            <Link to="/reports">Reports</Link>
          </div>
          <div className="health-body">
            <div className="donut">
              <ResponsiveContainer width="100%" height="100%">
                <PieChart>
                  <Pie data={health} dataKey="value" nameKey="label" innerRadius="72%" outerRadius="100%" paddingAngle={3} stroke="none" startAngle={90} endAngle={-270}>
                    {health.map((row) => <Cell key={row.label} fill={STATUS_COLOURS[row.label] || "#9aa6c3"} />)}
                  </Pie>
                </PieChart>
              </ResponsiveContainer>
              <div className="donut-centre">
                <strong>{totalClients}</strong>
                <span>clients</span>
              </div>
            </div>
            <ul className="legend">
              {health.map((row) => (
                <li key={row.label}>
                  <i style={{ background: STATUS_COLOURS[row.label] || "#9aa6c3" }} />
                  <span>{row.label}</span>
                  <strong>{row.value}</strong>
                </li>
              ))}
            </ul>
          </div>
        </article>
      </section>

      <section className="kpi-row">
        <Kpi icon="clients" label="Total clients" value={kpis.totalClients} />
        <Kpi icon="check" label="Active" value={kpis.activeClients} tone="good" />
        <Kpi icon="warn" label="At risk" value={kpis.atRiskClients} tone="bad" />
        <Kpi icon="repeat" label="Follow-ups" value={kpis.pendingFollowUps} tone="warn" />
        <Kpi icon="tasks" label="Open tasks" value={kpis.outstandingTasks} tone="violet" />
        <Kpi icon="meeting" label="Meetings" value={kpis.upcomingMeetings} />
      </section>

      <section className="lower-grid">
        <article className="card chart-card">
          <div className="card-head">
            <div>
              <h2>Client activity</h2>
              <span className="muted">Last 12 months</span>
            </div>
            <div className="chart-stats">
              <div><strong>{interactions}</strong><span>interactions</span></div>
              {peak && <div><strong>{peak.caption || peak.label}</strong><span>busiest month</span></div>}
            </div>
          </div>
          <div className="chart-box">
            {point && (
              <div className="chart-tip" style={{ left: point.x }}>
                <strong>{point.caption}</strong>
                <span>{point.value} interactions</span>
              </div>
            )}
            <ResponsiveContainer width="100%" height={260}>
              <AreaChart
                data={trend}
                margin={{ top: 20, right: 12, left: 0, bottom: 0 }}
                onMouseMove={(state) => {
                  if (state?.activePayload?.[0] && state.activeCoordinate) {
                    const row = state.activePayload[0].payload;
                    setPoint({ x: state.activeCoordinate.x, caption: row.caption, value: row.value });
                  }
                }}
                onMouseLeave={() => setPoint(null)}
              >
                <defs>
                  <linearGradient id="activityFill" x1="0" y1="0" x2="0" y2="1">
                    <stop offset="0%" stopColor="#7c8bff" stopOpacity={0.65} />
                    <stop offset="100%" stopColor="#4d9bff" stopOpacity={0} />
                  </linearGradient>
                  <linearGradient id="activityStroke" x1="0" y1="0" x2="1" y2="0">
                    <stop offset="0%" stopColor="#5eb0ff" />
                    <stop offset="100%" stopColor="#a78bfa" />
                  </linearGradient>
                </defs>
                <XAxis dataKey="label" tick={{ fill: "#9aa6c3", fontSize: 11 }} axisLine={false} tickLine={false} />
                <YAxis hide />
                <Tooltip content={() => null} />
                <Area type="monotone" dataKey="value" stroke="url(#activityStroke)" strokeWidth={2.6} fill="url(#activityFill)" dot={false} activeDot={{ r: 5, fill: "#e8f3ff", stroke: "#7c8bff" }} />
              </AreaChart>
            </ResponsiveContainer>
          </div>
        </article>

        <article className="card">
          <div className="card-head">
            <h2>Upcoming tasks</h2>
            <Link to="/tasks">View all</Link>
          </div>
          <ul className="up-list">
            {data.upcomingTasks.length === 0 && <Empty>No open tasks.</Empty>}
            {data.upcomingTasks.map((task) => {
              const due = task.dueDate ? new Date(`${task.dueDate}T00:00:00`) : null;
              return (
                <li key={task.id} className={task.pastDue ? "late" : ""}>
                  <div className="date-chip">
                    <strong>{due ? due.getDate() : "—"}</strong>
                    <span>{due ? due.toLocaleDateString("en-GB", { month: "short" }) : ""}</span>
                  </div>
                  <div className="up-main">
                    <span>{task.title}</span>
                    <small>{task.dueTime ? `${task.dueTime} · ` : ""}{task.assigneeName}</small>
                  </div>
                  <Badge value={task.status} />
                </li>
              );
            })}
          </ul>
        </article>
      </section>

      <section className="dash-grid">
        <article className="card">
          <div className="card-head">
            <h2>Watchlist</h2>
          </div>
          <div className="seg">
            {TABS.map((item) => (
              <button key={item.id} className={tab === item.id ? "on" : ""} onClick={() => setTab(item.id)}>{item.label}</button>
            ))}
          </div>
          <div className="watch-list">
            {uniqueWatch.length === 0 && <Empty>Nothing in this view.</Empty>}
            {uniqueWatch.slice(0, 6).map((item) => (
              <Link key={`${item.group}-${item.id}`} to={`/clients/${item.id}`} className="watch-row">
                <Avatar name={item.name} size={32} />
                <div className="watch-main">
                  <strong>{item.name}</strong>
                  <small>{item.detail}</small>
                </div>
                <span className={`metric ${item.tone}`}>{item.metric}</span>
              </Link>
            ))}
          </div>
        </article>

        <article className="card">
          <div className="card-head">
            <h2>My portfolio</h2>
            <Link to="/clients">See all</Link>
          </div>
          <div className="portfolio">
            {data.portfolio.map((item) => (
              <Link key={item.id} to={`/clients/${item.id}`} className={`port-card ${item.tone}`}>
                <div className="port-top">
                  <Avatar name={item.name} size={32} />
                  <Badge value={item.status} />
                </div>
                <strong>{item.name}</strong>
                <small>{item.industry}</small>
                <em className={item.tone}>{item.footnote}</em>
              </Link>
            ))}
          </div>
        </article>
      </section>
    </div>
  );
}

function Kpi({ icon, label, value, tone }) {
  return (
    <article className={`kpi ${tone || ""}`}>
      <div className="kpi-icon"><Icon name={icon} size={17} /></div>
      <div>
        <span>{label}</span>
        <strong>{value ?? 0}</strong>
      </div>
    </article>
  );
}
