package com.aurgho.coi;

/** Lines of coverage that can appear on a Certificate of Insurance (COI). */
public enum CoverageType {
    GENERAL_LIABILITY,
    AUTO_LIABILITY,
    WORKERS_COMPENSATION,
    UMBRELLA;

    /** Returns the matching type, or null if the text is not a known coverage type. */
    public static CoverageType fromText(Object text) {
        if (text == null) {
            return null;
        }
        for (CoverageType t : values()) {
            if (t.name().equalsIgnoreCase(text.toString().trim())) {
                return t;
            }
        }
        return null;
    }
}
