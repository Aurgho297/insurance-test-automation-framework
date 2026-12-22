package com.aurgho.tests.ui.vehicle;

import java.util.Map;

import org.openqa.selenium.WebDriver;

import com.aurgho.framework.pages.vehicle.PriceOptionPage;
import com.aurgho.framework.pages.vehicle.VehicleInsuranceHomePage;
import com.aurgho.framework.pages.vehicle.VehicleProduct;

/** Reusable multi-page steps, so each test only spells out what it is checking. */
public final class VehicleQuoteSteps {

    /** A valid automobile, used by tests that are not about the vehicle itself. */
    public static final Map<String, String> STANDARD_CAR = Map.of(
            "make", "BMW",
            "engineperformance", "150",
            "dateofmanufacture", "06/15/2020",
            "numberofseats", "5",
            "fuel", "Petrol",
            "listprice", "30000",
            "licenseplatenumber", "GJ01AB123",
            "annualmileage", "12000");

    private VehicleQuoteSteps() {
    }

    /** Vehicle -> insurant -> product data, ending on the premium table. */
    public static PriceOptionPage reachPriceOptions(WebDriver driver, VehicleProduct product, Map<String, String> vehicle,
                                                    String meritRating, String damageInsurance) {
        return new VehicleInsuranceHomePage(driver).open()
                .startQuote(product)
                .fill(vehicle)
                .next()
                .fillWithValidInsurant()
                .next()
                .fill(meritRating, damageInsurance)
                .next();
    }
}
