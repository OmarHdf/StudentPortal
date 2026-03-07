package com.example.studentportal.controller;

import com.example.studentportal.model.User;
import com.example.studentportal.repository.NoteRepository;
import com.example.studentportal.repository.NoteRequestRepository;
import com.example.studentportal.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    private final UserRepository userRepo;
    private final NoteRepository noteRepo;
    private final NoteRequestRepository requestRepo;

    public DashboardController(UserRepository userRepo,
                               NoteRepository noteRepo,
                               NoteRequestRepository requestRepo) {
        this.userRepo = userRepo;
        this.noteRepo = noteRepo;
        this.requestRepo = requestRepo;
    }

    // =======================
    // DASHBOARD USER
    // =======================
    @GetMapping("/dashboard")
    public String userDashboard(Model model, Authentication authentication) {

        String username = authentication.getName();
        User user = userRepo.findByUsername(username);

        if (user == null) {
            return "redirect:/login?error";
        }

        model.addAttribute("username", user.getUsername());
        model.addAttribute("email", user.getEmail());
        model.addAttribute("myNotes", noteRepo.findAllByStudent(user));
        model.addAttribute("myRequests", requestRepo.findAllByStudent(user));

        return "dashboard"; // dashboard.html
    }
}
