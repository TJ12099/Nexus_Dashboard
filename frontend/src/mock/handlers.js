import { createSeed } from "./seed";

const STORE_KEY = "nexus_demo_store_v1";
const PASSWORD = "nexus2026";

function today() {
  const date = new Date();
  date.setHours(12, 0, 0, 0);
  return date;
}

function dayOnly(iso) {
  if (!iso) return null;
  return new Date(`${iso.slice(0, 10)}T12:00:00`);
}

function daysBetween(from, to) {
  return Math.round((to.getTime() - from.getTime()) / 86400000);
}

function monogram(name = "") {
  const parts = name.trim().split(/\s+/).filter(Boolean);
  if (!parts.length) return "?";
  return `${parts[0][0]}${parts[1] ? parts[1][0] : ""}`.toUpperCase();
}

function loadStore() {
  try {
    const raw = localStorage.getItem(STORE_KEY);
    if (raw) return JSON.parse(raw);
  } catch {
    /* ignore */
  }
  const seed = createSeed();
  saveStore(seed);
  return seed;
}

function saveStore(store) {
  localStorage.setItem(STORE_KEY, JSON.stringify(store));
}

function fail(message, status = 400) {
  const error = new Error(message);
  error.status = status;
  throw error;
}

function restoreSession(store, token) {
  if (store.sessionUserId) return;
  const match = String(token || "").match(/^demo-(\d+)$/);
  if (!match) return;
  store.sessionUserId = Number(match[1]);
  saveStore(store);
}

function currentUser(store, token) {
  restoreSession(store, token);
  const user = store.staff.find((person) => person.id === store.sessionUserId);
  if (!user) fail("Please sign in again.", 401);
  return user;
}

function decorateClient(client) {
  const now = today();
  const next = dayOnly(client.nextFollowUp);
  const last = dayOnly(client.lastInteraction) || now;
  return {
    ...client,
    followUpOverdue: Boolean(next && next < now),
    daysSinceContact: Math.max(0, daysBetween(last, now)),
  };
}

function decorateTask(task, clients) {
  const client = clients.find((row) => row.id === task.clientId);
  const due = dayOnly(task.dueDate);
  const pastDue = Boolean(due && due < today() && task.status !== "Completed");
  return {
    ...task,
    clientName: client?.organisation || "Unknown",
    pastDue: pastDue || task.status === "Overdue",
  };
}

function decorateActivity(activity, clients) {
  const client = clients.find((row) => row.id === activity.clientId);
  return {
    ...activity,
    clientName: client?.organisation || "Unknown",
  };
}

function statusBreakdown(clients) {
  const order = ["New", "Active", "Pending", "At Risk", "Completed", "Inactive"];
  return order.map((label) => ({
    label,
    value: clients.filter((client) => client.status === label).length,
  }));
}

function insights(clients) {
  const lines = [];
  for (const client of clients) {
    if (client.status === "At Risk") {
      lines.push({ tone: "bad", text: `${client.organisation} is at risk and needs a recovery plan.`, clientId: client.id });
    } else if (decorateClient(client).followUpOverdue) {
      lines.push({ tone: "warn", text: `${client.organisation} has an overdue follow-up.`, clientId: client.id });
    } else if (client.status === "Pending" && client.priority === "High") {
      lines.push({ tone: "info", text: `${client.organisation} is a high-priority opportunity waiting on a decision.`, clientId: client.id });
    }
  }
  return lines.slice(0, 5);
}

