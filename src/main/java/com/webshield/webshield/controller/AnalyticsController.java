
package com.webshield.webshield.controller;

import com.webshield.webshield.model.ScanHistory;
import com.webshield.webshield.model.ScanHistoryRepository;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;


import java.util.Comparator;
import java.time.format.DateTimeFormatter;
import java.util.stream.Collectors;
import java.util.List;

@Controller
public class AnalyticsController {

    private final ScanHistoryRepository repository;

    public AnalyticsController(ScanHistoryRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/analytics")
    public String showAnalytics(Model model) {

        List<ScanHistory> scans = repository.findAll();


        scans.sort(Comparator.comparing(
        ScanHistory::getScannedAt,
        Comparator.nullsLast(Comparator.naturalOrder())
));

DateTimeFormatter formatter =
        DateTimeFormatter.ofPattern("dd-MM HH:mm");

String scoreLabels = scans.stream()
        .map(scan -> scan.getScannedAt() == null
                ? ""
                : scan.getScannedAt().format(formatter))
        .collect(Collectors.joining("|"));

String scoreValues = scans.stream()
        .map(scan -> scan.getScore() == null
                ? "0"
                : scan.getScore().toString())
        .collect(Collectors.joining(","));

model.addAttribute("scoreLabels", scoreLabels);
model.addAttribute("scoreValues", scoreValues);

        model.addAttribute("scans", scans);

        long totalScans = scans.size();

        double averageScore = scans.stream()
                .filter(scan -> scan.getScore() != null)
                .mapToInt(ScanHistory::getScore)
                .average()
                .orElse(0);

        long highRisk = scans.stream()
                .filter(scan -> "HIGH".equalsIgnoreCase(scan.getRiskLevel()))
                .count();

        long mediumRisk = scans.stream()
                .filter(scan -> "MEDIUM".equalsIgnoreCase(scan.getRiskLevel()))
                .count();

        long lowRisk = scans.stream()
                .filter(scan -> "LOW".equalsIgnoreCase(scan.getRiskLevel()))
                .count();

        model.addAttribute("totalScans", totalScans);
        model.addAttribute("averageScore", Math.round(averageScore));
        model.addAttribute("highRisk", highRisk);
        model.addAttribute("mediumRisk", mediumRisk);
        model.addAttribute("lowRisk", lowRisk);

        return "analytics";
    }
}
