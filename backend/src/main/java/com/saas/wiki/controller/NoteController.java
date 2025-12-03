package com.saas.wiki.controller;

import com.saas.core.exception.ApiException;
import com.saas.tenant.context.TenantContext;
import com.saas.wiki.dto.NoteDto;
import com.saas.wiki.entity.Note;
import com.saas.wiki.repository.NoteRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/notes")
public class NoteController {

    private final NoteRepository noteRepository;

    public NoteController(NoteRepository noteRepository) {
        this.noteRepository = noteRepository;
    }

    @GetMapping
    public ResponseEntity<List<NoteDto>> getNotes(@RequestParam Long ownerId) {
        Long tenantId = TenantContext.get();
        List<NoteDto> notes = noteRepository.findByTenantIdAndOwnerIdOrderByIsPinnedDescCreatedAtDesc(tenantId, ownerId)
                .stream()
                .map(this::toDto)
                .toList();
        return ResponseEntity.ok(notes);
    }

    @PostMapping
    public ResponseEntity<NoteDto> createNote(@RequestBody NoteDto dto) {
        Long tenantId = TenantContext.get();

        Note note = new Note();
        note.setTenantId(tenantId);
        note.setTitle(dto.title());
        note.setContent(dto.content());
        note.setOwnerId(dto.ownerId());
        note.setColor(dto.color());

        note = noteRepository.save(note);
        return ResponseEntity.ok(toDto(note));
    }

    @PutMapping("/{id}")
    public ResponseEntity<NoteDto> updateNote(@PathVariable Long id, @RequestBody NoteDto dto) {
        Note note = noteRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Note not found"));

        note.setTitle(dto.title());
        note.setContent(dto.content());
        note.setIsPinned(dto.isPinned());
        note.setColor(dto.color());

        note = noteRepository.save(note);
        return ResponseEntity.ok(toDto(note));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteNote(@PathVariable Long id) {
        noteRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    private NoteDto toDto(Note n) {
        return new NoteDto(n.getId(), n.getTitle(), n.getContent(), n.getOwnerId(),
                n.getIsPinned(), n.getColor());
    }
}

