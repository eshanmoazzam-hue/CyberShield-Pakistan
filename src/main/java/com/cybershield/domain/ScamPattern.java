
package com.cybershield.domain;

import java.util.List;

public class ScamPattern {

    private String patternName;
    private String description;
    private int reportCount;
    private List<String> keywords;

    public ScamPattern(String patternName,
                       String description,
                       int reportCount,
                       List<String> keywords) {

        this.patternName = patternName;
        this.description = description;
        this.reportCount = reportCount;
        this.keywords = keywords;
    }

    public String getPatternName() {
        return patternName;
    }

    public void setPatternName(String patternName) {
        this.patternName = patternName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getReportCount() {
        return reportCount;
    }

    public void setReportCount(int reportCount) {
        this.reportCount = reportCount;
    }

    public List<String> getKeywords() {
        return keywords;
    }

    public void setKeywords(List<String> keywords) {
        this.keywords = keywords;
    }
}
