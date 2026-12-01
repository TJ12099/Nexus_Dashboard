import { useEffect, useState } from "react";
import { Link, useParams } from "react-router-dom";
import { api } from "../api";
import { useAuth } from "../context/AuthContext";
import { Avatar, Badge, Empty, ErrorNote, Field, Modal, Select } from "../components/ui";
import { Icon } from "../icons";
import { formatDate, formatWhen, plusDays } from "../utils";

const TABS = ["Overview", "Activity", "Tasks", "Communication", "Notes", "AI Insights"];
const COMMS = new Set(["Meeting", "Call", "Email", "Proposal", "Follow-up"]);
const ACTIVITY_ICONS = {
  Meeting: "meeting",
  Call: "phone",
  Email: "mail",
  Proposal: "send",
  "Follow-up": "repeat",
  Note: "note",
  Task: "taskbox",
  "Status change": "swap",
};

export default function ClientProfile() {
  const { id } = useParams();
  const { user } = useAuth();
  const [detail, setDetail] = useState(null);
  const [staff, setStaff] = useState([]);
  const [tab, setTab] = useState("Overview");
  const [error, setError] = useState("");
  const [note, setNote] = useState("");
  const [activity, setActivity] = useState({ type: "Meeting", title: "", detail: "" });
  const [taskOpen, setTaskOpen] = useState(false);
  const [task, setTask] = useState(null);
  const [edit, setEdit] = useState(false);
  const [form, setForm] = useState(null);
  const [busy, setBusy] = useState(false);
  const [notice, setNotice] = useState("");

  async function load() {
    const [next, people] = await Promise.all([api(`/api/clients/${id}`), api("/api/users")]);
    setDetail(next);
    setStaff(people);
    setForm(toForm(next.client));
  }

  useEffect(() => {
    setError("");
    load().catch((err) => setError(err.message));
  }, [id]);

  if (error) return <p className="error-note">{error}</p>;
  if (!detail) return <p className="muted">Loading client…</p>;

  const client = detail.client;
  const insight = detail.liveInsight;
  const comms = detail.activities.filter((item) => COMMS.has(item.type));

  function openTask(prefill) {
    setTask({
      title: prefill || `Follow up with ${client.organisation}`,
      clientId: client.id,
      assigneeId: user.id,
      priority: client.priority || "Medium",
      dueDate: client.nextFollowUp || plusDays(3),
      dueTime: "09:00",
      status: "To Do",
      notes: insight?.actions?.[0] || "",
      followUp: true,
    });
    setTaskOpen(true);
  }

  async function saveTask(event) {
    event.preventDefault();
    setBusy(true);
    setNotice("");
    try {
      await api("/api/tasks", { method: "POST", body: { ...task, assigneeId: Number(task.assigneeId), followUp: true } });
      setTaskOpen(false);
      setNotice("Follow-up task added. It is now on the task list.");
      await load();
      setTab("Tasks");
    } catch (err) {
      setError(err.message);
    } finally {
      setBusy(false);
    }
  }

  async function saveNote(event) {
    event.preventDefault();
    setBusy(true);
    try {
      setDetail(await api(`/api/clients/${id}/notes`, { method: "POST", body: { text: note } }));
      setNote("");
    } catch (err) {
      setError(err.message);
    } finally {
      setBusy(false);
    }
  }

  async function saveActivity(event) {
    event.preventDefault();
    setBusy(true);
    try {
      await api(`/api/clients/${id}/activities`, { method: "POST", body: activity });
      setActivity({ type: "Meeting", title: "", detail: "" });
      await load();
    } catch (err) {
      setError(err.message);
    } finally {
      setBusy(false);
    }
  }

  async function saveProfile(event) {
    event.preventDefault();
    setBusy(true);
    try {
      await api(`/api/clients/${id}`, {
        method: "PUT",
        body: { ...form, assigneeId: Number(form.assigneeId), progress: Number(form.progress) || 0 },
      });
      setEdit(false);
      await load();
    } catch (err) {
      setError(err.message);
    } finally {
      setBusy(false);
    }
  }

  return (
    <div className="stack">
      <Link className="back" to="/clients">← Clients</Link>
      {notice && <p className="success-note">{notice}</p>}
      <article className="card profile-hero">
        <div className="who large">
          <Avatar name={client.organisation} size={56} />
          <div>
            <h1>{client.organisation}</h1>
            <p>{client.industry || "Client"} · Since {formatDate(client.clientSince, user.dateFormat)}</p>
          </div>
        </div>
        <div className="hero-meta">
          <Badge value={client.status} />
          <Badge value={client.priority} />
          {client.followUpOverdue && <span className="badge overdue">Follow-up overdue</span>}
        </div>
        <div className="meta-grid">
          <Meta label="Account lead" value={client.assigneeName} />
          <Meta label="Contact" value={client.contactPerson} />
          <Meta label="Last interaction" value={formatDate(client.lastInteraction, user.dateFormat)} />
          <Meta label="Next follow-up" value={formatDate(client.nextFollowUp, user.dateFormat)} />
        </div>
        <div className="phase">
          <div className="card-label">Project phase · {client.phase}</div>
          <strong>{client.currentProject || "No project named"}</strong>
          <div className="bar"><span style={{ width: `${client.progress || 0}%` }} /></div>
          <small>{client.progress || 0}% · {client.daysSinceContact} days since last contact</small>
        </div>
        <div className="hero-actions">
          <button className="btn btn-ghost" onClick={() => setEdit(true)}>Edit profile</button>
          <button className="btn btn-glow" onClick={() => openTask()}>Create follow-up</button>
        </div>
      </article>

      <div className="tabs">
        {TABS.map((item) => (
          <button key={item} className={tab === item ? "on" : ""} onClick={() => setTab(item)}>{item}</button>
        ))}
      </div>

      {tab === "Overview" && (
        <div className="profile-grid">
          <div className="stack">
            <Info title="Company details" text={`${client.organisation}${client.industry ? ` · ${client.industry}` : ""}\n${client.email || ""}\n${client.phone || ""}`} />
            <Info title="Pain points" text={client.painPoints} />
            <Info title="Stakeholders" text={client.stakeholders} />
            <Info title="Requirements" text={client.requirements} />
            <Info title="Technical constraints" text={client.technicalConstraints} />
            <Info title="Compliance" text={client.compliance} />
            <Info title="Contracts" text={client.contracts} />
            <Info title="Notes" text={client.notes} />
          </div>
          <InsightPanel insight={insight} onTask={() => openTask(insight.actions?.[0])} />
        </div>
      )}

      {tab === "Activity" && (
        <div className="split">
          <Timeline items={detail.activities} pattern={user.dateFormat} />
          <form className="card stack" onSubmit={saveActivity}>
            <h2>Log an interaction</h2>
            <Field label="Type">
              <Select value={activity.type} onChange={(event) => setActivity({ ...activity, type: event.target.value })}>
                {["Meeting", "Call", "Email", "Proposal", "Follow-up", "Note"].map((item) => <option key={item}>{item}</option>)}
              </Select>
            </Field>
            <Field label="Title"><input value={activity.title} onChange={(event) => setActivity({ ...activity, title: event.target.value })} required /></Field>
            <Field label="Detail"><textarea value={activity.detail} onChange={(event) => setActivity({ ...activity, detail: event.target.value })} /></Field>
            <button className="btn btn-glow" disabled={busy}>Save activity</button>
          </form>
        </div>
      )}

      {tab === "Tasks" && (
        <div className="card">
          {detail.tasks.length === 0 && <Empty>No tasks for this client yet.</Empty>}
          <ul className="plain-list">
            {detail.tasks.map((item) => (
              <li key={item.id}>
                <div>
                  <strong>{item.title}</strong>
                  <span>{item.notes}</span>
                </div>
                <Badge value={item.priority} />
                <Badge value={item.status} />
                <small>{formatDate(item.dueDate, user.dateFormat)} · {item.assigneeName}</small>
              </li>
            ))}
          </ul>
        </div>
      )}

      {tab === "Communication" && (
        <div className="card">
          {comms.length === 0 && <Empty>No recorded calls, emails, or meetings yet.</Empty>}
          <Timeline items={comms} pattern={user.dateFormat} />
        </div>
      )}

      {tab === "Notes" && (
        <div className="split">
          <article className="card"><p className="preserve">{client.notes || "No internal notes yet."}</p></article>
          <form className="card stack" onSubmit={saveNote}>
            <h2>Add a note</h2>
            <textarea value={note} onChange={(event) => setNote(event.target.value)} placeholder="What should the next consultant know?" required />
            <button className="btn btn-glow" disabled={busy}>Save note</button>
          </form>
        </div>
      )}

      {tab === "AI Insights" && (
        <div className="stack">
          <InsightPanel insight={insight} onTask={() => openTask(insight.actions?.[0])} />
          <article className="card">
            <h2>Saved insights</h2>
            {detail.savedInsights.length === 0 && <Empty>Run a tool from AI Assistant to keep a record here.</Empty>}
            {detail.savedInsights.map((item) => (
              <div key={item.id} className="saved">
                <strong>{item.tool}</strong>
                <p>{item.summary}</p>
                <small>{formatWhen(item.createdAt)}</small>
              </div>
            ))}
          </article>
        </div>
      )}

      {taskOpen && (
        <Modal title="Create follow-up" onClose={() => setTaskOpen(false)}>
          <form className="stack" onSubmit={saveTask}>
            <Field label="Task"><input value={task.title} onChange={(event) => setTask({ ...task, title: event.target.value })} required /></Field>
            <Field label="Assign to">
              <Select value={task.assigneeId} onChange={(event) => setTask({ ...task, assigneeId: event.target.value })}>
                {staff.map((person) => <option key={person.id} value={person.id}>{person.name}</option>)}
              </Select>
            </Field>
            <Field label="Priority">
              <Select value={task.priority} onChange={(event) => setTask({ ...task, priority: event.target.value })}>
                {["Low", "Medium", "High"].map((item) => <option key={item}>{item}</option>)}
              </Select>
            </Field>
            <Field label="Due date"><input type="date" value={task.dueDate || ""} onChange={(event) => setTask({ ...task, dueDate: event.target.value })} /></Field>
            <Field label="Time"><input type="time" value={task.dueTime || ""} onChange={(event) => setTask({ ...task, dueTime: event.target.value })} /></Field>
            <Field label="Notes"><textarea value={task.notes} onChange={(event) => setTask({ ...task, notes: event.target.value })} /></Field>
            <button className="btn btn-glow" disabled={busy}>{busy ? "Saving…" : "Add to task list"}</button>
          </form>
        </Modal>
      )}

      {edit && form && (
        <Modal title="Edit client" onClose={() => setEdit(false)} wide>
          <form className="form-grid" onSubmit={saveProfile}>
            <Field label="Organisation"><input value={form.organisation} onChange={(event) => setForm({ ...form, organisation: event.target.value })} required /></Field>
            <Field label="Industry"><input value={form.industry || ""} onChange={(event) => setForm({ ...form, industry: event.target.value })} /></Field>
            <Field label="Contact"><input value={form.contactPerson} onChange={(event) => setForm({ ...form, contactPerson: event.target.value })} required /></Field>
            <Field label="Email"><input value={form.email || ""} onChange={(event) => setForm({ ...form, email: event.target.value })} /></Field>
            <Field label="Phone"><input value={form.phone || ""} onChange={(event) => setForm({ ...form, phone: event.target.value })} /></Field>
            <Field label="Consultant">
              <Select value={form.assigneeId} onChange={(event) => setForm({ ...form, assigneeId: event.target.value })}>
                {staff.map((person) => <option key={person.id} value={person.id}>{person.name}</option>)}
              </Select>
            </Field>
            <Field label="Status">
              <Select value={form.status} onChange={(event) => setForm({ ...form, status: event.target.value })}>
                {["New", "Active", "Pending", "At Risk", "Completed", "Inactive"].map((item) => <option key={item}>{item}</option>)}
              </Select>
            </Field>
            <Field label="Priority">
              <Select value={form.priority} onChange={(event) => setForm({ ...form, priority: event.target.value })}>
                {["Low", "Medium", "High"].map((item) => <option key={item}>{item}</option>)}
              </Select>
            </Field>
            <Field label="Next follow-up"><input type="date" value={form.nextFollowUp || ""} onChange={(event) => setForm({ ...form, nextFollowUp: event.target.value })} /></Field>
            <Field label="Project"><input value={form.currentProject || ""} onChange={(event) => setForm({ ...form, currentProject: event.target.value })} /></Field>
            <Field label="Phase">
              <Select value={form.phase} onChange={(event) => setForm({ ...form, phase: event.target.value })}>
                {["Discovery", "Planning", "Development", "Implementation", "On Hold", "Completed"].map((item) => <option key={item}>{item}</option>)}
              </Select>
            </Field>
            <Field label="Progress"><input type="number" min="0" max="100" value={form.progress} onChange={(event) => setForm({ ...form, progress: event.target.value })} /></Field>
            <div className="form-actions span-2">
              <button type="button" className="btn btn-ghost" onClick={() => setEdit(false)}>Cancel</button>
              <button className="btn btn-glow" disabled={busy}>Save changes</button>
            </div>
          </form>
        </Modal>
      )}
    </div>
  );
}

