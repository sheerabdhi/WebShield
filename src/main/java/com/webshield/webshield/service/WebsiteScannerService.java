
package com.webshield.webshield.service;

import org.springframework.stereotype.Service;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.*;

@Service
public class WebsiteScannerService {

    public Map<String, Object> scanWebsite(String url) {

        Map<String, Object> report = new LinkedHashMap<>();
        List<Map<String, String>> issues = new ArrayList<>();

        try {
            if (!url.startsWith("http://") &&
                !url.startsWith("https://")) {
                url = "https://" + url;
            }

            URI uri = URI.create(url);

            if (!"http".equals(uri.getScheme()) &&
                !"https".equals(uri.getScheme())) {
                throw new IllegalArgumentException("Only HTTP and HTTPS URLs are allowed");
            }

            if (uri.getHost() == null ||
                uri.getUserInfo() != null) {
                throw new IllegalArgumentException("Invalid website URL");
            }

            HttpClient client = HttpClient.newBuilder()
                    .connectTimeout(Duration.ofSeconds(8))
                    .followRedirects(HttpClient.Redirect.NEVER)
                    .build();

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(uri)
                    .timeout(Duration.ofSeconds(10))
                    .header("User-Agent", "WebShield-Security-Auditor/1.0")
                    .GET()
                    .build();

            HttpResponse<Void> response = client.send(
                    request,
                    HttpResponse.BodyHandlers.discarding()
            );

            Map<String, String> headers = new TreeMap<>(
                    String.CASE_INSENSITIVE_ORDER
            );

            response.headers().map().forEach((key, values) -> {
                if (!values.isEmpty()) {
                    headers.put(key, String.join(", ", values));
                }
            });

            int score = 100;

            if (!"https".equalsIgnoreCase(uri.getScheme())) {
                addIssue(issues, "HTTPS", "High",
                        "Website is not using HTTPS",
                        "Enable HTTPS and redirect HTTP traffic to HTTPS.");
                score -= 25;
            }

            checkHeader(headers, issues, "Strict-Transport-Security",
                    "HSTS", 15,
                    "Enable HTTP Strict Transport Security.");

            checkHeader(headers, issues, "Content-Security-Policy",
                    "Content Security Policy", 15,
                    "Configure a suitable Content Security Policy.");

            checkHeader(headers, issues, "X-Frame-Options",
                    "Clickjacking Protection", 10,
                    "Configure X-Frame-Options or CSP frame-ancestors.");

            checkHeader(headers, issues, "X-Content-Type-Options",
                    "MIME Sniffing Protection", 10,
                    "Set X-Content-Type-Options to nosniff.");

            checkHeader(headers, issues, "Referrer-Policy",
                    "Referrer Policy", 10,
                    "Configure a suitable Referrer-Policy.");

            checkHeader(headers, issues, "Permissions-Policy",
                    "Permissions Policy", 10,
                    "Restrict browser features that are not required.");

            score = Math.max(0, score -
                    issues.stream()
                            .mapToInt(issue ->
                                    Integer.parseInt(issue.get("penalty")))
                            .sum());

            report.put("url", uri.toString());
            report.put("statusCode", response.statusCode());
            report.put("score", score);
            report.put("risk", score >= 80 ? "LOW" :
                    score >= 50 ? "MEDIUM" : "HIGH");
            report.put("issues", issues);
            report.put("totalIssues", issues.size());
            report.put("success", true);

        } catch (Exception e) {
            report.put("success", false);
            report.put("error", e.getMessage());
        }

        return report;
    }

    private void checkHeader(
            Map<String, String> headers,
            List<Map<String, String>> issues,
            String header,
            String name,
            int penalty,
            String recommendation) {

        if (!headers.containsKey(header)) {
            addIssue(issues, name, "Medium",
                    header + " header is missing",
                    recommendation, penalty);
        }
    }

    private void addIssue(
            List<Map<String, String>> issues,
            String name,
            String severity,
            String description,
            String recommendation) {

        addIssue(issues, name, severity, description,
                recommendation, severity.equals("High") ? 25 : 10);
    }

    private void addIssue(
            List<Map<String, String>> issues,
            String name,
            String severity,
            String description,
            String recommendation,
            int penalty) {

        Map<String, String> issue = new LinkedHashMap<>();

        issue.put("name", name);
        issue.put("severity", severity);
        issue.put("description", description);
        issue.put("recommendation", recommendation);
        issue.put("penalty", String.valueOf(penalty));

        issues.add(issue);
    }
}
