package com.saas.wiki.repository;

import com.saas.wiki.entity.Note;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface NoteRepository extends JpaRepository<Note, Long> {

    List<Note> findByOwnerIdOrderByIsPinnedDescCreatedAtDesc(Long ownerId);

    List<Note> findByTenantIdAndOwnerIdOrderByIsPinnedDescCreatedAtDesc(Long tenantId, Long ownerId);
}

