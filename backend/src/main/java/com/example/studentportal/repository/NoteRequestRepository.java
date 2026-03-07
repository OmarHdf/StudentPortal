package com.example.studentportal.repository;

import com.example.studentportal.model.NoteRequest;
import com.example.studentportal.model.NoteRequest.Status;
import com.example.studentportal.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NoteRequestRepository extends JpaRepository<NoteRequest, Long> {

    // Pour dashboard USER
    List<NoteRequest> findAllByStudent(User student);

    // Pour admin
    List<NoteRequest> findByStatus(Status status);

    long countByStatus(Status status);
}
