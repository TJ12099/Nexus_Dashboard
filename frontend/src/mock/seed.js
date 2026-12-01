function isoDay(offset = 0) {
  const date = new Date();
  date.setHours(12, 0, 0, 0);
  date.setDate(date.getDate() + offset);
  return date.toISOString().slice(0, 10);
}

function isoWhen(dayOffset = 0, hour = 10, minute = 0) {
  const date = new Date();
  date.setDate(date.getDate() + dayOffset);
  date.setHours(hour, minute, 0, 0);
  return date.toISOString().slice(0, 19);
}

function monthLabel(monthsAgo) {
  const date = new Date();
  date.setMonth(date.getMonth() - monthsAgo);
  return date.toLocaleString("en-GB", { month: "short" });
}

export function createSeed() {
  const staff = [
    { id: 1, name: "Tanja Nel", email: "tanja@nexusbs.co.za", title: "Consultant", department: "Client Solutions", phone: "+27 82 555 0142", initials: "TN", notifyFollowUps: true, notifyMeetings: true, notifyAi: true, language: "English (UK)", dateFormat: "DD MMM YYYY" },
    { id: 2, name: "Michael Netshivhambe", email: "michael@nexusbs.co.za", title: "Consultant", department: "Client Solutions", phone: "+27 82 555 0188", initials: "MN", notifyFollowUps: true, notifyMeetings: true, notifyAi: true, language: "English (UK)", dateFormat: "DD MMM YYYY" },
    { id: 3, name: "Didintle Sereo", email: "lisa@nexusbs.co.za", title: "Project Manager", department: "Delivery", phone: "+27 82 555 0114", initials: "DS", notifyFollowUps: true, notifyMeetings: true, notifyAi: true, language: "English (UK)", dateFormat: "DD MMM YYYY" },
    { id: 4, name: "Tlhalefang Moswetsi", email: "david@nexusbs.co.za", title: "Consultant", department: "Client Solutions", phone: "+27 82 555 0160", initials: "TM", notifyFollowUps: true, notifyMeetings: true, notifyAi: true, language: "English (UK)", dateFormat: "DD MMM YYYY" },
    { id: 5, name: "Lethabo Vena", email: "lethabo@nexusbs.co.za", title: "Consultant", department: "Client Solutions", phone: "+27 82 555 0176", initials: "LV", notifyFollowUps: true, notifyMeetings: true, notifyAi: true, language: "English (UK)", dateFormat: "DD MMM YYYY" },
  ];

  const byEmail = Object.fromEntries(staff.map((person) => [person.email, person]));

  const clients = [
    client(1, "ABC Consulting", "Professional Services", "Nomsa Dlamini", "nomsa@abcconsulting.co.za", "+27 11 555 2101", byEmail["tanja@nexusbs.co.za"], "Active", "High", -5, 2, -240, "Digital Transformation Programme", "Development", 62, "Engagement has decreased since August. The client is evaluating a digital transformation proposal and still needs a follow-up.", "Onboarding is manual and handoffs between teams are slow.", "Nomsa Dlamini, COO · Peter Hall, Finance", "A single view of onboarding and fewer handoffs between teams.", "Current tools do not share a client record.", "Client data must stay inside the existing tenancy.", "Master service agreement signed. Phase 1 statement of work is active."),
    client(2, "XYZ Solutions", "Technology", "James Okonkwo", "james@xyzsolutions.co.za", "+27 11 555 3340", byEmail["michael@nexusbs.co.za"], "At Risk", "High", -12, -6, -150, "Cloud Migration Review", "Implementation", 40, "No response to the last two emails. The project sponsor changed and the timeline has slipped.", "The cloud migration stalled after the sponsor moved roles.", "James Okonkwo, IT lead · Sponsor seat currently vacant", "A revised migration sequence and a named decision maker.", "Identity provider cutover is still outstanding.", "Production data cannot move until the new sponsor signs.", "Statement of work signed. Change request is unsigned."),
    client(3, "Alpha Tech", "Technology", "Ayesha Khan", "ayesha@alphatech.co.za", "+27 21 555 0192", byEmail["tanja@nexusbs.co.za"], "Active", "High", -6, 1, -60, "Intelligent Automation Proposal", "Planning", 25, "Proposal sent for automation services. The client asked for a walkthrough next week.", "Invoice processing is manual and the finance systems do not talk to each other.", "Ayesha Khan, Operations · Finance controller", "Automate invoice capture and route exceptions to a person.", "The finance platform has no public API in the current licence.", "Payment files must remain in the finance tenancy.", "Proposal issued. Commercials are not signed yet."),
    client(4, "Delta Consulting", "Professional Services", "Helen Kruger", "helen@deltaconsulting.co.za", "+27 12 555 4410", byEmail["lisa@nexusbs.co.za"], "At Risk", "Medium", -20, -9, -180, "Operating Model Redesign", "On Hold", 15, "Two workshops were cancelled. Helen mentioned a possible budget freeze.", "Workshops cancelled and the budget may be frozen.", "Helen Kruger, Managing partner", "Confirm whether the redesign is still funded this quarter.", "No technical build has started.", "Nothing sensitive has been collected yet.", "Letter of intent only. No statement of work."),
    client(5, "Apex Insurance", "Insurance", "Ravi Naidoo", "ravi@apexinsurance.co.za", "+27 11 555 7781", byEmail["michael@nexusbs.co.za"], "Pending", "Medium", -3, 4, -30, "Claims Modernisation Discovery", "Discovery", 10, "Discovery is underway. Ravi wants the duplicate capture steps mapped before a proposal.", "Claims handlers duplicate work between core systems.", "Ravi Naidoo, Claims operations", "A map of the claims path and a short list of automation candidates.", "Core policy admin is vendor-hosted.", "POPIA applies to every claims sample we keep.", "Discovery order signed."),
    client(6, "Summit Retail", "Retail", "Grace Moyo", "grace@summitretail.co.za", "+27 31 555 2208", byEmail["lisa@nexusbs.co.za"], "Active", "Medium", -2, 5, -120, "Store Operations Platform", "Planning", 35, "Planning is on track. Store managers still coordinate the week in spreadsheets.", "Store managers track daily tasks in spreadsheets.", "Grace Moyo, Retail operations", "One board for store tasks, visible to region managers.", "Stores have uneven connectivity.", "No cardholder data is in scope.", "Planning statement of work signed."),
    client(7, "Global Logistics", "Logistics", "Sipho Ndlovu", "sipho@globallogistics.co.za", "+27 11 555 9090", byEmail["david@nexusbs.co.za"], "Active", "Low", -1, 7, -210, "Route Optimisation Pilot", "Implementation", 70, "Pilot routes are live in two depots. Dispatch still plans the rest by hand.", "Dispatchers plan most routes by hand.", "Sipho Ndlovu, Network planning", "Extend the pilot from two depots to the coastal region.", "Telematics feed arrives once a day, not live.", "Driver personal data stays with the telematics vendor.", "Pilot statement of work signed."),
    client(8, "HealthPlus", "Healthcare", "Dr Irene Visser", "irene@healthplus.co.za", "+27 21 555 6161", byEmail["tanja@nexusbs.co.za"], "Active", "Medium", -4, 2, -90, "Patient Intake Digitisation", "Implementation", 55, "Intake forms are moving off paper. Compliance reviews are still slow.", "Patient intake is paper-based and compliance reviews take too long.", "Dr Irene Visser, Clinical lead · Compliance officer", "Digital intake with a clear compliance checkpoint.", "The clinical system accepts CSV, not an API.", "Health information and POPIA controls apply to every form.", "Implementation statement of work signed."),
    client(9, "EduFutures", "Education", "Liam Botha", "liam@edufutures.co.za", "+27 12 555 3030", byEmail["michael@nexusbs.co.za"], "Completed", "Low", -30, null, -300, "Learning Platform Rollout", "Completed", 100, "Rollout finished. Liam confirmed the team is using the platform.", "The previous enrolment path depended on email.", "Liam Botha, Programme director", "Handover completed.", "None outstanding.", "Student records stay in the school tenancy.", "Closed. Warranty period is open for 30 days."),
    client(10, "Harbour Mining", "Mining", "Johan Pretorius", "johan@harbourmining.co.za", "+27 13 555 1212", byEmail["david@nexusbs.co.za"], "Inactive", "Low", -60, null, -330, "Data Platform Exploration", "On Hold", 5, "Exploration paused. Johan confirmed there is no budget this year.", "Site reports are scattered, but the work is not funded.", "Johan Pretorius, Information manager", "Revisit next financial year.", "Sites have limited bandwidth.", "No production data was copied.", "No contract. Conversation only."),
    client(11, "BrightPath Legal", "Legal", "Fatima Essop", "fatima@brightpath.co.za", "+27 11 555 4545", byEmail["lethabo@nexusbs.co.za"], "New", "Medium", -1, 3, -1, "Matter Management Discovery", "Discovery", 5, "New relationship. Partners want one place to see matter status.", "Matter status is tracked differently in every team.", "Fatima Essop, Partner", "A discovery workshop and a first process map.", "The practice uses three separate matter tools.", "Matter content is confidential and stays on their tenant.", "No contract yet."),
    client(12, "Northwind Energy", "Energy", "Chris Jacobs", "chris@northwindenergy.co.za", "+27 21 555 7878", byEmail["tanja@nexusbs.co.za"], "Pending", "High", -8, 1, -60, "Asset Data Strategy", "Discovery", 20, "A data strategy proposal is with Chris. Reporting currently takes the team several days.", "Asset reporting takes days because the numbers live in different workbooks.", "Chris Jacobs, Asset performance", "A practical reporting model for the priority assets.", "Historians and spreadsheets are both in play.", "Operational data can be sampled. Commercially sensitive bids cannot.", "Proposal in draft. Not signed."),
  ];

  const activities = [
    activity(1, 1, "Meeting", "Discovery follow-up", "Walked through the digital transformation proposal.", -5, 9, 30, staff[0]),
    activity(2, 1, "Proposal", "Proposal sent", "Phase 1 digital transformation proposal emailed to Nomsa Dlamini.", -7, 16, 10, staff[0]),
    activity(3, 2, "Email", "Follow-up email", "Asked James for an update after the sponsor change. No reply yet.", -12, 10, 15, staff[1]),
    activity(4, 2, "Call", "Status call", "James confirmed the cloud migration timeline is under review.", -18, 14, 0, staff[1]),
    activity(5, 2, "Status change", "Marked at risk", "Account flagged at risk after two missed touchpoints.", -9, 9, 0, staff[2]),
    activity(6, 2, "Meeting", "Client review", "Review meeting to confirm whether the migration is still funded.", 1, 14, 0, staff[1]),
    activity(7, 3, "Proposal", "Proposal sent", "Automation proposal covering invoice capture and exception routing.", -6, 13, 40, staff[0]),
    activity(8, 3, "Meeting", "Requirements workshop", "Ayesha described the manual invoice path and the missing interface.", -9, 10, 0, staff[0]),
    activity(9, 4, "Meeting", "Workshop cancelled", "Helen cancelled the operating-model workshop for the second time.", -20, 11, 30, staff[2]),
    activity(10, 5, "Meeting", "Discovery session", "Reviewed the claims path with Ravi and marked the duplicate capture steps.", -3, 9, 30, staff[1]),
    activity(11, 6, "Call", "Planning call", "Grace confirmed store managers still run the week from spreadsheets.", -2, 11, 15, staff[2]),
    activity(12, 7, "Email", "Pilot update", "Sipho shared route results for the two live depots.", -1, 16, 5, staff[3]),
    activity(13, 8, "Meeting", "Compliance walkthrough", "Irene flagged paper intake and slow compliance reviews.", -4, 10, 30, staff[0]),
    activity(14, 8, "Meeting", "Checkpoint", "Review digital intake progress with the clinical lead.", 2, 9, 0, staff[0]),
    activity(15, 11, "Meeting", "Introductory meeting", "Fatima wants one view of matter status across the practice.", -1, 15, 0, staff[4]),
    activity(16, 11, "Meeting", "Discovery workshop", "First working session to map how matters move today.", 3, 10, 0, staff[4]),
    activity(17, 12, "Proposal", "Proposal in draft", "Asset data strategy proposal is with Chris for comment.", -8, 17, 0, staff[0]),
  ];

  const tasks = [
    task(1, "Follow up with ABC Consulting", 1, staff[0], "High", 2, "09:00", "In Progress", "Confirm the proposal review and book the next working session.", true),
    task(2, "Walk Alpha Tech through the proposal", 3, staff[0], "Medium", 1, "11:30", "To Do", "Use the invoice scenario from the workshop.", true),
    task(3, "Client review — XYZ Solutions", 2, staff[1], "High", 0, "14:00", "To Do", "Confirm the new sponsor and whether the migration continues.", true),
    task(4, "Recover Delta Consulting", 4, staff[2], "High", -9, "08:30", "Overdue", "Helen has not confirmed the budget.", true),
    task(5, "Send the claims map to Apex Insurance", 5, staff[1], "Medium", 4, null, "To Do", "Include the duplicate capture steps from discovery.", false),
    task(6, "Confirm the Summit store shortlist", 6, staff[2], "Low", 5, null, "In Progress", "Region managers still need to name the pilot stores.", false),
    task(7, "Collect depot feedback", 7, staff[3], "Medium", 6, null, "To Do", "Two depots are live. Capture what dispatch still does by hand.", false),
    task(8, "Share the intake checklist", 8, staff[0], "Medium", 2, "09:15", "To Do", "Send the revised checklist before the checkpoint.", false),
    task(9, "Close-out pack for EduFutures", 9, staff[1], "Low", -10, null, "Completed", "Handover pack accepted.", false),
    task(10, "Book the BrightPath discovery", 11, staff[4], "Medium", 3, "10:00", "To Do", "Workshop is the next step for this new client.", true),
    task(11, "Finish the Northwind data proposal", 12, staff[0], "High", 1, null, "In Progress", "Chris is waiting on the reporting model.", false),
  ];

  const notifications = [
    { id: 1, tone: "warn", message: "Follow-up overdue — XYZ Solutions", clientId: 2, clientName: "XYZ Solutions", read: false, createdAt: isoWhen(-1, 8, 0) },
    { id: 2, tone: "warn", message: "Client at risk — Delta Consulting", clientId: 4, clientName: "Delta Consulting", read: false, createdAt: isoWhen(-1, 8, 5) },
    { id: 3, tone: "info", message: "New AI recommendation — ABC Consulting", clientId: 1, clientName: "ABC Consulting", read: false, createdAt: isoWhen(0, 7, 30) },
    { id: 4, tone: "success", message: "Task completed — EduFutures", clientId: 9, clientName: "EduFutures", read: true, createdAt: isoWhen(-10, 16, 0) },
    { id: 5, tone: "info", message: "Upcoming meeting — XYZ Solutions", clientId: 2, clientName: "XYZ Solutions", read: false, createdAt: isoWhen(0, 7, 40) },
    { id: 6, tone: "info", message: "High-priority opportunity — Alpha Tech", clientId: 3, clientName: "Alpha Tech", read: false, createdAt: isoWhen(-2, 9, 0) },
  ];

  const history = [18, 16, 15, 14, 13, 15, 17, 16, 13, 12, 11];
  const activityTrend = history.map((value, index) => {
    const monthsAgo = 11 - index;
    return { label: monthLabel(monthsAgo), caption: monthLabel(monthsAgo), value };
  });

  return {
    nextIds: { client: 13, activity: 18, task: 12, notification: 7, ai: 1 },
    sessionUserId: null,
    staff,
    clients,
    activities,
    tasks,
    notifications,
    aiHistory: [],
    activityTrend,
  };
}

