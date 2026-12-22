package com.aurgho.framework.api;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Builder for Certificate of Insurance request bodies, so tests read like the business rule:
 *
 *   CertificateBuilder.standardCompliant().withoutCoverage("AUTO_LIABILITY").build()
 *
 * Dates are relative to today, so tests never go stale.
 */
public final class CertificateBuilder {

    private String insurer = "Safe Harbor Mutual";
    private String policyNumber = "POL-" + (100000 + (int) (Math.random() * 900000));
    private Object additionalInsured = Boolean.TRUE;
    private final List<Map<String, Object>> coverages = new ArrayList<>();

    private CertificateBuilder() {
    }

    public static CertificateBuilder empty() {
        return new CertificateBuilder();
    }

    /** Meets every STANDARD requirement: GL 1M/2M, Auto 1M, Workers Comp 500K, valid for a year. */
    public static CertificateBuilder standardCompliant() {
        return new CertificateBuilder()
                .withCoverage("GENERAL_LIABILITY", 1_000_000, 2_000_000, -30, 335)
                .withCoverage("AUTO_LIABILITY", 1_000_000, 1_000_000, -30, 335)
                .withCoverage("WORKERS_COMPENSATION", 500_000, 500_000, -30, 335);
    }

    /** Meets every HIGH_RISK requirement: GL 2M/4M, Auto 1M, Workers Comp 1M, Umbrella 5M. */
    public static CertificateBuilder highRiskCompliant() {
        return new CertificateBuilder()
                .withCoverage("GENERAL_LIABILITY", 2_000_000, 4_000_000, -30, 335)
                .withCoverage("AUTO_LIABILITY", 1_000_000, 1_000_000, -30, 335)
                .withCoverage("WORKERS_COMPENSATION", 1_000_000, 1_000_000, -30, 335)
                .withCoverage("UMBRELLA", 5_000_000, 5_000_000, -30, 335);
    }

    /** Adds a coverage; dates are given as days from today (negative = in the past). */
    public CertificateBuilder withCoverage(String type, long perOccurrence, long aggregate,
                                           int effectiveInDays, int expiresInDays) {
        Map<String, Object> c = new LinkedHashMap<>();
        c.put("type", type);
        c.put("perOccurrenceLimit", perOccurrence);
        c.put("aggregateLimit", aggregate);
        c.put("effectiveDate", LocalDate.now().plusDays(effectiveInDays).toString());
        c.put("expiryDate", LocalDate.now().plusDays(expiresInDays).toString());
        coverages.add(c);
        return this;
    }

    public CertificateBuilder withoutCoverage(String type) {
        coverages.removeIf(c -> type.equals(c.get("type")));
        return this;
    }

    /** Changes one field of an existing coverage, e.g. ("GENERAL_LIABILITY", "perOccurrenceLimit", 500000). */
    public CertificateBuilder setCoverageField(String type, String field, Object value) {
        coverages.stream().filter(c -> type.equals(c.get("type"))).forEach(c -> c.put(field, value));
        return this;
    }

    /** Changes a field on every coverage (e.g. expire them all). */
    public CertificateBuilder setAllCoveragesField(String field, Object value) {
        coverages.forEach(c -> c.put(field, value));
        return this;
    }

    public CertificateBuilder insurer(String value) {
        this.insurer = value;
        return this;
    }

    public CertificateBuilder policyNumber(String value) {
        this.policyNumber = value;
        return this;
    }

    /** Boolean normally; any other object (e.g. null or "yes") to test validation. */
    public CertificateBuilder additionalInsured(Object value) {
        this.additionalInsured = value;
        return this;
    }

    public static String daysFromToday(int days) {
        return LocalDate.now().plusDays(days).toString();
    }

    public Map<String, Object> build() {
        Map<String, Object> body = new LinkedHashMap<>();
        if (insurer != null) {
            body.put("insurer", insurer);
        }
        if (policyNumber != null) {
            body.put("policyNumber", policyNumber);
        }
        if (additionalInsured != null) {
            body.put("additionalInsured", additionalInsured);
        }
        body.put("coverages", new ArrayList<>(coverages));
        return body;
    }
}
