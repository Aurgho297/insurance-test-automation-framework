package com.aurgho.coi;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The insurance a vendor must carry before they may work on site, e.g.
 * "General Liability of at least $1,000,000 per occurrence and $2,000,000 aggregate".
 *
 * Two built-in profiles: STANDARD (most contractors) and HIGH_RISK (e.g. roofing, demolition),
 * which needs higher limits plus an Umbrella policy.
 */
public record RequirementProfile(
        String name,
        String description,
        Map<CoverageType, Requirement> requirements,
        boolean additionalInsuredRequired,
        int expiringSoonDays) {

    /** Minimum limits for one coverage type. */
    public record Requirement(long minPerOccurrence, long minAggregate) {
    }

    public static final RequirementProfile STANDARD = new RequirementProfile(
            "STANDARD",
            "Default requirements for most contractors",
            orderedMap(
                    CoverageType.GENERAL_LIABILITY, new Requirement(1_000_000, 2_000_000),
                    CoverageType.AUTO_LIABILITY, new Requirement(1_000_000, 1_000_000),
                    CoverageType.WORKERS_COMPENSATION, new Requirement(500_000, 500_000)),
            true,
            30);

    public static final RequirementProfile HIGH_RISK = new RequirementProfile(
            "HIGH_RISK",
            "Higher limits and an Umbrella policy for high-risk trades (roofing, demolition, electrical)",
            orderedMap(
                    CoverageType.GENERAL_LIABILITY, new Requirement(2_000_000, 4_000_000),
                    CoverageType.AUTO_LIABILITY, new Requirement(1_000_000, 1_000_000),
                    CoverageType.WORKERS_COMPENSATION, new Requirement(1_000_000, 1_000_000),
                    CoverageType.UMBRELLA, new Requirement(5_000_000, 5_000_000)),
            true,
            30);

    public static final List<RequirementProfile> ALL = List.of(STANDARD, HIGH_RISK);

    public static RequirementProfile byName(Object name) {
        if (name == null) {
            return null;
        }
        return ALL.stream().filter(p -> p.name.equalsIgnoreCase(name.toString().trim())).findFirst().orElse(null);
    }

    public Map<String, Object> toJson() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("name", name);
        m.put("description", description);
        List<Map<String, Object>> reqs = new ArrayList<>();
        requirements.forEach((type, r) -> {
            Map<String, Object> rm = new LinkedHashMap<>();
            rm.put("type", type.name());
            rm.put("minPerOccurrence", r.minPerOccurrence());
            rm.put("minAggregate", r.minAggregate());
            reqs.add(rm);
        });
        m.put("requiredCoverages", reqs);
        m.put("additionalInsuredRequired", additionalInsuredRequired);
        m.put("expiringSoonDays", expiringSoonDays);
        return m;
    }

    private static Map<CoverageType, Requirement> orderedMap(Object... pairs) {
        Map<CoverageType, Requirement> m = new LinkedHashMap<>();
        for (int i = 0; i < pairs.length; i += 2) {
            m.put((CoverageType) pairs[i], (Requirement) pairs[i + 1]);
        }
        return m;
    }
}
