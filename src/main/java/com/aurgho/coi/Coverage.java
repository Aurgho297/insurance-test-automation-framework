package com.aurgho.coi;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

/** One line of coverage on a certificate, e.g. General Liability $1M per occurrence / $2M aggregate. */
public record Coverage(
        CoverageType type,
        long perOccurrenceLimit,
        long aggregateLimit,
        LocalDate effectiveDate,
        LocalDate expiryDate) {

    public Map<String, Object> toJson() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("type", type.name());
        m.put("perOccurrenceLimit", perOccurrenceLimit);
        m.put("aggregateLimit", aggregateLimit);
        m.put("effectiveDate", effectiveDate.toString());
        m.put("expiryDate", expiryDate.toString());
        return m;
    }
}
