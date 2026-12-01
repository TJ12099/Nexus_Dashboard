package com.nexus.clienthub.web;

import com.nexus.clienthub.dto.ApiModels.ActivityView;
import com.nexus.clienthub.dto.ApiModels.ClientDetail;
import com.nexus.clienthub.dto.ApiModels.ClientView;
import com.nexus.clienthub.dto.Requests.ActivityWrite;
import com.nexus.clienthub.dto.Requests.ClientWrite;
import com.nexus.clienthub.dto.Requests.NoteWrite;
import com.nexus.clienthub.service.ClientService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/clients")
public class ClientController {
  private final ClientService clients;

  public ClientController(ClientService clients) {
    this.clients = clients;
  }

  @GetMapping
  public List<ClientView> list(
      @RequestParam(required = false) String q,
      @RequestParam(required = false) String status,
      @RequestParam(required = false) String priority,
      @RequestParam(required = false) Long assigneeId) {
    return clients.list(q, status, priority, assigneeId);
  }

  @PostMapping
  public ClientView create(@RequestBody ClientWrite body, @RequestAttribute("userId") Long userId) {
    return clients.create(body, userId);
  }

  @GetMapping("/{id}")
  public ClientDetail detail(@PathVariable Long id) {
    return clients.detail(id);
  }

  @PutMapping("/{id}")
  public ClientView update(
      @PathVariable Long id, @RequestBody ClientWrite body, @RequestAttribute("userId") Long userId) {
    return clients.update(id, body, userId);
  }

  @PostMapping("/{id}/notes")
  public ClientDetail note(
      @PathVariable Long id, @RequestBody NoteWrite body, @RequestAttribute("userId") Long userId) {
    return clients.addNote(id, body.text(), userId);
  }

  @PostMapping("/{id}/activities")
  public ActivityView activity(
      @PathVariable Long id, @RequestBody ActivityWrite body, @RequestAttribute("userId") Long userId) {
    return clients.addActivity(id, body, userId);
  }
}
