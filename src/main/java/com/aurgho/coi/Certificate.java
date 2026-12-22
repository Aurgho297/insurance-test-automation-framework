package com.aurgho.coi;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** A Certificate of Insurance uploaded for a vendor (contractor / subcontractor). */
public record Certificate(
        String id,
        String vendorId,
        String insurer,
        String policyNumber,
        boolean additionalInsured,
        List<Coverage> coverages,
        LocalDate uploadedOn) {

    public Coverage coverageOf(CoverageType type) {
        return coverages.stream().filter(c -> c.type() == type).findFirst().orElse(null);
    }

    public Map<String, Object> toJson() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", id);
        m.put("vendorId", vendorId);
        m.put("insurer", insurer);
        m.put("policyNumber", policyNumber);
        m.put("additionalInsured", additionalInsured);
        m.put("coverages", coverages.stream().map(Coverage::toJson).collect(Collectors.toList()));
        m.put("uploadedOn", uploadedOn.toString());
        return m;
    }
}
