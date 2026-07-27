package com.riseup.backend.auth.repository;

import com.riseup.backend.auth.domain.UserNote;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface UserNoteRepository extends JpaRepository<UserNote, Long> {
    List<UserNote> findByUser_IdOrderByCreatedAtDesc(UUID userId);
}
