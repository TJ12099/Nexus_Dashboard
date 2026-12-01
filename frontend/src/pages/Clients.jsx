import { useEffect, useState } from "react";
import { useNavigate, useSearchParams } from "react-router-dom";
import { api } from "../api";
import { useAuth } from "../context/AuthContext";
import { Avatar, Badge, Empty, ErrorNote, Field, Modal, Select } from "../components/ui";
import { Icon } from "../icons";
import { formatDate, plusDays } from "../utils";

const STATUSES = ["", "New", "Active", "Pending", "At Risk", "Completed", "Inactive"];
const PRIORITIES = ["", "Low", "Medium", "High"];
const PHASES = ["Discovery", "Planning", "Development", "Implementation", "On Hold", "Completed"];

const blankClient = {
  organisation: "",
  industry: "",
  contactPerson: "",
  email: "",
  phone: "",
  assigneeId: "",
  status: "New",
  priority: "Medium",
  nextFollowUp: plusDays(7),
  currentProject: "",
  phase: "Discovery",
  progress: 0,
  notes: "",
  painPoints: "",
  stakeholders: "",
  requirements: "",
  technicalConstraints: "",
  compliance: "",
  contracts: "",
};

export default function Clients() {
  const { user } = useAuth();
  const navigate = useNavigate();
  const [params, setParams] = useSearchParams();
  const [rows, setRows] = useState([]);
  const [staff, setStaff] = useState([]);
  const [error, setError] = useState("");
  const [q, setQ] = useState(params.get("q") || "");
  const [status, setStatus] = useState("");
  const [priority, setPriority] = useState("");
  const [assigneeId, setAssigneeId] = useState("");
  const [open, setOpen] = useState(false);
  const [form, setForm] = useState(blankClient);
  const [formError, setFormError] = useState("");
  const [saving, setSaving] = useState(false);

  async function load() {
    const query = new URLSearchParams();
    const term = params.get("q") || "";
    if (term) query.set("q", term);
    if (status) query.set("status", status);
    if (priority) query.set("priority", priority);
    if (assigneeId) query.set("assigneeId", assigneeId);
    const suffix = query.toString() ? `?${query}` : "";
    setRows(await api(`/api/clients${suffix}`));
  }

  useEffect(() => {
    api("/api/users").then(setStaff).catch((err) => setError(err.message));
  }, []);

  useEffect(() => {
    setQ(params.get("q") || "");
    load().catch((err) => setError(err.message));
  }, [params, status, priority, assigneeId]);

  function search(event) {
    event.preventDefault();
    const next = new URLSearchParams(params);
    if (q.trim()) next.set("q", q.trim());
    else next.delete("q");
    setParams(next);
  }

  function setField(key, value) {
    setForm((current) => ({ ...current, [key]: value }));
  }

  async function create(event) {
    event.preventDefault();
    setSaving(true);
    setFormError("");
    try {
      const created = await api("/api/clients", {
        method: "POST",
        body: { ...form, assigneeId: Number(form.assigneeId || user.id), progress: Number(form.progress) || 0 },
      });
      setOpen(false);
      setForm({ ...blankClient, nextFollowUp: plusDays(7) });
      navigate(`/clients/${created.id}`);
    } catch (err) {
      setFormError(err.message);
    } finally {
      setSaving(false);
    }
  }

  return (
    <div className="stack">
      <div className="page-head">
        <div>
          <h1>Clients</h1>
          <p>Every relationship in one list.</p>
        </div>
        <button className="btn btn-glow" onClick={() => setOpen(true)}><Icon name="plus" /> New client</button>
      </div>

      <div className="toolbar">
        <form className="search inline" onSubmit={search}>
          <Icon name="search" />
          <input value={q} onChange={(event) => setQ(event.target.value)} placeholder="Name, industry, or consultant" />
        </form>
        <Select value={status} onChange={(event) => setStatus(event.target.value)} aria-label="Status">
          {STATUSES.map((item) => <option key={item || "all"} value={item}>{item || "All statuses"}</option>)}
        </Select>
        <Select value={priority} onChange={(event) => setPriority(event.target.value)} aria-label="Priority">
          {PRIORITIES.map((item) => <option key={item || "all"} value={item}>{item || "All priorities"}</option>)}
        </Select>
        <Select value={assigneeId} onChange={(event) => setAssigneeId(event.target.value)} aria-label="Consultant">
          <option value="">All consultants</option>
          {staff.map((person) => <option key={person.id} value={person.id}>{person.name}</option>)}
        </Select>
      </div>
      <ErrorNote>{error}</ErrorNote>

      <div className="card table-wrap">
        <table className="data-table">
          <thead>
            <tr>
              <th>Client</th>
              <th>Industry</th>
              <th>Account lead</th>
              <th>Project phase</th>
              <th>Status</th>
              <th>Priority</th>
              <th>Last contact</th>
            </tr>
          </thead>
          <tbody>
            {rows.map((client) => (
              <tr key={client.id} onClick={() => navigate(`/clients/${client.id}`)}>
                <td>
                  <div className="who">
                    <Avatar name={client.organisation} size={34} />
                    <div>
                      <strong>{client.organisation}</strong>
                      <small>{client.contactPerson}</small>
                    </div>
                  </div>
                </td>
                <td>{client.industry || "—"}</td>
                <td>
                  <div className="who">
                    <Avatar name={client.assigneeName} size={28} />
                    {client.assigneeName}
                  </div>
                </td>
                <td>{client.phase}</td>
                <td><Badge value={client.status} /></td>
                <td><Badge value={client.priority} /></td>
                <td>{formatDate(client.lastInteraction, user.dateFormat)}</td>
              </tr>
            ))}
          </tbody>
        </table>
        {rows.length === 0 && <Empty>No clients match this search.</Empty>}
        <footer className="table-foot">Showing {rows.length} client{rows.length === 1 ? "" : "s"}</footer>
      </div>

      {open && (
        <Modal title="New client" onClose={() => setOpen(false)} wide>
          <form className="form-grid" onSubmit={create}>
            <Field label="Organisation"><input value={form.organisation} onChange={(event) => setField("organisation", event.target.value)} required /></Field>
            <Field label="Industry"><input value={form.industry} onChange={(event) => setField("industry", event.target.value)} /></Field>
            <Field label="Contact person"><input value={form.contactPerson} onChange={(event) => setField("contactPerson", event.target.value)} required /></Field>
            <Field label="Email"><input type="email" value={form.email} onChange={(event) => setField("email", event.target.value)} /></Field>
            <Field label="Phone"><input value={form.phone} onChange={(event) => setField("phone", event.target.value)} /></Field>
            <Field label="Assigned consultant">
              <Select value={form.assigneeId} onChange={(event) => setField("assigneeId", event.target.value)}>
                <option value="">Me</option>
                {staff.map((person) => <option key={person.id} value={person.id}>{person.name}</option>)}
              </Select>
            </Field>
            <Field label="Status">
              <Select value={form.status} onChange={(event) => setField("status", event.target.value)}>
                {STATUSES.filter(Boolean).map((item) => <option key={item}>{item}</option>)}
              </Select>
            </Field>
            <Field label="Priority">
              <Select value={form.priority} onChange={(event) => setField("priority", event.target.value)}>
                {PRIORITIES.filter(Boolean).map((item) => <option key={item}>{item}</option>)}
              </Select>
            </Field>
            <Field label="Next follow-up"><input type="date" value={form.nextFollowUp} onChange={(event) => setField("nextFollowUp", event.target.value)} /></Field>
            <Field label="Current project"><input value={form.currentProject} onChange={(event) => setField("currentProject", event.target.value)} /></Field>
            <Field label="Phase">
              <Select value={form.phase} onChange={(event) => setField("phase", event.target.value)}>
                {PHASES.map((item) => <option key={item}>{item}</option>)}
              </Select>
            </Field>
            <Field label="Progress %"><input type="number" min="0" max="100" value={form.progress} onChange={(event) => setField("progress", event.target.value)} /></Field>
            <Field label="Pain points"><textarea value={form.painPoints} onChange={(event) => setField("painPoints", event.target.value)} /></Field>
            <Field label="Stakeholders"><textarea value={form.stakeholders} onChange={(event) => setField("stakeholders", event.target.value)} /></Field>
            <Field label="Requirements"><textarea value={form.requirements} onChange={(event) => setField("requirements", event.target.value)} /></Field>
            <Field label="Technical constraints"><textarea value={form.technicalConstraints} onChange={(event) => setField("technicalConstraints", event.target.value)} /></Field>
            <Field label="Compliance"><textarea value={form.compliance} onChange={(event) => setField("compliance", event.target.value)} /></Field>
            <Field label="Contracts"><textarea value={form.contracts} onChange={(event) => setField("contracts", event.target.value)} /></Field>
            <div className="span-2">
              <Field label="Notes"><textarea value={form.notes} onChange={(event) => setField("notes", event.target.value)} /></Field>
            </div>
            <ErrorNote>{formError}</ErrorNote>
            <div className="form-actions span-2">
              <button type="button" className="btn btn-ghost" onClick={() => setOpen(false)}>Cancel</button>
              <button className="btn btn-glow" disabled={saving}>{saving ? "Saving…" : "Create client"}</button>
            </div>
          </form>
        </Modal>
      )}
    </div>
  );
}
