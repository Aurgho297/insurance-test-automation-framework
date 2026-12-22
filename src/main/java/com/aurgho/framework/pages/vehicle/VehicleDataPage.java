package com.aurgho.framework.pages.vehicle;

import java.util.Map;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Step 1 - Enter Vehicle Data. The fields differ by product:
 * trucks and campers add payload / total weight, motorcycles add model / cylinder capacity,
 * campers add right-hand drive.
 */
public class VehicleDataPage extends QuoteFormPage {

    public static final String STEP_ID = "entervehicledata";

    private final VehicleProduct product;

    public VehicleDataPage(WebDriver driver, VehicleProduct product) {
        super(driver);
        this.product = product;
    }

    void waitUntilLoaded() {
        waitForVisible(By.id("make"));
    }

    public VehicleProduct product() {
        return product;
    }

    /**
     * Fills every field present in the data whose element is shown for this product.
     * Keys are the field ids used by the app (make, engineperformance, listprice, ...).
     * Blank values are skipped.
     */
    public VehicleDataPage fill(Map<String, String> data) {
        setIfGiven(data, "make", true);
        setIfGiven(data, "model", true);
        setIfGiven(data, "cylindercapacity", false);
        setIfGiven(data, "engineperformance", false);
        setIfGiven(data, "dateofmanufacture", false);
        String seats = data.get("numberofseats");
        if (seats != null && !seats.isBlank()) {
            selectByText(product == VehicleProduct.MOTORCYCLE ? "numberofseatsmotorcycle" : "numberofseats", seats);
        }
        String rightHandDrive = data.get("righthanddrive");
        if (rightHandDrive != null && !rightHandDrive.isBlank() && isPresent("righthanddriveyes")) {
            clickStyledOption(rightHandDrive.equalsIgnoreCase("yes") ? "righthanddriveyes" : "righthanddriveno");
        }
        setIfGiven(data, "fuel", true);
        setIfGiven(data, "payload", false);
        setIfGiven(data, "totalweight", false);
        setIfGiven(data, "listprice", false);
        setIfGiven(data, "licenseplatenumber", false);
        setIfGiven(data, "annualmileage", false);
        return this;
    }

    private void setIfGiven(Map<String, String> data, String id, boolean isDropdown) {
        String value = data.get(id);
        if (value == null || value.isBlank() || !isPresent(id)) {
            return;
        }
        if (isDropdown) {
            selectByText(id, value);
        } else {
            enterAndValidate(id, value);
        }
    }

    public int remainingRequiredFields() {
        return remainingRequiredFields(STEP_ID);
    }

    public boolean isShown(String fieldId) {
        return isPresent(fieldId);
    }

    public InsurantDataPage next() {
        clickAndWaitFor("nextenterinsurantdata", "firstname");
        return new InsurantDataPage(driver, product);
    }
}
