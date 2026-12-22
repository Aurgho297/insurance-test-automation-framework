package com.aurgho.coi;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

/** A vendor (contractor) whose insurance must be verified before they can work. */
public record Vendor(String id, String name, RequirementProfile profile, LocalDate createdOn) {

    public Map<String, Object> toJson() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", id);
        m.put("name", name);
        m.put("requirementProfile", profile.name());
        m.put("createdOn", createdOn.toString());
        return m;
    }
}