function client(id, organisation, industry, contactPerson, email, phone, assignee, status, priority, last, next, since, currentProject, phase, progress, notes, painPoints, stakeholders, requirements, technicalConstraints, compliance, contracts) {
  return {
    id,
    organisation,
    industry,
    contactPerson,
    email,
    phone,
    assigneeId: assignee.id,
    assigneeName: assignee.name,
    assigneeInitials: assignee.initials,
    status,
    priority,
    lastInteraction: isoDay(last),
    nextFollowUp: next == null ? null : isoDay(next),
    clientSince: isoDay(since),
    currentProject,
    phase,
    progress,
    notes,
    painPoints,
    stakeholders,
    requirements,
    technicalConstraints,
    compliance,
    contracts,
  };
}

function activity(id, clientId, type, title, detail, day, hour, minute, actor) {
  return {
    id,
    clientId,
    type,
    title,
    detail,
    occurredOn: isoWhen(day, hour, minute),
    actor: actor.name,
    actorId: actor.id,
    reportOnly: false,
  };
}

function task(id, title, clientId, assignee, priority, due, dueTime, status, notes, followUp) {
  return {
    id,
    title,
    clientId,
    assigneeId: assignee.id,
    assigneeName: assignee.name,
    priority,
    dueDate: isoDay(due),
    dueTime,
    status,
    notes,
    followUp,
  };
}
