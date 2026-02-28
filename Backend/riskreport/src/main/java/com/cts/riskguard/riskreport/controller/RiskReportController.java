package com.cts.riskguard.riskreport.controller;

import com.cts.riskguard.riskreport.model.DbJsonRiskReport;
import com.cts.riskguard.riskreport.repository.DbJsonRiskReportRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/riskReports")
@RequiredArgsConstructor
public class RiskReportController {

    private final DbJsonRiskReportRepository repository;

    /**
     * Returns exactly the db.json structure you asked for.
     */
    @GetMapping
    public Map<String, List<DbJsonRiskReport>> getAllReports() {
        Map<String, List<DbJsonRiskReport>> body = new HashMap<>();
        body.put("riskReports", repository.findAll());
        return body;
    }

    @GetMapping("/{id}")
    public DbJsonRiskReport getReportById(@PathVariable Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new jakarta.persistence.EntityNotFoundException("RiskReport not found with id: " + id));
    }

    @PostMapping
    public DbJsonRiskReport create(@RequestBody DbJsonRiskReport report) {
        // id can be passed or auto-generated; if passed, it will be used.
        return repository.save(report);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        repository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
