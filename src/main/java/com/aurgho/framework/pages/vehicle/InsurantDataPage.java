package com.aurgho.framework.pages.vehicle;

import org.openqa.selenium.WebDriver;

/** Step 2 - Enter Insurant Data: the person being insured. */
public class InsurantDataPage extends QuoteFormPage {

    public static final String STEP_ID = "enterinsurantdata";

    private final VehicleProduct product;

    public InsurantDataPage(WebDriver driver, VehicleProduct product) {
        super(driver);
        this.product = product;
    }

    /** Fills all required insurant fields with a valid, realistic person. */
    public InsurantDataPage fillWithValidInsurant() {
        typeById("firstname", "Aurgho");
        typeById("lastname", "Tester");
        enterAndValidate("birthdate", "01/15/1990");
        clickStyledOption("gendermale");
        typeById("streetaddress", "221 Test Street");
        selectByText("country", "India");
        enterAndValidate("zipcode", "380001");
        typeById("city", "Ahmedabad");
        selectByText("occupation", "Employee");
        clickStyledOption("speeding"); // at least one hobby is required
        return this;
    }

    public InsurantDataPage setZipCode(String zip) {
        enterAndValidate("zipcode", zip);
        return this;
    }

    public InsurantDataPage setDateOfBirth(String mmddyyyy) {
        enterAndValidate("birthdate", mmddyyyy);
        return this;
    }

    public int remainingRequiredFields() {
        return remainingRequiredFields(STEP_ID);
    }

    public ProductDataPage next() {
        clickAndWaitFor("nextenterproductdata", "startdate");
        return new ProductDataPage(driver, product);
    }
}
