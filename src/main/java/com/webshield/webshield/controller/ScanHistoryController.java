
package com.webshield.webshield.controller;

import com.webshield.webshield.model.ScanHistoryRepository;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.data.domain.Sort;

@Controller
public class ScanHistoryController {

    private final ScanHistoryRepository repository;

    public ScanHistoryController(ScanHistoryRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/history")
    public String showHistory(Model model) {

        model.addAttribute(
                "history",
                repository.findAll(
                        Sort.by(Sort.Direction.DESC, "scannedAt")
                )
        );

        return "history";
    }
}
