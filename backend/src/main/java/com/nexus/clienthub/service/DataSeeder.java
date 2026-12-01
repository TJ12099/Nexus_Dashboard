package com.nexus.clienthub.service;

import com.nexus.clienthub.model.Activity;
import com.nexus.clienthub.model.ActivityType;
import com.nexus.clienthub.model.Client;
import com.nexus.clienthub.model.ClientStatus;
import com.nexus.clienthub.model.Notification;
import com.nexus.clienthub.model.PriorityLevel;
import com.nexus.clienthub.model.ProjectPhase;
import com.nexus.clienthub.model.TaskItem;
import com.nexus.clienthub.model.TaskStatus;
import com.nexus.clienthub.model.UserAccount;
import com.nexus.clienthub.repo.ActivityRepository;
import com.nexus.clienthub.repo.ClientRepository;
import com.nexus.clienthub.repo.NotificationRepository;
import com.nexus.clienthub.repo.TaskRepository;
import com.nexus.clienthub.repo.UserAccountRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class DataSeeder implements CommandLineRunner {
  private final UserAccountRepository users;
  private final ClientRepository clients;
  private final ActivityRepository activities;
  private final TaskRepository tasks;
  private final NotificationRepository notifications;

  public DataSeeder(
      UserAccountRepository users,
      ClientRepository clients,
      ActivityRepository activities,
      TaskRepository tasks,
      NotificationRepository notifications) {
    this.users = users;
    this.clients = clients;
    this.activities = activities;
    this.tasks = tasks;
    this.notifications = notifications;
  }

  @Override
  @Transactional
  public void run(String... args) {
    if (users.count() > 0) {
      return;
    }
    LocalDate today = LocalDate.now();
    UserAccount tanja = staff("Tanja Nel", "tanja@nexusbs.co.za", "Consultant", "Client Solutions", "+27 82 555 0142");
    UserAccount michael = staff("Michael Netshivhambe", "michael@nexusbs.co.za", "Consultant", "Client Solutions", "+27 82 555 0188");
    UserAccount lisa = staff("Didintle Sereo", "lisa@nexusbs.co.za", "Project Manager", "Delivery", "+27 82 555 0114");
    UserAccount david = staff("Tlhalefang Moswetsi", "david@nexusbs.co.za", "Consultant", "Client Solutions", "+27 82 555 0160");
    UserAccount lethabo = staff("Lethabo Vena", "lethabo@nexusbs.co.za", "Consultant", "Client Solutions", "+27 82 555 0176");

    Client abc = client("ABC Consulting", "Professional Services", "Nomsa Dlamini", "nomsa@abcconsulting.co.za",
        "+27 11 555 2101", tanja, ClientStatus.ACTIVE, PriorityLevel.HIGH, today.minusDays(5), today.plusDays(2),
        today.minusMonths(8), "Digital Transformation Programme", ProjectPhase.DEVELOPMENT, 62,
        "Engagement has decreased since August. The client is evaluating a digital transformation proposal and still needs a follow-up.",
        "Onboarding is manual and handoffs between teams are slow.",
        "Nomsa Dlamini, COO · Peter Hall, Finance",
        "A single view of onboarding and fewer handoffs between teams.",
        "Current tools do not share a client record. Reporting is rebuilt in spreadsheets.",
        "Client data must stay inside the existing tenancy.",
        "Master service agreement signed 12 Jan 2026. Phase 1 statement of work is active.",
        today.minusMonths(8));

    Client xyz = client("XYZ Solutions", "Technology", "James Okonkwo", "james@xyzsolutions.co.za",
        "+27 11 555 3340", michael, ClientStatus.AT_RISK, PriorityLevel.HIGH, today.minusDays(12), today.minusDays(6),
        today.minusMonths(5), "Cloud Migration Review", ProjectPhase.IMPLEMENTATION, 40,
        "No response to the last two emails. The project sponsor changed and the timeline has slipped.",
        "The cloud migration stalled after the sponsor moved roles.",
        "James Okonkwo, IT lead · Sponsor seat currently vacant",
        "A revised migration sequence and a named decision maker.",
        "Identity provider cutover is still outstanding.",
        "Production data cannot move until the new sponsor signs.",
        "Statement of work signed 03 May 2026. Change request is unsigned.",
        today.minusMonths(5));

    Client alpha = client("Alpha Tech", "Technology", "Ayesha Khan", "ayesha@alphatech.co.za",
        "+27 21 555 0192", tanja, ClientStatus.ACTIVE, PriorityLevel.HIGH, today.minusDays(6), today.plusDays(1),
        today.minusMonths(2), "Intelligent Automation Proposal", ProjectPhase.PLANNING, 25,
        "Proposal sent for automation services. The client asked for a walkthrough next week.",
        "Invoice processing is manual and the finance systems do not talk to each other.",
        "Ayesha Khan, Operations · Finance controller",
        "Automate invoice capture and route exceptions to a person.",
        "The finance platform has no public API in the current licence.",
        "Payment files must remain in the finance tenancy.",
        "Proposal issued. Commercials are not signed yet.",
        today.minusMonths(2));

    Client delta = client("Delta Consulting", "Professional Services", "Helen Kruger", "helen@deltaconsulting.co.za",
        "+27 12 555 4410", lisa, ClientStatus.AT_RISK, PriorityLevel.MEDIUM, today.minusDays(20), today.minusDays(9),
        today.minusMonths(6), "Operating Model Redesign", ProjectPhase.ON_HOLD, 15,
        "Two workshops were cancelled. Helen mentioned a possible budget freeze.",
        "Workshops cancelled and the budget may be frozen.",
        "Helen Kruger, Managing partner",
        "Confirm whether the redesign is still funded this quarter.",
        "No technical build has started.",
        "Nothing sensitive has been collected yet.",
        "Letter of intent only. No statement of work.",
        today.minusMonths(6));

    Client apex = client("Apex Insurance", "Insurance", "Ravi Naidoo", "ravi@apexinsurance.co.za",
        "+27 11 555 7781", michael, ClientStatus.PENDING, PriorityLevel.MEDIUM, today.minusDays(3), today.plusDays(4),
        today.minusMonths(1), "Claims Modernisation Discovery", ProjectPhase.DISCOVERY, 10,
        "Discovery is underway. Ravi wants the duplicate capture steps mapped before a proposal.",
        "Claims handlers duplicate work between core systems.",
        "Ravi Naidoo, Claims operations",
        "A map of the claims path and a short list of automation candidates.",
        "Core policy admin is vendor-hosted.",
        "POPIA applies to every claims sample we keep.",
        "Discovery order signed 01 Sep 2026.",
        today.minusMonths(1));

    Client summit = client("Summit Retail", "Retail", "Grace Moyo", "grace@summitretail.co.za",
        "+27 31 555 2208", lisa, ClientStatus.ACTIVE, PriorityLevel.MEDIUM, today.minusDays(2), today.plusDays(5),
        today.minusMonths(4), "Store Operations Platform", ProjectPhase.PLANNING, 35,
        "Planning is on track. Store managers still coordinate the week in spreadsheets.",
        "Store managers track daily tasks in spreadsheets.",
        "Grace Moyo, Retail operations",
        "One board for store tasks, visible to region managers.",
        "Stores have uneven connectivity.",
        "No cardholder data is in scope.",
        "Planning statement of work signed 18 Jun 2026.",
        today.minusMonths(4));

    Client global = client("Global Logistics", "Logistics", "Sipho Ndlovu", "sipho@globallogistics.co.za",
        "+27 11 555 9090", david, ClientStatus.ACTIVE, PriorityLevel.LOW, today.minusDays(1), today.plusDays(7),
        today.minusMonths(7), "Route Optimisation Pilot", ProjectPhase.IMPLEMENTATION, 70,
        "Pilot routes are live in two depots. Dispatch still plans the rest by hand.",
        "Dispatchers plan most routes by hand.",
        "Sipho Ndlovu, Network planning",
        "Extend the pilot from two depots to the coastal region.",
        "Telematics feed arrives once a day, not live.",
        "Driver personal data stays with the telematics vendor.",
        "Pilot statement of work signed 02 Mar 2026.",
        today.minusMonths(7));

    Client health = client("HealthPlus", "Healthcare", "Dr Irene Visser", "irene@healthplus.co.za",
        "+27 21 555 6161", tanja, ClientStatus.ACTIVE, PriorityLevel.MEDIUM, today.minusDays(4), today.plusDays(2),
        today.minusMonths(3), "Patient Intake Digitisation", ProjectPhase.IMPLEMENTATION, 55,
        "Intake forms are moving off paper. Compliance reviews are still slow.",
        "Patient intake is paper-based and compliance reviews take too long.",
        "Dr Irene Visser, Clinical lead · Compliance officer",
        "Digital intake with a clear compliance checkpoint.",
        "The clinical system accepts CSV, not an API.",
        "Health information and POPIA controls apply to every form.",
        "Implementation statement of work signed 14 Jul 2026.",
        today.minusMonths(3));

    Client edu = client("EduFutures", "Education", "Liam Botha", "liam@edufutures.co.za",
        "+27 12 555 3030", michael, ClientStatus.COMPLETED, PriorityLevel.LOW, today.minusDays(30), null,
        today.minusMonths(10), "Learning Platform Rollout", ProjectPhase.COMPLETED, 100,
        "Rollout finished. Liam confirmed the team is using the platform.",
        "The previous enrolment path depended on email.",
        "Liam Botha, Programme director",
        "Handover completed.",
        "None outstanding.",
        "Student records stay in the school tenancy.",
        "Closed  " + today.minusDays(30) + ". Warranty period is open for 30 days.",
        today.minusMonths(10));

    Client harbour = client("Harbour Mining", "Mining", "Johan Pretorius", "johan@harbourmining.co.za",
        "+27 13 555 1212", david, ClientStatus.INACTIVE, PriorityLevel.LOW, today.minusDays(60), null,
        today.minusMonths(11), "Data Platform Exploration", ProjectPhase.ON_HOLD, 5,
        "Exploration paused. Johan confirmed there is no budget this year.",
        "Site reports are scattered, but the work is not funded.",
        "Johan Pretorius, Information manager",
        "Revisit next financial year.",
        "Sites have limited bandwidth.",
        "No production data was copied.",
        "No contract. Conversation only.",
        today.minusMonths(11));

    Client bright = client("BrightPath Legal", "Legal", "Fatima Essop", "fatima@brightpath.co.za",
        "+27 11 555 4545", lethabo, ClientStatus.NEW, PriorityLevel.MEDIUM, today.minusDays(1), today.plusDays(3),
        today.minusDays(1), "Matter Management Discovery", ProjectPhase.DISCOVERY, 5,
        "New relationship. Partners want one place to see matter status.",
        "Matter status is tracked differently in every team.",
        "Fatima Essop, Partner",
        "A discovery workshop and a first process map.",
        "The practice uses three separate matter tools.",
        "Matter content is confidential and stays on their tenant.",
        "No contract yet.",
        today.minusDays(1));

    Client north = client("Northwind Energy", "Energy", "Chris Jacobs", "chris@northwindenergy.co.za",
        "+27 21 555 7878", tanja, ClientStatus.PENDING, PriorityLevel.HIGH, today.minusDays(8), today.plusDays(1),
        today.minusMonths(2), "Asset Data Strategy", ProjectPhase.DISCOVERY, 20,
        "A data strategy proposal is with Chris. Reporting currently takes the team several days.",
        "Asset reporting takes days because the numbers live in different workbooks.",
        "Chris Jacobs, Asset performance",
        "A practical reporting model for the priority assets.",
        "Historians and spreadsheets are both in play.",
        "Operational data can be sampled. Commercially sensitive bids cannot.",
        "Proposal in draft. Not signed.",
        today.minusMonths(2));

    List<Client> book = List.of(abc, xyz, alpha, delta, apex, summit, global, health, edu, harbour, bright, north);

    act(abc, tanja, ActivityType.MEETING, "Discovery follow-up",
        "Walked through the digital transformation proposal. Nomsa asked for time to review the budget.", today.minusDays(5).atTime(9, 30));
    act(abc, tanja, ActivityType.PROPOSAL, "Proposal sent",
        "Phase 1 digital transformation proposal emailed to Nomsa Dlamini.", today.minusDays(7).atTime(16, 10));
    act(abc, tanja, ActivityType.MEETING, "Consultation",
        "Mapped onboarding pain points with the operations team.", today.minusDays(10).atTime(11, 0));
    act(abc, tanja, ActivityType.EMAIL, "Workshop notes",
        "Sent notes from the process walkthrough.", today.minusDays(14).atTime(15, 20));

    act(xyz, michael, ActivityType.EMAIL, "Follow-up email",
        "Asked James for an update after the sponsor change. No reply yet.", today.minusDays(12).atTime(10, 15));
    act(xyz, michael, ActivityType.CALL, "Status call",
        "James confirmed the cloud migration timeline is under review.", today.minusDays(18).atTime(14, 0));
    act(xyz, lisa, ActivityType.STATUS_CHANGE, "Marked at risk",
        "Account flagged at risk after two missed touchpoints.", today.minusDays(9).atTime(9, 0));
    act(xyz, michael, ActivityType.MEETING, "Client review",
        "Review meeting to confirm whether the migration is still funded.", today.plusDays(1).atTime(14, 0));

    act(alpha, tanja, ActivityType.PROPOSAL, "Proposal sent",
        "Automation proposal covering invoice capture and exception routing.", today.minusDays(6).atTime(13, 40));
    act(alpha, tanja, ActivityType.MEETING, "Requirements workshop",
        "Ayesha described the manual invoice path and the missing interface.", today.minusDays(9).atTime(10, 0));
    act(alpha, tanja, ActivityType.CALL, "Intro call",
        "Agreed to scope a short automation discovery.", today.minusDays(15).atTime(9, 0));

    act(delta, lisa, ActivityType.MEETING, "Workshop cancelled",
        "Helen cancelled the operating-model workshop for the second time.", today.minusDays(20).atTime(11, 30));
    act(delta, lisa, ActivityType.EMAIL, "Budget check",
        "Asked whether the rumoured freeze affects this engagement.", today.minusDays(16).atTime(8, 45));

    act(apex, michael, ActivityType.MEETING, "Discovery session",
        "Reviewed the claims path with Ravi and marked the duplicate capture steps.", today.minusDays(3).atTime(9, 30));
    act(apex, michael, ActivityType.CALL, "Scoping call",
        "Agreed to map the duplicate work before writing a proposal.", today.minusDays(8).atTime(15, 0));

    act(summit, lisa, ActivityType.CALL, "Planning call",
        "Grace confirmed store managers still run the week from spreadsheets.", today.minusDays(2).atTime(11, 15));
    act(summit, lisa, ActivityType.MEETING, "Planning workshop",
        "Reviewed the regional task backlog.", today.minusDays(9).atTime(13, 0));

    act(global, david, ActivityType.EMAIL, "Pilot update",
        "Sipho shared route results for the two live depots.", today.minusDays(1).atTime(16, 5));
    act(global, david, ActivityType.MEETING, "Implementation standup",
        "Pilot routes are stable. Coastal rollout is the next decision.", today.minusDays(6).atTime(8, 30));

    act(health, tanja, ActivityType.MEETING, "Compliance walkthrough",
        "Irene flagged paper intake and slow compliance reviews.", today.minusDays(4).atTime(10, 30));
    act(health, tanja, ActivityType.EMAIL, "Control list",
        "Sent the intake control checklist for clinical review.", today.minusDays(11).atTime(12, 10));
    act(health, tanja, ActivityType.MEETING, "Checkpoint",
        "Review digital intake progress with the clinical lead.", today.plusDays(2).atTime(9, 0));

    act(edu, michael, ActivityType.MEETING, "Handover",
        "Learning platform rollout signed off by Liam.", today.minusDays(30).atTime(14, 0));
    act(edu, michael, ActivityType.EMAIL, "Closure note",
        "Liam confirmed staff are using the new enrolment path.", today.minusDays(32).atTime(9, 20));

    act(harbour, david, ActivityType.CALL, "Exploration paused",
        "Johan confirmed there is no budget for a data platform this year.", today.minusDays(60).atTime(11, 0));
    act(harbour, david, ActivityType.MEETING, "Intro meeting",
        "Initial conversation about scattered site reporting.", today.minusDays(75).atTime(10, 0));

    act(bright, lethabo, ActivityType.MEETING, "Introductory meeting",
        "Fatima wants one view of matter status across the practice.", today.minusDays(1).atTime(15, 0));
    act(bright, lethabo, ActivityType.MEETING, "Discovery workshop",
        "First working session to map how matters move today.", today.plusDays(3).atTime(10, 0));

    act(north, tanja, ActivityType.PROPOSAL, "Proposal in draft",
        "Asset data strategy proposal is with Chris for comment.", today.minusDays(8).atTime(17, 0));
    act(north, tanja, ActivityType.MEETING, "Asset data review",
        "Reporting takes the team several days because the numbers sit in workbooks.", today.minusDays(12).atTime(9, 45));

    int[] history = {18, 16, 15, 14, 13, 15, 17, 16, 13, 12, 11};
    for (int monthsAgo = 11; monthsAgo >= 1; monthsAgo--) {
      int count = history[11 - monthsAgo];
      LocalDate month = today.minusMonths(monthsAgo).withDayOfMonth(Math.min(15, today.minusMonths(monthsAgo).lengthOfMonth()));
      for (int index = 0; index < count; index++) {
        Client owner = book.get(index % book.size());
        Activity activity = new Activity();
        activity.setClient(owner);
        activity.setActor(tanja);
        activity.setType(ActivityType.CALL);
        activity.setTitle("Account check-in");
        activity.setDetail("Historical activity for reporting.");
        activity.setOccurredOn(month.atTime(10, 0).plusHours(index % 6));
        activity.setReportOnly(true);
        activities.save(activity);
      }
    }

    task("Follow up with ABC Consulting", abc, tanja, PriorityLevel.HIGH, today.plusDays(2), "09:00",
        TaskStatus.IN_PROGRESS, "Confirm the proposal review and book the next working session.", true, today.minusDays(4));
    task("Walk Alpha Tech through the proposal", alpha, tanja, PriorityLevel.MEDIUM, today.plusDays(1), "11:30",
        TaskStatus.TODO, "Use the invoice scenario from the workshop.", true, today.minusDays(6));
    task("Client review — XYZ Solutions", xyz, michael, PriorityLevel.HIGH, today, "14:00",
        TaskStatus.TODO, "Confirm the new sponsor and whether the migration continues.", true, today.minusDays(2));
    task("Recover Delta Consulting", delta, lisa, PriorityLevel.HIGH, today.minusDays(9), "08:30",
        TaskStatus.OVERDUE, "Helen has not confirmed the budget.", true, today.minusDays(12));
    task("Send the claims map to Apex Insurance", apex, michael, PriorityLevel.MEDIUM, today.plusDays(4), null,
        TaskStatus.TODO, "Include the duplicate capture steps from discovery.", false, today.minusDays(2));
    task("Confirm the Summit store shortlist", summit, lisa, PriorityLevel.LOW, today.plusDays(5), null,
        TaskStatus.IN_PROGRESS, "Region managers still need to name the pilot stores.", false, today.minusDays(3));
    task("Collect depot feedback", global, david, PriorityLevel.MEDIUM, today.plusDays(6), null,
        TaskStatus.TODO, "Two depots are live. Capture what dispatch still does by hand.", false, today.minusDays(1));
    task("Share the intake checklist", health, tanja, PriorityLevel.MEDIUM, today.plusDays(2), "09:15",
        TaskStatus.TODO, "Send the revised checklist before the checkpoint.", false, today.minusDays(4));
    task("Close-out pack for EduFutures", edu, michael, PriorityLevel.LOW, today.minusDays(10), null,
        TaskStatus.COMPLETED, "Handover pack accepted.", false, today.minusDays(20));
    task("Book the BrightPath discovery", bright, lethabo, PriorityLevel.MEDIUM, today.plusDays(3), "10:00",
        TaskStatus.TODO, "Workshop is the next step for this new client.", true, today.minusDays(1));
    task("Finish the Northwind data proposal", north, tanja, PriorityLevel.HIGH, today.plusDays(1), null,
        TaskStatus.IN_PROGRESS, "Chris is waiting on the reporting model.", false, today.minusDays(5));

    alert("warn", "Follow-up overdue — XYZ Solutions", xyz, today.minusDays(1).atTime(8, 0));
    alert("warn", "Client at risk — Delta Consulting", delta, today.minusDays(1).atTime(8, 5));
    alert("info", "New AI recommendation — ABC Consulting", abc, today.atTime(7, 30));
    alert("success", "Task completed — EduFutures", edu, today.minusDays(10).atTime(16, 0));
    alert("info", "Upcoming meeting — XYZ Solutions", xyz, today.atTime(7, 40));
    alert("info", "High-priority opportunity — Alpha Tech", alpha, today.minusDays(2).atTime(9, 0));
  }

  private UserAccount staff(String name, String email, String title, String department, String phone) {
    UserAccount account = new UserAccount();
    account.setName(name);
    account.setEmail(email);
    account.setPasswordHash(Passwords.hash("nexus2026"));
    account.setTitle(title);
    account.setDepartment(department);
    account.setPhone(phone);
    account.setInitials(AuthService.initials(name));
    account.setNotifyFollowUps(true);
    account.setNotifyMeetings(true);
    account.setNotifyAi(true);
    account.setLanguage("English (UK)");
    account.setDateFormat("DD MMM YYYY");
    return users.save(account);
  }

  private Client client(
      String organisation, String industry, String contact, String email, String phone, UserAccount assignee,
      ClientStatus status, PriorityLevel priority, LocalDate last, LocalDate next, LocalDate since,
      String project, ProjectPhase phase, int progress, String notes, String pain, String stakeholders,
      String requirements, String constraints, String compliance, String contracts, LocalDate created) {
    Client client = new Client();
    client.setOrganisation(organisation);
    client.setIndustry(industry);
    client.setContactPerson(contact);
    client.setEmail(email);
    client.setPhone(phone);
    client.setAssignee(assignee);
    client.setStatus(status);
    client.setPriority(priority);
    client.setLastInteraction(last);
    client.setNextFollowUp(next);
    client.setClientSince(since);
    client.setCurrentProject(project);
    client.setPhase(phase);
    client.setProgress(progress);
    client.setNotes(notes);
    client.setPainPoints(pain);
    client.setStakeholders(stakeholders);
    client.setRequirements(requirements);
    client.setTechnicalConstraints(constraints);
    client.setCompliance(compliance);
    client.setContracts(contracts);
    client.setCreatedAt(created.atStartOfDay());
    client.setUpdatedAt(LocalDateTime.now());
    return clients.save(client);
  }

  private void act(Client client, UserAccount actor, ActivityType type, String title, String detail, LocalDateTime when) {
    Activity activity = new Activity();
    activity.setClient(client);
    activity.setActor(actor);
    activity.setType(type);
    activity.setTitle(title);
    activity.setDetail(detail);
    activity.setOccurredOn(when);
    activity.setReportOnly(false);
    activities.save(activity);
  }

  private void task(
      String title, Client client, UserAccount assignee, PriorityLevel priority, LocalDate due, String time,
      TaskStatus status, String notes, boolean followUp, LocalDate created) {
    TaskItem task = new TaskItem();
    task.setTitle(title);
    task.setClient(client);
    task.setAssignee(assignee);
    task.setPriority(priority);
    task.setDueDate(due);
    task.setDueTime(time);
    task.setStatus(status);
    task.setNotes(notes);
    task.setFollowUp(followUp);
    task.setCreatedAt(created.atStartOfDay());
    tasks.save(task);
  }

  private void alert(String tone, String message, Client client, LocalDateTime when) {
    Notification notification = new Notification();
    notification.setTone(tone);
    notification.setMessage(message);
    notification.setClient(client);
    notification.setRead(false);
    notification.setCreatedAt(when);
    notifications.save(notification);
  }
}
