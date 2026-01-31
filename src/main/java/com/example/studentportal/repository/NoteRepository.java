package com.example.studentportal.repository;

import com.example.studentportal.model.Note;
import com.example.studentportal.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NoteRepository extends JpaRepository<Note, Long> {

    // Pour dashboard USER
    List<Note> findAllByStudent(User student);
}