function watchlist(clients) {
  const items = [];
  for (const client of clients) {
    const view = decorateClient(client);
    if (client.status === "At Risk" || view.followUpOverdue) {
      items.push({
        id: client.id,
        name: client.organisation,
        industry: client.industry,
        assignee: client.assigneeName,
        group: "urgent",
        metric: view.followUpOverdue ? "Overdue follow-up" : "Needs attention",
        tone: "bad",
        detail: client.notes,
      });
    }
    if (client.status === "At Risk") {
      items.push({
        id: client.id,
        name: client.organisation,
        industry: client.industry,
        assignee: client.assigneeName,
        group: "risk",
        metric: "At risk",
        tone: "bad",
        detail: client.notes,
      });
    }
    if (client.status === "Pending" || client.status === "New") {
      items.push({
        id: client.id,
        name: client.organisation,
        industry: client.industry,
        assignee: client.assigneeName,
        group: "opportunity",
        metric: client.status,
        tone: "good",
        detail: client.currentProject,
      });
    }
  }
  return items;
}

function portfolio(clients) {
  return clients.slice(0, 8).map((client) => ({
    id: client.id,
    name: client.organisation,
    industry: client.industry,
    status: client.status,
    footnote: client.currentProject,
    initials: monogram(client.organisation),
    tone: client.status === "At Risk" ? "bad" : client.status === "Active" ? "good" : "neutral",
  }));
}

function buildDashboard(store, token) {
  const user = currentUser(store, token);
  const clients = store.clients;
  const tasks = store.tasks.map((task) => decorateTask(task, clients));
  const activities = store.activities.map((activity) => decorateActivity(activity, clients));
  const now = new Date();

  return {
    greetingName: user.name.split(/\s+/)[0],
    kpis: {
      totalClients: clients.length,
      activeClients: clients.filter((client) => client.status === "Active").length,
      atRiskClients: clients.filter((client) => client.status === "At Risk").length,
      pendingFollowUps: clients.filter((client) => decorateClient(client).followUpOverdue).length,
      outstandingTasks: tasks.filter((task) => task.status !== "Completed").length,
      upcomingMeetings: activities.filter((activity) => {
        if (activity.type !== "Meeting" || !activity.occurredOn) return false;
        const when = new Date(activity.occurredOn);
        return when > now && when < new Date(now.getTime() + 14 * 86400000);
      }).length,
    },
    insights: insights(clients),
    watchlist: watchlist(clients),
    portfolio: portfolio(clients),
    upcomingTasks: tasks
      .filter((task) => task.status !== "Completed")
      .sort((a, b) => String(a.dueDate || "9999").localeCompare(String(b.dueDate || "9999")))
      .slice(0, 5),
    recentActivity: activities
      .filter((activity) => activity.occurredOn && new Date(activity.occurredOn) <= now)
      .sort((a, b) => String(b.occurredOn).localeCompare(String(a.occurredOn)))
      .slice(0, 6),
    activityTrend: store.activityTrend,
    statusBreakdown: statusBreakdown(clients),
  };
}

function buildReports(store, token) {
  currentUser(store, token);
  const clients = store.clients.map(decorateClient);
  const tasks = store.tasks;
  const openTasks = tasks.filter((task) => task.status !== "Completed");
  const overdueFollowUps = clients.filter((client) => client.followUpOverdue).length;
  const followUps = tasks.filter((task) => task.followUp);
  const completedFollowUps = followUps.filter((task) => task.status === "Completed").length;

  return {
    totalClients: clients.length,
    activeClients: clients.filter((client) => client.status === "Active").length,
    inactiveClients: clients.filter((client) => client.status === "Inactive").length,
    atRiskClients: clients.filter((client) => client.status === "At Risk").length,
    outstandingTasks: openTasks.length,
    overdueFollowUps,
    followUpCompletion: followUps.length ? Math.round((completedFollowUps / followUps.length) * 100) : 0,
    statusBreakdown: statusBreakdown(store.clients),
    activityTrend: store.activityTrend,
    growth: [
      { label: "New this quarter", value: clients.filter((client) => client.status === "New").length },
      { label: "Pending decisions", value: clients.filter((client) => client.status === "Pending").length },
      { label: "Completed", value: clients.filter((client) => client.status === "Completed").length },
    ],
    atRisk: clients.filter((client) => client.status === "At Risk"),
  };
}

