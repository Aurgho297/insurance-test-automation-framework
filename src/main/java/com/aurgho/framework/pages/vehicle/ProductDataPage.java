package com.aurgho.framework.pages.vehicle;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** Step 3 - Enter Product Data: policy start, sum insured, merit rating, coverage and extras. */
public class ProductDataPage extends QuoteFormPage {

    public static final String STEP_ID = "enterproductdata";
    private static final DateTimeFormatter US_DATE = DateTimeFormatter.ofPattern("MM/dd/yyyy");

    private final VehicleProduct product;

    public ProductDataPage(WebDriver driver, VehicleProduct product) {
        super(driver);
        this.product = product;
    }

    /** Valid defaults: starts in 2 months, 3M sum insured, Bonus 1, no damage cover, Euro Protection. */
    public ProductDataPage fillWithDefaults() {
        return fill("Bonus 1", "No Coverage");
    }

    /**
     * Fills the step. Merit rating (claims history) and courtesy car exist for automobiles only;
     * they are ignored for other products.
     */
    public ProductDataPage fill(String meritRating, String damageInsurance) {
        setStartDate(LocalDate.now().plusMonths(2));
        selectByText("insurancesum", "3.000.000,00");
        if (product.hasMeritRatingAndCourtesyCar()) {
            selectByText("meritrating", meritRating);
            selectByText("courtesycar", "No");
        }
        selectByText("damageinsurance", damageInsurance);
        if (!isChecked("EuroProtection")) {
            clickStyledOption("EuroProtection");
        }
        return this;
    }

    public ProductDataPage setStartDate(LocalDate date) {
        enterAndValidate("startdate", date.format(US_DATE));
        return this;
    }

    public int remainingRequiredFields() {
        return remainingRequiredFields(STEP_ID);
    }

    public PriceOptionPage next() {
        // Clear any premiums from an earlier visit, so we wait for the NEW calculation, not stale values
        ((org.openqa.selenium.JavascriptExecutor) driver).executeScript(
                "document.querySelectorAll('[id$=\"_price\"]').forEach(function(e){ e.textContent = ''; });");
        click(By.id("nextselectpriceoption"));
        PriceOptionPage page = new PriceOptionPage(driver, product);
        page.waitForPrices();
        return page;
    }

    /** Re-opens this step from any later step (by clicking its name in the wizard header). */
    public static ProductDataPage reopen(WebDriver driver, VehicleProduct product) {
        driver.findElement(By.id(STEP_ID)).click();
        ProductDataPage page = new ProductDataPage(driver, product);
        page.waitForVisible(By.id("startdate"));
        return page;
    }
}
