
package com.cybershield.service;

import com.cybershield.domain.Incident;
import com.cybershield.domain.ScamPattern;
import com.cybershield.repository.IncidentRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class ScamPatternDetectionService {

    private final IncidentRepository incidentRepository;

    public ScamPatternDetectionService(
            IncidentRepository incidentRepository) {
        this.incidentRepository = incidentRepository;
    }

    private static class PatternDefinition {

        String name;
        String description;
        List<String> keywords;

        PatternDefinition(String name,
                          String description,
                          List<String> keywords) {
            this.name = name;
            this.description = description;
            this.keywords = keywords;
        }
    }

    public List<ScamPattern> detectPatterns() {

        List<Incident> incidents =
                incidentRepository.findAllByOrderByCreatedAtDesc();

        List<PatternDefinition> definitions = List.of(

                new PatternDefinition(
                        "OTP and Account Verification Scams",
                        "Reports involving suspicious OTP requests or fake account verification messages.",
                        List.of("otp", "verification code", "one time password",
                                "account verification", "security code")
                ),

                new PatternDefinition(
                        "Banking and Financial Scams",
                        "Reports involving suspicious banking messages, fake transactions or payment requests.",
                        List.of("bank account", "banking", "account blocked",
                                "transaction", "payment fraud", "atm")
                ),

                new PatternDefinition(
                        "Fake Prize and Lottery Scams",
                        "Reports involving fake prize notifications, lottery claims or reward messages.",
                        List.of("lottery", "prize", "winner",
                                "winning amount", "claim reward", "lucky draw")
                ),

                new PatternDefinition(
                        "Phishing and Fake Links",
                        "Reports involving suspicious links designed to collect personal or account information.",
                        List.of("phishing", "fake link", "suspicious link",
                                "click here", "login link", "password reset")
                ),

                new PatternDefinition(
                        "Impersonation and Fake Identity Scams",
                        "Reports involving people pretending to represent trusted organizations or individuals.",
                        List.of("impersonation", "fake identity", "pretending",
                                "fake profile", "impersonating", "government official")
                ),

                new PatternDefinition(
                        "Job and Employment Scams",
                        "Reports involving suspicious job offers, recruitment fees or fake employment opportunities.",
                        List.of("fake job", "job offer", "registration fee",
                                "recruitment fee", "work from home", "job scam")
                ),

                new PatternDefinition(
                        "Investment and Cryptocurrency Scams",
                        "Reports involving suspicious investment schemes or unrealistic financial returns.",
                        List.of("investment", "crypto", "cryptocurrency",
                                "guaranteed profit", "double money", "trading scheme")
                )

        );

        List<ScamPattern> detectedPatterns = new ArrayList<>();

        for (PatternDefinition definition : definitions) {

            int matchingReports = 0;

            for (Incident incident : incidents) {

                String searchableText =
                        ((incident.getTitle() == null ? "" :
                                incident.getTitle()) + " " +
                                (incident.getDescription() == null ? "" :
                                        incident.getDescription()))
                                .toLowerCase();

                boolean matched = definition.keywords.stream()
                        .anyMatch(keyword ->
                                searchableText.contains(
                                        keyword.toLowerCase()));

                if (matched) {
                    matchingReports++;
                }
            }

            // At least two reports are required to flag a pattern.
            if (matchingReports >= 2) {

                detectedPatterns.add(
                        new ScamPattern(
                                definition.name,
                                definition.description,
                                matchingReports,
                                definition.keywords
                        )
                );
            }
        }

        detectedPatterns.sort(
                (first, second) ->
                        Integer.compare(
                                second.getReportCount(),
                                first.getReportCount()
                        )
        );

        return detectedPatterns;
    }

    public int getTotalDetectedPatterns() {
        return detectPatterns().size();
    }
}
