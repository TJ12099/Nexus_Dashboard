import { useEffect, useState } from "react";
import { Link, useOutletContext } from "react-router-dom";
import { api } from "../api";
import { useAuth } from "../context/AuthContext";
import { Badge, Empty, ErrorNote, Field, Modal, Select } from "../components/ui";
import { Icon } from "../icons";
import { formatDate, plusDays } from "../utils";

const STATUSES = ["", "To Do", "In Progress", "Completed", "Overdue"];
const PRIORITIES = ["", "Low", "Medium", "High"];

export default function Tasks() {
  const { user } = useAuth();
  const { reloadAlerts } = useOutletContext() || {};
  const [rows, setRows] = useState([]);
  const [clients, setClients] = useState([]);
  const [staff, setStaff] = useState([]);
  const [status, setStatus] = useState("");
  const [priority, setPriority] = useState("");
  const [assigneeId, setAssigneeId] = useState("");
  const [error, setError] = useState("");
  const [open, setOpen] = useState(false);
  const [busy, setBusy] = useState(false);
  const [form, setForm] = useState({
    title: "",
    clientId: "",
    assigneeId: "",
    priority: "Medium",
    dueDate: plusDays(3),
    dueTime: "",
    status: "To Do",
    notes: "",
    followUp: true,
  });

  async function load() {
    const query = new URLSearchParams();
    if (status) query.set("status", status);
    if (priority) query.set("priority", priority);
    if (assigneeId) query.set("assigneeId", assigneeId);
    const suffix = query.toString() ? `?${query}` : "";
    setRows(await api(`/api/tasks${suffix}`));
  }

  useEffect(() => {
    Promise.all([api("/api/clients"), api("/api/users")])
      .then(([book, people]) => {
        setClients(book);
        setStaff(people);
      })
      .catch((err) => setError(err.message));
  }, []);

  useEffect(() => {
    load().catch((err) => setError(err.message));
  }, [status, priority, assigneeId]);

  async function create(event) {
    event.preventDefault();
    setBusy(true);
    setError("");
    try {
      await api("/api/tasks", {
        method: "POST",
        body: {
          ...form,
          clientId: Number(form.clientId),
          assigneeId: Number(form.assigneeId || user.id),
          followUp: Boolean(form.followUp),
        },
      });
      setOpen(false);
      setForm({ ...form, title: "", notes: "" });
      await load();
      reloadAlerts?.();
    } catch (err) {
      setError(err.message);
    } finally {
      setBusy(false);
    }
  }

  async function setStatusOf(task, next) {
    await api(`/api/tasks/${task.id}`, { method: "PATCH", body: { status: next } });
    await load();
    reloadAlerts?.();
  }

  return (
    <div className="stack">
      <div className="page-head">
        <div>
          <h1>Tasks</h1>
          <p>Follow-ups and delivery work.</p>
        </div>
        <button className="btn btn-glow" onClick={() => setOpen(true)}><Icon name="plus" /> New task</button>
      </div>
      <div className="toolbar">
        <Select value={status} onChange={(event) => setStatus(event.target.value)} aria-label="Task status">
          {STATUSES.map((item) => <option key={item || "all"} value={item}>{item || "All statuses"}</option>)}
        </Select>
        <Select value={priority} onChange={(event) => setPriority(event.target.value)} aria-label="Priority">
          {PRIORITIES.map((item) => <option key={item || "all"} value={item}>{item || "All priorities"}</option>)}
        </Select>
        <Select value={assigneeId} onChange={(event) => setAssigneeId(event.target.value)} aria-label="Assignee">
          <option value="">Everyone</option>
          {staff.map((person) => <option key={person.id} value={person.id}>{person.name}</option>)}
        </Select>
      </div>
      <ErrorNote>{error}</ErrorNote>
      <div className="task-board">
        {rows.length === 0 && <Empty>No tasks match these filters.</Empty>}
        {rows.map((task) => (
          <article key={task.id} className={`card task-card ${task.pastDue ? "late" : ""}`}>
            <div className="task-top">
              <div className="task-tags">
                <Badge value={task.priority} />
                {task.followUp && <span className="badge follow">Follow-up</span>}
              </div>
              <Badge value={task.status} />
            </div>
            <div className="task-main">
              <h2>{task.title}</h2>
              <Link to={`/clients/${task.clientId}`}>{task.clientName}</Link>
            </div>
            <div className="task-meta">
              <footer>
                <span>Due {formatDate(task.dueDate, user.dateFormat)}{task.dueTime ? ` · ${task.dueTime}` : ""}</span>
                <span>{task.assigneeName}</span>
              </footer>
              {task.notes && <p>{task.notes}</p>}
            </div>
            <Field label="Update status">
              <Select value={task.status} onChange={(event) => setStatusOf(task, event.target.value)}>
                {STATUSES.filter(Boolean).map((item) => <option key={item}>{item}</option>)}
              </Select>
            </Field>
          </article>
        ))}
      </div>

      {open && (
        <Modal title="New task" onClose={() => setOpen(false)}>
          <form className="stack" onSubmit={create}>
            <Field label="Title"><input value={form.title} onChange={(event) => setForm({ ...form, title: event.target.value })} required /></Field>
            <Field label="Client">
              <Select value={form.clientId} onChange={(event) => setForm({ ...form, clientId: event.target.value })} required>
                <option value="">Choose a client</option>
                {clients.map((client) => <option key={client.id} value={client.id}>{client.organisation}</option>)}
              </Select>
            </Field>
            <Field label="Assign to">
              <Select value={form.assigneeId} onChange={(event) => setForm({ ...form, assigneeId: event.target.value })}>
                <option value="">Me</option>
                {staff.map((person) => <option key={person.id} value={person.id}>{person.name}</option>)}
              </Select>
            </Field>
            <Field label="Priority">
              <Select value={form.priority} onChange={(event) => setForm({ ...form, priority: event.target.value })}>
                {PRIORITIES.filter(Boolean).map((item) => <option key={item}>{item}</option>)}
              </Select>
            </Field>
            <Field label="Due date"><input type="date" value={form.dueDate} onChange={(event) => setForm({ ...form, dueDate: event.target.value })} /></Field>
            <Field label="Time"><input type="time" value={form.dueTime} onChange={(event) => setForm({ ...form, dueTime: event.target.value })} /></Field>
            <Field label="Status">
              <Select value={form.status} onChange={(event) => setForm({ ...form, status: event.target.value })}>
                {STATUSES.filter(Boolean).map((item) => <option key={item}>{item}</option>)}
              </Select>
            </Field>
            <Field label="Notes"><textarea value={form.notes} onChange={(event) => setForm({ ...form, notes: event.target.value })} /></Field>
            <label className="checkline">
              <input type="checkbox" checked={form.followUp} onChange={(event) => setForm({ ...form, followUp: event.target.checked })} />
              This is a client follow-up
            </label>
            <button className="btn btn-glow" disabled={busy}>{busy ? "Saving…" : "Create task"}</button>
          </form>
        </Modal>
      )}
    </div>
  );
}
