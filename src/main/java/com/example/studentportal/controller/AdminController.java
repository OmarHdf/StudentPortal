package com.example.studentportal.controller;

import com.example.studentportal.repository.NoteRepository;
import com.example.studentportal.repository.NoteRequestRepository;
import com.example.studentportal.repository.UserRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.security.Principal;

@Controller
public class AdminController {

    private final UserRepository userRepository;
    private final NoteRepository noteRepository;
    private final NoteRequestRepository noteRequestRepository;

    public AdminController(UserRepository userRepository,
                           NoteRepository noteRepository,
                           NoteRequestRepository noteRequestRepository) {
        this.userRepository = userRepository;
        this.noteRepository = noteRepository;
        this.noteRequestRepository = noteRequestRepository;
    }

    // ✅ DASHBOARD ADMIN
    @GetMapping("/admin/dashboard")
    public String adminDashboard(Model model, Principal principal) {

        model.addAttribute("username", principal.getName());
        model.addAttribute("totalUsers", userRepository.count());
        model.addAttribute("totalNotes", noteRepository.count());
        model.addAttribute("pendingRequests",
                noteRequestRepository.countByStatus(
                        com.example.studentportal.model.NoteRequest.Status.PENDING
                )
        );

        return "admin"; // admin.html
    }

    // ✅ PAGE DES DEMANDES
    @GetMapping("/admin/requests")
    public String adminRequests(Model model) {

        model.addAttribute("requests", noteRequestRepository.findAll());
        return "admin_requests";
    }
}
