package com.nexus.clienthub.web;

import com.nexus.clienthub.dto.ApiModels.TaskView;
import com.nexus.clienthub.dto.Requests.TaskPatch;
import com.nexus.clienthub.dto.Requests.TaskWrite;
import com.nexus.clienthub.service.TaskService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {
  private final TaskService tasks;

  public TaskController(TaskService tasks) {
    this.tasks = tasks;
  }

  @GetMapping
  public List<TaskView> list(
      @RequestParam(required = false) String status,
      @RequestParam(required = false) String priority,
      @RequestParam(required = false) Long assigneeId,
      @RequestParam(required = false) Long clientId) {
    return tasks.list(status, priority, assigneeId, clientId);
  }

  @PostMapping
  public TaskView create(@RequestBody TaskWrite body, @RequestAttribute("userId") Long userId) {
    return tasks.create(body, userId);
  }

  @PatchMapping("/{id}")
  public TaskView update(@PathVariable Long id, @RequestBody TaskPatch body) {
    return tasks.update(id, body);
  }
}
