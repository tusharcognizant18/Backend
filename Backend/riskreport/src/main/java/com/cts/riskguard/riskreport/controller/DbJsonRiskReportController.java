package com.cts.riskguard.riskreport.controller;

import com.cts.riskguard.riskreport.model.DbJsonRiskReport;
import com.cts.riskguard.riskreport.repository.DbJsonRiskReportRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/riskReports/dbjson")
@RequiredArgsConstructor
public class DbJsonRiskReportController {

    private final DbJsonRiskReportRepository repository;

    @GetMapping
    public Map<String, List<DbJsonRiskReport>> getDbJsonReports() {
        Map<String, List<DbJsonRiskReport>> body = new HashMap<>();
        body.put("riskReports", repository.findAll());
        return body;
    }
}

