import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { Area, AreaChart, Bar, BarChart, ResponsiveContainer, Tooltip, XAxis, YAxis } from "recharts";
import { api } from "../api";
import { Badge, Empty } from "../components/ui";

export default function Reports() {
  const [data, setData] = useState(null);
  const [error, setError] = useState("");

  useEffect(() => {
    api("/api/reports").then(setData).catch((err) => setError(err.message));
  }, []);

  if (error) return <p className="error-note">{error}</p>;
  if (!data) return <p className="muted">Preparing the report…</p>;

  const maxStatus = Math.max(1, ...data.statusBreakdown.map((row) => row.value));

  return (
    <div className="stack">
      <div className="page-head">
        <div>
          <h1>Reports</h1>
          <p>Follow-through and where attention is needed.</p>
        </div>
      </div>

      <section className="kpi-row">
        <Stat label="Clients" value={data.totalClients} />
        <Stat label="Active" value={data.activeClients} />
        <Stat label="Inactive" value={data.inactiveClients} />
        <Stat label="At risk" value={data.atRiskClients} />
        <Stat label="Open tasks" value={data.outstandingTasks} />
        <Stat label="Overdue follow-ups" value={data.overdueFollowUps} />
      </section>

      <section className="report-grid">
        <article className="card">
          <div className="card-head">
            <h2>Follow-up completion</h2>
            <strong className="big">{data.followUpCompletion}%</strong>
          </div>
          <div className="bar thick"><span style={{ width: `${data.followUpCompletion}%` }} /></div>
        </article>

        <article className="card">
          <h2>Client status</h2>
          <ul className="status-bars">
            {data.statusBreakdown.map((row) => (
              <li key={row.label}>
                <span>{row.label}</span>
                <div className="bar"><span style={{ width: `${(row.value / maxStatus) * 100}%` }} /></div>
                <strong>{row.value}</strong>
              </li>
            ))}
          </ul>
        </article>

        <article className="card chart-card">
          <h2>Activity trend</h2>
          <ResponsiveContainer width="100%" height={220}>
            <AreaChart data={data.activityTrend}>
              <XAxis dataKey="label" tick={{ fill: "#9aa6c3", fontSize: 11 }} axisLine={false} tickLine={false} />
              <YAxis hide />
              <Tooltip contentStyle={tipStyle} />
              <Area type="monotone" dataKey="value" stroke="#5eb0ff" fill="#3b82f6" fillOpacity={0.35} />
            </AreaChart>
          </ResponsiveContainer>
        </article>

        <article className="card chart-card">
          <h2>New clients</h2>
          <ResponsiveContainer width="100%" height={220}>
            <BarChart data={data.growth}>
              <XAxis dataKey="label" tick={{ fill: "#9aa6c3", fontSize: 11 }} axisLine={false} tickLine={false} />
              <YAxis allowDecimals={false} tick={{ fill: "#9aa6c3", fontSize: 11 }} axisLine={false} tickLine={false} />
              <Tooltip contentStyle={tipStyle} />
              <Bar dataKey="value" fill="#4d9bff" radius={[8, 8, 0, 0]} />
            </BarChart>
          </ResponsiveContainer>
        </article>
      </section>

      <article className="card">
        <div className="card-head">
          <h2>Needs attention</h2>
        </div>
        {data.atRisk.length === 0 && <Empty>No at-risk or overdue clients.</Empty>}
        <div className="table-wrap">
          <table className="data-table">
            <thead>
              <tr>
                <th>Client</th>
                <th>Status</th>
                <th>Priority</th>
                <th>Lead</th>
                <th>Days silent</th>
              </tr>
            </thead>
            <tbody>
              {data.atRisk.map((client) => (
                <tr key={client.id}>
                  <td><Link to={`/clients/${client.id}`}>{client.organisation}</Link></td>
                  <td><Badge value={client.status} /></td>
                  <td><Badge value={client.priority} /></td>
                  <td>{client.assigneeName}</td>
                  <td>{client.daysSinceContact}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </article>
    </div>
  );
}

const tipStyle = {
  background: "rgba(18, 20, 28, 0.72)",
  backdropFilter: "blur(20px)",
  WebkitBackdropFilter: "blur(20px)",
  border: "1px solid rgba(255, 255, 255, 0.12)",
  borderRadius: 12,
  color: "#f3f6ff",
  boxShadow: "inset 0 1px 0 rgba(255, 255, 255, 0.08), 0 12px 32px rgba(0, 0, 0, 0.28)",
};

function Stat({ label, value }) {
  return (
    <article className="kpi">
      <span>{label}</span>
      <strong>{value}</strong>
    </article>
  );
}