function toForm(client) {
  return {
    organisation: client.organisation,
    industry: client.industry,
    contactPerson: client.contactPerson,
    email: client.email,
    phone: client.phone,
    assigneeId: client.assigneeId,
    status: client.status,
    priority: client.priority,
    nextFollowUp: client.nextFollowUp,
    currentProject: client.currentProject,
    phase: client.phase,
    progress: client.progress,
    notes: client.notes,
    painPoints: client.painPoints,
    stakeholders: client.stakeholders,
    requirements: client.requirements,
    technicalConstraints: client.technicalConstraints,
    compliance: client.compliance,
    contracts: client.contracts,
  };
}

function Meta({ label, value }) {
  return (
    <div>
      <span>{label}</span>
      <strong>{value || "—"}</strong>
    </div>
  );
}

function Info({ title, text }) {
  return (
    <article className="card info-row">
      <h3>{title}</h3>
      <p className="preserve">{text || "Nothing recorded yet."}</p>
    </article>
  );
}

function InsightPanel({ insight, onTask }) {
  if (!insight) return null;
  return (
    <article className="card glow-card">
      <p className="eyebrow">AI client summary</p>
      <h2>{insight.summary}</h2>
      {insight.risk && <p className="risk-line">{insight.risk}</p>}
      {insight.opportunity && <p className="good-line">{insight.opportunity}</p>}
      {insight.actions?.length > 0 && (
        <ul className="checks">
          {insight.actions.map((action) => <li key={action}>{action}</li>)}
        </ul>
      )}
      <button className="btn btn-glow" onClick={onTask}>Turn the first action into a task</button>
    </article>
  );
}

function Timeline({ items, pattern }) {
  if (!items.length) return <Empty>No activity recorded.</Empty>;
  return (
    <ol className="timeline">
      {items.map((item) => (
        <li key={item.id}>
          <span className="timeline-icon" title={item.type} aria-label={item.type}>
            <Icon name={ACTIVITY_ICONS[item.type] || "note"} size={17} />
          </span>
          <div>
            <strong>{item.title}</strong>
            <p>{item.detail}</p>
            <small>{formatWhen(item.occurredOn)} · {item.actor}</small>
          </div>
        </li>
      ))}
    </ol>
  );
}
