package com.civicfix.complaint;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/complaints")
public class ComplaintController {
    private final ComplaintService service;

    public ComplaintController(ComplaintService service) {
        this.service = service;
    }

    @GetMapping
    public List<Complaint> getAll() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    public Complaint getOne(@PathVariable Long id) {
        return service.getById(id);
    }

    @PostMapping
    public ResponseEntity<?> create(@Valid @RequestBody ComplaintRequest request) {
        boolean possibleDuplicate = service.hasPossibleDuplicate(request);
        Complaint saved = service.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "complaint", saved,
                "possibleDuplicate", possibleDuplicate,
                "message", possibleDuplicate
                        ? "Submitted. A similar unresolved complaint exists at this category and location."
                        : "Complaint submitted successfully."
        ));
    }

    @PatchMapping("/{id}/status")
    public Complaint updateStatus(@PathVariable Long id, @Valid @RequestBody StatusRequest request) {
        return service.updateStatus(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
