import { useEffect, useState } from "react";
import { Link, useSearchParams } from "react-router-dom";
import { api } from "../api";
import { useAuth } from "../context/AuthContext";
import { Badge, Empty, ErrorNote, Select } from "../components/ui";
import { Icon } from "../icons";
import { formatWhen } from "../utils";

const TOOLS = [
  {
    id: "meeting",
    path: "/api/ai/meeting",
    title: "Analyse meeting notes",
    text: "Summarise notes into decisions and follow-ups.",
    icon: "note",
    needsNotes: true,
  },
  {
    id: "actions",
    path: "/api/ai/actions",
    title: "Suggest next actions",
    text: "Next steps from open work and recent activity.",
    icon: "spark",
  },
  {
    id: "follow-up",
    path: "/api/ai/follow-up",
    title: "Check follow-up",
    text: "Flag silence, overdue dates, and unanswered work.",
    icon: "calendar",
  },
  {
    id: "summary",
    path: "/api/ai/summary",
    title: "Client summary",
    text: "A short read another consultant can pick up.",
    icon: "user",
  },
  {
    id: "opportunities",
    path: "/api/ai/opportunities",
    title: "Find opportunities",
    text: "A service worth proposing from the record.",
    icon: "chart",
  },
];

export default function AiAssistant() {
  const { user } = useAuth();
  const [params] = useSearchParams();
  const [clients, setClients] = useState([]);
  const [clientId, setClientId] = useState(params.get("client") || "");
  const [history, setHistory] = useState([]);
  const [notes, setNotes] = useState("");
  const [active, setActive] = useState(null);
  const [result, setResult] = useState(null);
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);

  useEffect(() => {
    Promise.all([api("/api/clients"), api("/api/ai/history")])
      .then(([book, rows]) => {
        setClients(book);
        setHistory(rows);
        if (!clientId && book[0]) setClientId(String(book[0].id));
      })
      .catch((err) => setError(err.message));
  }, []);

  const firstName = user?.name?.trim().split(/\s+/)[0] || "there";
  const selectedClient = clients.find((client) => String(client.id) === String(clientId));
  const activeTool = TOOLS.find((tool) => tool.id === active);

  function choose(tool) {
    setActive(tool.id);
    setError("");
  }

  async function run(tool) {
    setActive(tool.id);
    if (!clientId) {
      setError("Choose a client first.");
      return;
    }
    if (tool.needsNotes && !notes.trim()) {
      setError("Paste the meeting notes before running this tool.");
      return;
    }
    setBusy(true);
    setError("");
    try {
      const body = tool.needsNotes ? { clientId: Number(clientId), notes } : { clientId: Number(clientId) };
      const next = await api(tool.path, { method: "POST", body });
      setResult(next);
      setHistory(await api("/api/ai/history"));
    } catch (err) {
      setError(err.message);
    } finally {
      setBusy(false);
    }
  }

  return (
      <div className="ai-page">
      <header className="ai-hero">
        <h1>How can I help, {firstName}?</h1>
        <p>Choose a tool for this client. You decide what to save.</p>
      </header>

      <ErrorNote>{error}</ErrorNote>

      <section className="ai-tools">
        {TOOLS.map((tool) => (
          <article
            key={tool.id}
            className={`ai-tool ${active === tool.id ? "selected" : ""}`}
            onClick={() => choose(tool)}
          >
            <span className="ai-tool-icon"><Icon name={tool.icon} size={16} /></span>
            <h2>{tool.title}</h2>
            <p>{tool.text}</p>
            <button
              type="button"
              className="ai-pill"
              disabled={busy}
              onClick={(event) => {
                event.stopPropagation();
                run(tool);
              }}
            >
              {busy && active === tool.id ? "Working…" : "Use tool"}
            </button>
          </article>
        ))}
      </section>

      {result && (
        <article className="card result">
          <div className="card-head">
            <div>
              <p className="eyebrow">{result.tool}</p>
              <h2>{result.clientName}</h2>
            </div>
            <Badge value={result.risk || "Reviewed"} />
          </div>
          <p className="lead">{result.summary}</p>
          {result.bullets?.length > 0 && (
            <ul className="checks">
              {result.bullets.map((item) => <li key={item}>{item}</li>)}
            </ul>
          )}
          {result.actions?.length > 0 && (
            <>
              <h3>Suggested actions</h3>
              <ul className="checks">
                {result.actions.map((item) => <li key={item}>{item}</li>)}
              </ul>
            </>
          )}
          {result.opportunity && <p className="good-line">{result.opportunity}</p>}
          <Link className="btn btn-glow" to={`/clients/${result.clientId}`}>Open client and create the follow-up</Link>
        </article>
      )}

      <article className="card">
        <div className="card-head">
          <h2>Recent AI activity</h2>
        </div>
        {history.length === 0 && <Empty>No AI output has been saved yet.</Empty>}
        <div className="table-wrap">
          <table className="data-table">
            <thead>
              <tr>
                <th>Tool</th>
                <th>Client</th>
                <th>Source</th>
                <th>Generated</th>
              </tr>
            </thead>
            <tbody>
              {history.map((item) => (
                <tr key={item.id} onClick={() => setResult(item)}>
                  <td>{item.tool}</td>
                  <td>{item.clientName}</td>
                  <td>{item.source}</td>
                  <td>{formatWhen(item.createdAt)}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </article>

      <form
        className="ai-prompt"
        onSubmit={(event) => {
          event.preventDefault();
          if (activeTool) run(activeTool);
        }}
      >
        <label className="ai-client">
          <span>Client</span>
          <Select value={clientId} onChange={(event) => setClientId(event.target.value)} aria-label="Client">
            {clients.map((client) => <option key={client.id} value={client.id}>{client.organisation}</option>)}
          </Select>
        </label>
        {activeTool?.needsNotes ? (
          <textarea
            className="ai-notes"
            value={notes}
            onChange={(event) => setNotes(event.target.value)}
            placeholder="Paste meeting notes"
            aria-label="Meeting notes"
          />
        ) : (
          <p className="ai-prompt-hint">
            {selectedClient ? `Working with ${selectedClient.organisation}.` : "Choose a client, then use a tool."}
          </p>
        )}
      </form>
    </div>
  );
}
