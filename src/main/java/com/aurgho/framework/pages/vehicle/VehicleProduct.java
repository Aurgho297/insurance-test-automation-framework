package com.aurgho.framework.pages.vehicle;

/** The four insurance products offered by the Tricentis Vehicle Insurance app. */
public enum VehicleProduct {
    AUTOMOBILE, TRUCK, MOTORCYCLE, CAMPER;

    /** Id of the product's link in the top navigation, e.g. "nav_automobile". */
    public String navLinkId() {
        return "nav_" + name().toLowerCase();
    }

    /** Merit rating and courtesy car exist on the Product Data step for automobiles only. */
    public boolean hasMeritRatingAndCourtesyCar() {
        return this == AUTOMOBILE;
    }

    public static VehicleProduct fromText(String text) {
        return valueOf(text.trim().toUpperCase());
    }
}
