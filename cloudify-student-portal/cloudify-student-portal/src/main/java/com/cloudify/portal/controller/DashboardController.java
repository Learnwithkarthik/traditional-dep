package com.cloudify.portal.controller;

import com.cloudify.portal.model.AppUser;
import com.cloudify.portal.model.LearningTask;
import com.cloudify.portal.repository.AppUserRepository;
import com.cloudify.portal.repository.LearningTaskRepository;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
public class DashboardController {

    private final AppUserRepository userRepository;
    private final LearningTaskRepository taskRepository;

    public DashboardController(AppUserRepository userRepository,
                               LearningTaskRepository taskRepository) {
        this.userRepository = userRepository;
        this.taskRepository = taskRepository;
    }

    private AppUser currentUser(Authentication authentication) {
        return userRepository.findByEmail(authentication.getName())
            .orElseThrow(() -> new IllegalStateException("Logged-in user not found"));
    }

    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication, Model model) {
        AppUser user = currentUser(authentication);

        model.addAttribute("user", user);
        model.addAttribute("tasks", taskRepository.findByUserOrderByCreatedAtDesc(user));
        model.addAttribute("newTask", new LearningTask());
        model.addAttribute("completedCount", taskRepository.countByUserAndCompleted(user, true));
        model.addAttribute("pendingCount", taskRepository.countByUserAndCompleted(user, false));

        return "dashboard";
    }

    @PostMapping("/tasks")
    public String createTask(@Valid @ModelAttribute("newTask") LearningTask task,
                             BindingResult result,
                             Authentication authentication,
                             Model model) {
        AppUser user = currentUser(authentication);

        if (result.hasErrors()) {
            model.addAttribute("user", user);
            model.addAttribute("tasks", taskRepository.findByUserOrderByCreatedAtDesc(user));
            model.addAttribute("completedCount", taskRepository.countByUserAndCompleted(user, true));
            model.addAttribute("pendingCount", taskRepository.countByUserAndCompleted(user, false));
            return "dashboard";
        }

        task.setUser(user);
        taskRepository.save(task);
        return "redirect:/dashboard";
    }

    @PostMapping("/tasks/{id}/toggle")
    public String toggleTask(@PathVariable Long id, Authentication authentication) {
        AppUser user = currentUser(authentication);
        LearningTask task = taskRepository.findByIdAndUser(id, user)
            .orElseThrow(() -> new IllegalArgumentException("Task not found"));

        task.setCompleted(!task.isCompleted());
        taskRepository.save(task);
        return "redirect:/dashboard";
    }

    @PostMapping("/tasks/{id}/delete")
    public String deleteTask(@PathVariable Long id, Authentication authentication) {
        AppUser user = currentUser(authentication);
        LearningTask task = taskRepository.findByIdAndUser(id, user)
            .orElseThrow(() -> new IllegalArgumentException("Task not found"));

        taskRepository.delete(task);
        return "redirect:/dashboard";
    }
}
