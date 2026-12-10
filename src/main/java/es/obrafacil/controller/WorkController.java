package es.obrafacil.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import es.obrafacil.dto.WorkRequest;
import es.obrafacil.dto.WorkResponse;
import es.obrafacil.model.WorkStatus;
import es.obrafacil.service.WorkService;
import jakarta.validation.Valid;

/** API REST de obras: /api/works (admite el filtro ?status=PENDIENTE|EN_CURSO|FINALIZADA). */
@RestController
@RequestMapping("/api/works")
public class WorkController {

    private final WorkService workService;

    public WorkController(WorkService workService) {
        this.workService = workService;
    }

    @GetMapping
    public List<WorkResponse> findAll(@RequestParam(required = false) WorkStatus status) {
        return workService.findAll(status);
    }

    @GetMapping("/{id}")
    public WorkResponse findById(@PathVariable Long id) {
        return workService.findById(id);
    }

    @PostMapping
    public ResponseEntity<WorkResponse> create(@Valid @RequestBody WorkRequest request) {
        WorkResponse created = workService.create(request);
        return ResponseEntity.created(URI.create("/api/works/" + created.id())).body(created);
    }

    @PutMapping("/{id}")
    public WorkResponse update(@PathVariable Long id, @Valid @RequestBody WorkRequest request) {
        return workService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        workService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
