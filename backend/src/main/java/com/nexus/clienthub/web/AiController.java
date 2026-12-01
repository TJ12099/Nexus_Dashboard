package com.nexus.clienthub.web;

import com.nexus.clienthub.dto.ApiModels.AiView;
import com.nexus.clienthub.dto.Requests.AiClient;
import com.nexus.clienthub.dto.Requests.Meeting;
import com.nexus.clienthub.service.AiService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ai")
public class AiController {
  private final AiService ai;

  public AiController(AiService ai) {
    this.ai = ai;
  }

  @PostMapping("/summary")
  public AiView summary(@RequestBody AiClient body, @RequestAttribute("userId") Long userId) {
    return ai.summary(body.clientId(), userId);
  }

  @PostMapping("/follow-up")
  public AiView followUp(@RequestBody AiClient body, @RequestAttribute("userId") Long userId) {
    return ai.followUp(body.clientId(), userId);
  }

  @PostMapping("/actions")
  public AiView actions(@RequestBody AiClient body, @RequestAttribute("userId") Long userId) {
    return ai.actions(body.clientId(), userId);
  }

  @PostMapping("/opportunities")
  public AiView opportunities(@RequestBody AiClient body, @RequestAttribute("userId") Long userId) {
    return ai.opportunities(body.clientId(), userId);
  }

  @PostMapping("/meeting")
  public AiView meeting(@RequestBody Meeting body, @RequestAttribute("userId") Long userId) {
    return ai.meeting(body.clientId(), body.notes(), userId);
  }

  @GetMapping("/history")
  public List<AiView> history() {
    return ai.history();
  }
}
