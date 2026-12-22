package com.aurgho.coi;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Checks a certificate against a requirement profile - the same kind of rules a COI
 * verification product applies before a vendor is allowed on site.
 *
 * Deficiency codes (any one makes the vendor NON_COMPLIANT):
 *   MISSING_COVERAGE             a required coverage line is not on the certificate
 *   PER_OCCURRENCE_BELOW_MINIMUM per-occurrence limit is lower than required
 *   AGGREGATE_BELOW_MINIMUM      aggregate limit is lower than required
 *   COVERAGE_EXPIRED             expiry date is before today
 *   COVERAGE_NOT_YET_EFFECTIVE   effective date is after today
 *   ADDITIONAL_INSURED_MISSING   the hiring company is not named as additional insured
 *
 * Warning codes (do not change the status):
 *   EXPIRING_SOON                a required coverage expires within the profile's window (30 days)
 */
public final class ComplianceEngine {

    public enum Status { COMPLIANT, NON_COMPLIANT, NO_CERTIFICATE }

    private ComplianceEngine() {
    }

    public static Map<String, Object> evaluate(Vendor vendor, Certificate cert, LocalDate today) {
        RequirementProfile profile = vendor.profile();
        List<Map<String, Object>> deficiencies = new ArrayList<>();
        List<Map<String, Object>> warnings = new ArrayList<>();
        Status status;

        if (cert == null) {
            status = Status.NO_CERTIFICATE;
        } else {
            profile.requirements().forEach((type, req) -> {
                Coverage c = cert.coverageOf(type);
                if (c == null) {
                    deficiencies.add(issue("MISSING_COVERAGE", type, type + " coverage is required"));
                    return;
                }
                if (c.perOccurrenceLimit() < req.minPerOccurrence()) {
                    deficiencies.add(issue("PER_OCCURRENCE_BELOW_MINIMUM", type,
                            type + " per-occurrence limit " + c.perOccurrenceLimit()
                                    + " is below the required " + req.minPerOccurrence()));
                }
                if (c.aggregateLimit() < req.minAggregate()) {
                    deficiencies.add(issue("AGGREGATE_BELOW_MINIMUM", type,
                            type + " aggregate limit " + c.aggregateLimit()
                                    + " is below the required " + req.minAggregate()));
                }
                if (c.expiryDate().isBefore(today)) {
                    deficiencies.add(issue("COVERAGE_EXPIRED", type, type + " expired on " + c.expiryDate()));
                } else if (ChronoUnit.DAYS.between(today, c.expiryDate()) <= profile.expiringSoonDays()) {
                    warnings.add(issue("EXPIRING_SOON", type, type + " expires on " + c.expiryDate()));
                }
                if (c.effectiveDate().isAfter(today)) {
                    deficiencies.add(issue("COVERAGE_NOT_YET_EFFECTIVE", type,
                            type + " is not effective until " + c.effectiveDate()));
                }
            });
            if (profile.additionalInsuredRequired() && !cert.additionalInsured()) {
                deficiencies.add(issue("ADDITIONAL_INSURED_MISSING", null,
                        "The certificate holder must be named as additional insured"));
            }
            status = deficiencies.isEmpty() ? Status.COMPLIANT : Status.NON_COMPLIANT;
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("vendorId", vendor.id());
        result.put("vendorName", vendor.name());
        result.put("requirementProfile", profile.name());
        result.put("certificateId", cert == null ? null : cert.id());
        result.put("status", status.name());
        result.put("deficiencies", deficiencies);
        result.put("warnings", warnings);
        result.put("evaluatedOn", today.toString());
        return result;
    }

    private static Map<String, Object> issue(String code, CoverageType type, String message) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("code", code);
        m.put("coverage", type == null ? null : type.name());
        m.put("message", message);
        return m;
    }
}
