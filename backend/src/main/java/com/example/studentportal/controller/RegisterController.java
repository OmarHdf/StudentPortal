package com.example.studentportal.controller;

import com.example.studentportal.model.User;
import com.example.studentportal.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class RegisterController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public RegisterController(UserRepository userRepository, PasswordEncoder passwordEncoder){
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // GET /register → affiche le formulaire avec un objet User vide
    @GetMapping("/register")
    public String showForm(Model model) {
        model.addAttribute("user", new User());
        return "register"; // register.html
    }

    // POST /register → enregistre l'utilisateur après vérification
    @PostMapping("/register")
    public String registerUser(@ModelAttribute User user, Model model){
        // Vérifie si les mots de passe correspondent
        if(!user.getPassword().equals(user.getConfirmPassword())){
            model.addAttribute("errorMessage", "Passwords do not match");
            model.addAttribute("user", user);
            return "register";
        }

        // Encode le mot de passe et définit le rôle/utilisateur actif
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRole("USER");
        user.setEnabled(true);
        userRepository.save(user);

        return "redirect:/login";
    }
}