function liveInsight(client) {
  const overdue = decorateClient(client).followUpOverdue;
  return {
    id: null,
    tool: "summary",
    clientId: client.id,
    clientName: client.organisation,
    summary: `${client.organisation} is ${client.status.toLowerCase()} on ${client.currentProject}. ${client.notes}`,
    bullets: [
      `Priority: ${client.priority}`,
      `Phase: ${client.phase} · ${client.progress}%`,
      overdue ? "Follow-up is overdue." : `Next follow-up: ${client.nextFollowUp || "not set"}`,
    ],
    actions: [
      `Call ${client.contactPerson} about ${client.currentProject}.`,
      "Update the notes after the next touchpoint.",
    ],
    risk: client.status === "At Risk" || overdue ? "Attention needed soon." : "Stable for now.",
    opportunity: client.requirements,
    source: "Portfolio demo rules",
    createdAt: new Date().toISOString().slice(0, 19),
  };
}

function runAi(store, tool, clientId, notes) {
  const client = store.clients.find((row) => row.id === Number(clientId));
  if (!client) fail("Client not found.", 404);

  const templates = {
    meeting: {
      summary: `Meeting notes for ${client.organisation} distilled into decisions and follow-ups.`,
      bullets: [
        notes?.trim()?.slice(0, 120) || "No notes were pasted, so this uses the current client record.",
        `${client.contactPerson} remains the main contact.`,
        `Project focus: ${client.currentProject}.`,
      ],
      actions: [`Send a recap to ${client.contactPerson}.`, "Log the agreed next date on the client profile."],
      risk: "Unconfirmed owners can slow the next step.",
      opportunity: "A clear recap keeps momentum after the meeting.",
    },
    actions: {
      summary: `Next actions for ${client.organisation} based on open work.`,
      bullets: [
        `Status is ${client.status} at ${client.progress}% of ${client.phase}.`,
        client.painPoints,
        `Assigned to ${client.assigneeName}.`,
      ],
      actions: [`Book time with ${client.contactPerson}.`, "Confirm the commercial next step.", "Update the task list after the call."],
      risk: decorateClient(client).followUpOverdue ? "Follow-up is already overdue." : "Silence could cool the opportunity.",
      opportunity: client.requirements,
    },
    "follow-up": {
      summary: `Follow-up check for ${client.organisation}.`,
      bullets: [
        `Last interaction: ${client.lastInteraction || "unknown"}.`,
        `Next follow-up: ${client.nextFollowUp || "not set"}.`,
        decorateClient(client).followUpOverdue ? "This follow-up is overdue." : "The follow-up date is still ahead.",
      ],
      actions: ["Send a short check-in email today.", "Offer two meeting slots this week."],
      risk: decorateClient(client).followUpOverdue ? "Overdue contact increases churn risk." : "Low for now.",
      opportunity: "A timely touchpoint can reopen stalled decisions.",
    },
    summary: {
      summary: liveInsight(client).summary,
      bullets: liveInsight(client).bullets,
      actions: liveInsight(client).actions,
      risk: liveInsight(client).risk,
      opportunity: liveInsight(client).opportunity,
    },
    opportunities: {
      summary: `Service opportunity for ${client.organisation}.`,
      bullets: [
        client.requirements,
        client.painPoints,
        `Industry context: ${client.industry}.`,
      ],
      actions: ["Draft a one-page proposal outline.", "Align with the assigned consultant before outreach."],
      risk: "Budget or sponsor changes could delay buy-in.",
      opportunity: client.requirements,
    },
  };

  const picked = templates[tool] || templates.summary;
  const record = {
    id: store.nextIds.ai++,
    tool,
    clientId: client.id,
    clientName: client.organisation,
    summary: picked.summary,
    bullets: picked.bullets,
    actions: picked.actions,
    risk: picked.risk,
    opportunity: picked.opportunity,
    source: "Portfolio demo rules",
    createdAt: new Date().toISOString().slice(0, 19),
  };
  store.aiHistory.unshift(record);
  saveStore(store);
  return record;
}

