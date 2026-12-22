package com.aurgho.framework.pages.broker;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;

import com.aurgho.framework.base.BasePage;

/**
 * "Request Quotation" tab: motor insurance quote for the signed-in customer.
 *
 * The premium is calculated in the browser:
 *   premium = estimated value x breakdown cover %  (+ 30 if windscreen repair)
 *   then 30% discount when the customer has 0 incidents.
 */
public class RequestQuotationPage extends BasePage {

    private final By breakdownCover = By.id("quotation_breakdowncover");
    private final By windscreenYes = By.id("quotation_windscreenrepair_t");
    private final By windscreenNo = By.id("quotation_windscreenrepair_f");
    private final By incidents = By.id("quotation_incidents");
    private final By registration = By.id("quotation_vehicle_attributes_registration");
    private final By mileage = By.id("quotation_vehicle_attributes_mileage");
    private final By estimatedValue = By.id("quotation_vehicle_attributes_value");
    private final By parkingLocation = By.id("quotation_vehicle_attributes_parkinglocation");
    private final By calculateButton = By.cssSelector("#tabs-2 input[value='Calculate Premium']");
    private final By calculatedPremium = By.id("calculatedpremium");
    private final By saveButton = By.cssSelector("#tabs-2 input[type='submit'][value='Save Quotation']");
    private final By savedMessage = By.tagName("body");

    public RequestQuotationPage(WebDriver driver) {
        super(driver);
        waitForVisible(estimatedValue);
    }

    /**
     * @param breakdown   "No cover", "Roadside", "At home" or "European"
     * @param parking     e.g. "Locked Garage", "Driveway/Carport", "Street/Road"
     */
    public RequestQuotationPage fill(String breakdown, boolean windscreenRepair, int incidentCount,
                                     String vehicleRegistration, int annualMileage, int vehicleValue, String parking) {
        new Select(waitForVisible(breakdownCover)).selectByVisibleText(breakdown);
        click(windscreenRepair ? windscreenYes : windscreenNo);
        type(incidents, String.valueOf(incidentCount));
        type(registration, vehicleRegistration);
        type(mileage, String.valueOf(annualMileage));
        type(estimatedValue, String.valueOf(vehicleValue));
        new Select(waitForVisible(parkingLocation)).selectByVisibleText(parking);
        return this;
    }

    public RequestQuotationPage calculatePremium() {
        click(calculateButton);
        wait.until(ExpectedConditions.textMatches(calculatedPremium, Pattern.compile(".*Premium.*", Pattern.DOTALL)));
        return this;
    }

    /** Full text, e.g. "Your Discount is: 30% Premium: £161" */
    public String calculatedPremiumText() {
        return getText(calculatedPremium).replaceAll("\\s+", " ");
    }

    /** The premium amount as text after the £ sign, e.g. "161" (can be "NaN" - see known defects). */
    public String premiumAmount() {
        Matcher m = Pattern.compile("Premium: £(\\S+)").matcher(calculatedPremiumText());
        return m.find() ? m.group(1) : "";
    }

    /** Saves the quotation and returns its identification number. */
    public String saveAndGetQuotationId() {
        scrollAndClick(saveButton);
        wait.until(ExpectedConditions.textMatches(savedMessage, Pattern.compile(".*identification number.*", Pattern.DOTALL)));
        Matcher m = Pattern.compile("identification number is\\s*:\\s*(\\d+)").matcher(driver.findElement(savedMessage).getText());
        if (!m.find()) {
            throw new IllegalStateException("No quotation id on page: " + driver.findElement(savedMessage).getText());
        }
        return m.group(1);
    }
}
