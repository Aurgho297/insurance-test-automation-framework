package com.aurgho.framework.pages.vehicle;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

/** Step 4 - Select Price Option: the premium table for the Silver, Gold, Platinum and Ultimate plans. */
public class PriceOptionPage extends QuoteFormPage {

    public static final String STEP_ID = "selectpriceoption";
    public static final List<String> PLANS = List.of("Silver", "Gold", "Platinum", "Ultimate");

    private final VehicleProduct product;

    public PriceOptionPage(WebDriver driver, VehicleProduct product) {
        super(driver);
        this.product = product;
    }

    /** Prices are calculated on the server and appear a moment after the step opens. */
    void waitForPrices() {
        By silver = By.id("selectsilver_price");
        wait.until(d -> {
            List<WebElement> els = d.findElements(silver);
            return !els.isEmpty() && els.get(0).getText().matches(".*\\d.*");
        });
    }

    /** Yearly premium of a plan in dollars, e.g. Gold -> 312.00 */
    public BigDecimal premium(String plan) {
        String text = getText(By.id("select" + plan.toLowerCase() + "_price"));
        return new BigDecimal(text.replace(",", ""));
    }

    public Map<String, BigDecimal> allPremiums() {
        Map<String, BigDecimal> m = new LinkedHashMap<>();
        PLANS.forEach(p -> m.put(p, premium(p)));
        return m;
    }

    /** A feature row of the plan table, e.g. ("Claims Discount (%)", "Gold") -> "2". */
    public String planFeature(String rowName, String plan) {
        return getText(By.xpath("//table[@id='priceTable']//tr[td[1][normalize-space()='" + rowName
                + "']]/td[@data-label='" + plan + "']"));
    }

    public PriceOptionPage selectPlan(String plan) {
        clickStyledOption("select" + plan.toLowerCase());
        return this;
    }

    public SendQuotePage next() {
        clickAndWaitFor("nextsendquote", "email");
        return new SendQuotePage(driver);
    }

    public VehicleProduct product() {
        return product;
    }
}
