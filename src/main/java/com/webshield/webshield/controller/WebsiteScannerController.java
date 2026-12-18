
package com.webshield.webshield.controller;

import com.webshield.webshield.service.WebsiteScannerService;
import com.webshield.webshield.service.PdfReportService;
import com.webshield.webshield.service.ScanHistoryService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import org.springframework.http.ResponseEntity;
import org.springframework.http.MediaType;

import java.util.Map;

@Controller
public class WebsiteScannerController {

    private final WebsiteScannerService scannerService;
    private final PdfReportService pdfReportService;
    private final ScanHistoryService scanHistoryService;

    public WebsiteScannerController(
            WebsiteScannerService scannerService,
            PdfReportService pdfReportService,
            ScanHistoryService scanHistoryService) {

        this.scannerService = scannerService;
        this.pdfReportService = pdfReportService;
        this.scanHistoryService = scanHistoryService;
    }

    @GetMapping("/")
    public String home() {
        return "index";
    }

    @PostMapping("/scan")
    public String scanWebsite(
            @RequestParam("url") String url,
            Model model) {

        Map<String, Object> report =
                scannerService.scanWebsite(url);

        if (Boolean.TRUE.equals(report.get("success"))) {
            scanHistoryService.saveScan(report);
        }

        model.addAttribute("url", url);
        model.addAttribute("report", report);

        return "index";
    }

    @GetMapping("/download-report")
    public ResponseEntity<byte[]> downloadReport(
            @RequestParam("url") String url) throws Exception {

        Map<String, Object> report =
                scannerService.scanWebsite(url);

        if (!Boolean.TRUE.equals(report.get("success"))) {
            return ResponseEntity.badRequest().build();
        }

        byte[] pdf = pdfReportService.generateReport(report);

        return ResponseEntity.ok()
                .header(
                        "Content-Disposition",
                        "attachment; filename=WebShield-Report.pdf"
                )
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }
}
