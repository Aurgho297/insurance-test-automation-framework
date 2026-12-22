package com.aurgho.framework.pages.broker;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import com.aurgho.framework.base.BasePage;

/** Guru99 Insurance Broker System - signed-in area (header.php) with its five tabs. */
public class BrokerHomePage extends BasePage {

    private final By signedInEmail = By.cssSelector("div.content > h4");
    private final By logoutButton = By.cssSelector("input[type='submit'][value='Log out']");
    private final By requestQuotationTab = By.id("ui-id-2");
    private final By retrieveQuotationTab = By.id("ui-id-3");
    private final By profileTab = By.id("ui-id-4");

    public BrokerHomePage(WebDriver driver) {
        super(driver);
    }

    public String signedInEmail() {
        return getText(signedInEmail);
    }

    public boolean isSignedIn() {
        return isDisplayed(signedInEmail) && isDisplayed(logoutButton);
    }

    public RequestQuotationPage openRequestQuotation() {
        click(requestQuotationTab);
        return new RequestQuotationPage(driver);
    }

    public RetrieveQuotationPage openRetrieveQuotation() {
        click(retrieveQuotationTab);
        return new RetrieveQuotationPage(driver);
    }

    /** Text shown for a field on the Profile tab, e.g. "showfirstname". */
    public String profileValue(String elementId) {
        click(profileTab);
        waitForVisible(By.id("tabs-4"));
        return String.valueOf(driver.findElement(By.id(elementId)).getDomProperty("textContent")).trim();
    }

    public BrokerLoginPage logout() {
        click(logoutButton);
        return new BrokerLoginPage(driver);
    }
}
