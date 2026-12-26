package com.civicfix.complaint;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class ComplaintService {
    private final ComplaintRepository repository;

    public ComplaintService(ComplaintRepository repository) {
        this.repository = repository;
    }

    public List<Complaint> getAll() {
        return repository.findAllByOrderByCreatedAtDesc();
    }

    public Complaint getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ComplaintNotFoundException(id));
    }

    @Transactional
    public Complaint create(ComplaintRequest request) {
        String category = request.category().trim();
        String location = request.location().trim();

        // A simple duplicate hint: same category + same location + unresolved report.
        List<Complaint> possibleDuplicates =
                repository.findByCategoryIgnoreCaseAndLocationIgnoreCaseAndStatusNot(
                        category, location, ComplaintStatus.RESOLVED);

        Complaint complaint = new Complaint();
        complaint.setTitle(request.title().trim());
        complaint.setCategory(category);
        complaint.setDescription(request.description().trim());
        complaint.setLocation(location);
        complaint.setSeverity(request.severity());
        complaint.setAffectedPeople(request.affectedPeople());
        complaint.setStatus(ComplaintStatus.PENDING);
        complaint.setPriorityScore(calculatePriority(request.severity(), request.affectedPeople()));
        Complaint saved = repository.save(complaint);

        // Duplicate information is returned through a header by the controller.
        return saved;
    }

    @Transactional
    public Complaint updateStatus(Long id, StatusRequest request) {
        Complaint complaint = getById(id);
        complaint.setStatus(ComplaintStatus.valueOf(request.status()));
        return repository.save(complaint);
    }

    public boolean hasPossibleDuplicate(ComplaintRequest request) {
        return !repository.findByCategoryIgnoreCaseAndLocationIgnoreCaseAndStatusNot(
                request.category().trim(), request.location().trim(), ComplaintStatus.RESOLVED).isEmpty();
    }

    public void delete(Long id) {
        Complaint complaint = getById(id);
        repository.delete(complaint);
    }

    private int calculatePriority(String severity, int affectedPeople) {
        int severityPoints = switch (severity) {
            case "HIGH" -> 60;
            case "MEDIUM" -> 35;
            default -> 10;
        };
        int peoplePoints = Math.min(affectedPeople, 100) / 2;
        return Math.min(100, severityPoints + peoplePoints);
    }
}