function parsePath(path) {
  const url = new URL(path, "http://local.demo");
  return { pathname: url.pathname, searchParams: url.searchParams };
}

export async function mockApi(path, { method = "GET", body, token } = {}) {
  await new Promise((resolve) => setTimeout(resolve, 120));
  const store = loadStore();
  const { pathname, searchParams } = parsePath(path);
  const verb = method.toUpperCase();
  const requireUser = () => currentUser(store, token);

  if (pathname === "/api/auth/login" && verb === "POST") {
    const email = String(body?.email || "").trim().toLowerCase();
    const password = String(body?.password || "");
    const account = store.staff.find((person) => person.email.toLowerCase() === email);
    if (!account || password !== PASSWORD) fail("Email or password is incorrect.", 401);
    store.sessionUserId = account.id;
    saveStore(store);
    return { token: `demo-${account.id}`, user: account };
  }

  if (pathname === "/api/auth/logout" && verb === "POST") {
    store.sessionUserId = null;
    saveStore(store);
    return { ok: true };
  }

  if (pathname === "/api/auth/me" && verb === "GET") {
    return requireUser();
  }

  if (pathname === "/api/auth/me" && verb === "PUT") {
    const account = requireUser();
    Object.assign(account, {
      name: body.name ?? account.name,
      title: body.title ?? account.title,
      department: body.department ?? account.department,
      phone: body.phone ?? account.phone,
      notifyFollowUps: body.notifyFollowUps ?? account.notifyFollowUps,
      notifyMeetings: body.notifyMeetings ?? account.notifyMeetings,
      notifyAi: body.notifyAi ?? account.notifyAi,
      language: body.language ?? account.language,
      dateFormat: body.dateFormat ?? account.dateFormat,
      initials: monogram(body.name ?? account.name),
    });
    saveStore(store);
    return account;
  }

  if (pathname === "/api/auth/me/password" && verb === "POST") {
    requireUser();
    if (body?.current !== PASSWORD) fail("Current password is incorrect.");
    if (!body?.next || String(body.next).length < 6) fail("Choose a longer password.");
    return { ok: true };
  }

  if (pathname === "/api/users" && verb === "GET") {
    requireUser();
    return store.staff
      .slice()
      .sort((a, b) => a.name.localeCompare(b.name))
      .map(({ id, name, email, title, initials }) => ({ id, name, email, title, initials }));
  }

  if (pathname === "/api/dashboard" && verb === "GET") {
    return buildDashboard(store, token);
  }

  if (pathname === "/api/reports" && verb === "GET") {
    return buildReports(store, token);
  }

  if (pathname === "/api/notifications" && verb === "GET") {
    requireUser();
    return store.notifications.slice().sort((a, b) => String(b.createdAt).localeCompare(String(a.createdAt)));
  }

  const readMatch = pathname.match(/^\/api\/notifications\/(\d+)\/read$/);
  if (readMatch && verb === "POST") {
    requireUser();
    const item = store.notifications.find((row) => row.id === Number(readMatch[1]));
    if (!item) fail("Notification not found.", 404);
    item.read = true;
    saveStore(store);
    return item;
  }

  if (pathname === "/api/clients" && verb === "GET") {
    requireUser();
    const q = (searchParams.get("q") || "").toLowerCase();
    const status = searchParams.get("status") || "";
    const priority = searchParams.get("priority") || "";
    const assigneeId = searchParams.get("assigneeId") || "";
    return store.clients
      .map(decorateClient)
      .filter((client) => {
        if (status && client.status !== status) return false;
        if (priority && client.priority !== priority) return false;
        if (assigneeId && String(client.assigneeId) !== String(assigneeId)) return false;
        if (!q) return true;
        const hay = `${client.organisation} ${client.industry} ${client.assigneeName} ${client.contactPerson}`.toLowerCase();
        return hay.includes(q);
      });
  }

  if (pathname === "/api/clients" && verb === "POST") {
    const actor = requireUser();
    const assignee = store.staff.find((person) => person.id === Number(body.assigneeId)) || actor;
    const created = {
      id: store.nextIds.client++,
      organisation: body.organisation,
      industry: body.industry || "",
      contactPerson: body.contactPerson || "",
      email: body.email || "",
      phone: body.phone || "",
      assigneeId: assignee.id,
      assigneeName: assignee.name,
      assigneeInitials: assignee.initials,
      status: body.status || "New",
      priority: body.priority || "Medium",
      lastInteraction: null,
      nextFollowUp: body.nextFollowUp || null,
      clientSince: new Date().toISOString().slice(0, 10),
      currentProject: body.currentProject || "",
      phase: body.phase || "Discovery",
      progress: Number(body.progress) || 0,
      notes: body.notes || "",
      painPoints: body.painPoints || "",
      stakeholders: body.stakeholders || "",
      requirements: body.requirements || "",
      technicalConstraints: body.technicalConstraints || "",
      compliance: body.compliance || "",
      contracts: body.contracts || "",
    };
    store.clients.unshift(created);
    saveStore(store);
    return decorateClient(created);
  }

  const clientMatch = pathname.match(/^\/api\/clients\/(\d+)$/);
  if (clientMatch && verb === "GET") {
    requireUser();
    const client = store.clients.find((row) => row.id === Number(clientMatch[1]));
    if (!client) fail("Client not found.", 404);
    const id = client.id;
    return {
      client: decorateClient(client),
      activities: store.activities
        .filter((activity) => activity.clientId === id)
        .sort((a, b) => String(b.occurredOn).localeCompare(String(a.occurredOn)))
        .map((activity) => decorateActivity(activity, store.clients)),
      tasks: store.tasks
        .filter((task) => task.clientId === id)
        .map((task) => decorateTask(task, store.clients)),
      liveInsight: liveInsight(client),
      savedInsights: store.aiHistory.filter((row) => row.clientId === id).slice(0, 5),
    };
  }

  if (clientMatch && verb === "PUT") {
    requireUser();
    const client = store.clients.find((row) => row.id === Number(clientMatch[1]));
    if (!client) fail("Client not found.", 404);
    const assignee = store.staff.find((person) => person.id === Number(body.assigneeId));
    Object.assign(client, {
      organisation: body.organisation ?? client.organisation,
      industry: body.industry ?? client.industry,
      contactPerson: body.contactPerson ?? client.contactPerson,
      email: body.email ?? client.email,
      phone: body.phone ?? client.phone,
      status: body.status ?? client.status,
      priority: body.priority ?? client.priority,
      nextFollowUp: body.nextFollowUp ?? client.nextFollowUp,
      currentProject: body.currentProject ?? client.currentProject,
      phase: body.phase ?? client.phase,
      progress: body.progress == null ? client.progress : Number(body.progress),
      notes: body.notes ?? client.notes,
      painPoints: body.painPoints ?? client.painPoints,
      stakeholders: body.stakeholders ?? client.stakeholders,
      requirements: body.requirements ?? client.requirements,
      technicalConstraints: body.technicalConstraints ?? client.technicalConstraints,
      compliance: body.compliance ?? client.compliance,
      contracts: body.contracts ?? client.contracts,
    });
    if (assignee) {
      client.assigneeId = assignee.id;
      client.assigneeName = assignee.name;
      client.assigneeInitials = assignee.initials;
    }
    saveStore(store);
    return decorateClient(client);
  }

  const notesMatch = pathname.match(/^\/api\/clients\/(\d+)\/notes$/);
  if (notesMatch && verb === "POST") {
    const actor = requireUser();
    const client = store.clients.find((row) => row.id === Number(notesMatch[1]));
    if (!client) fail("Client not found.", 404);
    const text = String(body?.text || "").trim();
    if (!text) fail("Write a note first.");
    client.notes = client.notes ? `${text}\n\n${client.notes}` : text;
    client.lastInteraction = new Date().toISOString().slice(0, 10);
    store.activities.unshift({
      id: store.nextIds.activity++,
      clientId: client.id,
      type: "Note",
      title: "Note added",
      detail: text,
      occurredOn: new Date().toISOString().slice(0, 19),
      actor: actor.name,
      actorId: actor.id,
      reportOnly: false,
    });
    saveStore(store);
    return {
      client: decorateClient(client),
      activities: store.activities
        .filter((activity) => activity.clientId === client.id)
        .map((activity) => decorateActivity(activity, store.clients)),
      tasks: store.tasks.filter((task) => task.clientId === client.id).map((task) => decorateTask(task, store.clients)),
      liveInsight: liveInsight(client),
      savedInsights: store.aiHistory.filter((row) => row.clientId === client.id).slice(0, 5),
    };
  }

  const activityMatch = pathname.match(/^\/api\/clients\/(\d+)\/activities$/);
  if (activityMatch && verb === "POST") {
    const actor = requireUser();
    const client = store.clients.find((row) => row.id === Number(activityMatch[1]));
    if (!client) fail("Client not found.", 404);
    const created = {
      id: store.nextIds.activity++,
      clientId: client.id,
      type: body.type || "Note",
      title: body.title || "Activity",
      detail: body.detail || "",
      occurredOn: body.occurredOn || new Date().toISOString().slice(0, 19),
      actor: actor.name,
      actorId: actor.id,
      reportOnly: false,
    };
    store.activities.unshift(created);
    client.lastInteraction = created.occurredOn.slice(0, 10);
    saveStore(store);
    return decorateActivity(created, store.clients);
  }

  if (pathname === "/api/tasks" && verb === "GET") {
    requireUser();
    const status = searchParams.get("status") || "";
    const assigneeId = searchParams.get("assigneeId") || "";
    const clientId = searchParams.get("clientId") || "";
    return store.tasks
      .map((task) => decorateTask(task, store.clients))
      .filter((task) => {
        if (status && task.status !== status) return false;
        if (assigneeId && String(task.assigneeId) !== String(assigneeId)) return false;
        if (clientId && String(task.clientId) !== String(clientId)) return false;
        return true;
      });
  }

  if (pathname === "/api/tasks" && verb === "POST") {
    const actor = requireUser();
    const assignee = store.staff.find((person) => person.id === Number(body.assigneeId)) || actor;
    const created = {
      id: store.nextIds.task++,
      title: body.title,
      clientId: Number(body.clientId),
      assigneeId: assignee.id,
      assigneeName: assignee.name,
      priority: body.priority || "Medium",
      dueDate: body.dueDate || null,
      dueTime: body.dueTime || null,
      status: body.status || "To Do",
      notes: body.notes || "",
      followUp: Boolean(body.followUp),
    };
    store.tasks.unshift(created);
    saveStore(store);
    return decorateTask(created, store.clients);
  }

  const taskMatch = pathname.match(/^\/api\/tasks\/(\d+)$/);
  if (taskMatch && verb === "PATCH") {
    requireUser();
    const task = store.tasks.find((row) => row.id === Number(taskMatch[1]));
    if (!task) fail("Task not found.", 404);
    if (body.status) task.status = body.status;
    if (body.notes != null) task.notes = body.notes;
    if (body.priority) task.priority = body.priority;
    if (body.dueDate !== undefined) task.dueDate = body.dueDate;
    saveStore(store);
    return decorateTask(task, store.clients);
  }

  if (pathname === "/api/ai/history" && verb === "GET") {
    requireUser();
    return store.aiHistory;
  }

  const aiMatch = pathname.match(/^\/api\/ai\/(meeting|actions|follow-up|summary|opportunities)$/);
  if (aiMatch && verb === "POST") {
    requireUser();
    return runAi(store, aiMatch[1], body.clientId, body.notes);
  }

  fail(`Mock route not found: ${verb} ${pathname}`, 404);
}

export function isMockMode() {
  return import.meta.env.VITE_USE_MOCK === "true";
}
