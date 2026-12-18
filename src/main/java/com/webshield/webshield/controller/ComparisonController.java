
package com.webshield.webshield.controller;

import com.webshield.webshield.model.ScanHistory;
import com.webshield.webshield.model.ScanHistoryRepository;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
public class ComparisonController {

    private final ScanHistoryRepository repository;

    public ComparisonController(ScanHistoryRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/compare")
    public String showComparisonPage(Model model) {

        List<ScanHistory> scans = repository.findAll();

        model.addAttribute("scans", scans);

        return "compare";
    }

    @PostMapping("/compare")
    public String compareWebsites(
            @RequestParam Long scan1,
            @RequestParam Long scan2,
            Model model) {

        if (scan1.equals(scan2)) {
            model.addAttribute("error",
                    "Please select two different scans.");
            model.addAttribute("scans", repository.findAll());
            return "compare";
        }

        ScanHistory first = repository.findById(scan1).orElse(null);
        ScanHistory second = repository.findById(scan2).orElse(null);

        if (first == null || second == null) {
            model.addAttribute("error",
                    "One or both selected scans were not found.");
            model.addAttribute("scans", repository.findAll());
            return "compare";
        }

        model.addAttribute("first", first);
        model.addAttribute("second", second);

        return "compare";
    }
}
