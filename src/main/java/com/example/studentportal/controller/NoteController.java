package com.example.studentportal.controller;

import com.example.studentportal.model.*;
import com.example.studentportal.repository.*;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

@Controller
@RequestMapping("/notes")
public class NoteController {

    private final ClasseRepository classeRepository;
    private final NoteRepository noteRepository;
    private final NoteRequestRepository requestRepository;
    private final UserRepository userRepository;

    public NoteController(ClasseRepository classeRepository,
                          NoteRepository noteRepository,
                          NoteRequestRepository requestRepository,
                          UserRepository userRepository) {
        this.classeRepository = classeRepository;
        this.noteRepository = noteRepository;
        this.requestRepository = requestRepository;
        this.userRepository = userRepository;
    }

    // ===============================
    // ÉTUDIANT : DEMANDE D'ACCÈS
    // ===============================
    @GetMapping("/request")
    public String requestForm(Model model) {
        model.addAttribute("classes", classeRepository.findAll());
        return "request_note_access";
    }

    @PostMapping("/request")
    public String submitRequest(@RequestParam Long classeId,
                                Authentication authentication) {

        User student = userRepository.findByUsername(authentication.getName());
        Classe classe = classeRepository.findById(classeId).orElseThrow();

        NoteRequest req = new NoteRequest();
        req.setStudent(student);
        req.setClasse(classe);
        req.setStatus(NoteRequest.Status.PENDING);

        requestRepository.save(req);
        return "redirect:/dashboard";
    }

    // ===============================
    // ADMIN : LISTE DES DEMANDES
    // ===============================
    @GetMapping("/admin/requests")
    public String adminRequests(Model model) {
        model.addAttribute(
                "requests",
                requestRepository.findByStatus(NoteRequest.Status.PENDING)
        );
        return "admin_requests";
    }

    @PostMapping("/admin/requests/approve")
    public String approveRequest(@RequestParam Long requestId) {
        NoteRequest req = requestRepository.findById(requestId).orElseThrow();
        req.setStatus(NoteRequest.Status.APPROVED);
        requestRepository.save(req);
        return "redirect:/notes/admin/requests";
    }

    @PostMapping("/admin/requests/reject")
    public String rejectRequest(@RequestParam Long requestId) {
        NoteRequest req = requestRepository.findById(requestId).orElseThrow();
        req.setStatus(NoteRequest.Status.REJECTED);
        requestRepository.save(req);
        return "redirect:/notes/admin/requests";
    }

    // ===============================
    // ADMIN : UPLOAD CSV DES NOTES
    // ===============================
    @PostMapping("/admin/upload")
    public String uploadNotes(@RequestParam MultipartFile file) throws IOException {

        try (BufferedReader reader =
                     new BufferedReader(new InputStreamReader(file.getInputStream()))) {

            String line;
            while ((line = reader.readLine()) != null) {

                // Format CSV attendu :
                // username,classeId,subject,value
                String[] data = line.split(",");

                User student = userRepository.findByUsername(data[0]);
                Classe classe = classeRepository
                        .findById(Long.parseLong(data[1]))
                        .orElseThrow();

                Note note = new Note();
                note.setStudent(student);
                note.setClasse(classe);
                note.setSubject(data[2]);
                note.setValue(Double.parseDouble(data[3]));

                noteRepository.save(note);
            }
        }

        return "redirect:/admin/dashboard";
    }
}




