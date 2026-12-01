package com.nexus.clienthub;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.nexus.clienthub.model.Client;
import com.nexus.clienthub.model.ClientStatus;
import com.nexus.clienthub.model.PriorityLevel;
import com.nexus.clienthub.model.ProjectPhase;
import com.nexus.clienthub.service.AiRules;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

class AiRulesTest {
  @Test
  void overdueClientRecommendsFollowUp() {
    Client client = new Client();
    client.setOrganisation("XYZ Solutions");
    client.setStatus(ClientStatus.AT_RISK);
    client.setPriority(PriorityLevel.HIGH);
    client.setLastInteraction(LocalDate.now().minusDays(12));
    client.setNextFollowUp(LocalDate.now().minusDays(6));
    client.setCurrentProject("Cloud Migration Review");
    client.setPhase(ProjectPhase.IMPLEMENTATION);
    client.setProgress(40);
    client.setNotes("No response to the last two emails.");
    client.setPainPoints("The cloud migration stalled after the sponsor moved roles.");

    AiRules.Result result = AiRules.analyse(client, 1, List.of(), LocalDate.now());

    assertTrue(result.summary().contains("12 days"));
    assertEquals("At Risk", result.risk());
    assertTrue(result.actions().get(0).toLowerCase().contains("follow up"));
    assertTrue(result.opportunity().toLowerCase().contains("cloud"));
  }

  @Test
  void meetingNotesBecomeActions() {
    AiRules.Result result = AiRules.meeting(
        "Alpha Tech",
        "Client interested in automation services.\nProposal requested for phase 2.\nFollow-up required next week.");

    assertEquals(1, result.bullets().size());
    assertTrue(result.actions().stream().anyMatch(action -> action.toLowerCase().contains("proposal")));
    assertTrue(result.actions().stream().anyMatch(action -> action.toLowerCase().contains("follow-up")));
  }
}
