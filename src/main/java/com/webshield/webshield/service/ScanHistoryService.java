
package com.webshield.webshield.service;

import com.webshield.webshield.model.ScanHistory;
import com.webshield.webshield.model.ScanHistoryRepository;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;

@Service
public class ScanHistoryService {

    private final ScanHistoryRepository repository;

    public ScanHistoryService(ScanHistoryRepository repository) {
        this.repository = repository;
    }

    public void saveScan(Map<String, Object> report) {

        if (!Boolean.TRUE.equals(report.get("success"))) {
            return;
        }

        ScanHistory history = new ScanHistory();

        history.setUrl((String) report.get("url"));
        history.setScore(((Number) report.get("score")).intValue());
        history.setRiskLevel((String) report.get("risk"));
        history.setTotalIssues(
                ((Number) report.get("totalIssues")).intValue()
        );
        history.setScannedAt(LocalDateTime.now());

        repository.save(history);
    }
}

