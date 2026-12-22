package com.aurgho.framework.pages.vehicle;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import com.aurgho.framework.base.BasePage;
import com.aurgho.framework.utils.ConfigReader;

/** Landing page of the Tricentis Vehicle Insurance app: https://sampleapp.tricentis.com/101/ */
public class VehicleInsuranceHomePage extends BasePage {

    public VehicleInsuranceHomePage(WebDriver driver) {
        super(driver);
    }

    public VehicleInsuranceHomePage open() {
        driver.get(ConfigReader.get("vehicleAppUrl") + "/index.php");
        return this;
    }

    /** Picks a product in the top menu; the app remembers it and opens the quote wizard. */
    public VehicleDataPage startQuote(VehicleProduct product) {
        click(By.id(product.navLinkId()));
        VehicleDataPage page = new VehicleDataPage(driver, product);
        page.waitUntilLoaded();
        return page;
    }

    public boolean isProductOffered(VehicleProduct product) {
        return isDisplayed(By.id(product.navLinkId()));
    }
}
