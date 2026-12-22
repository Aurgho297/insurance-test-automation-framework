package com.aurgho.framework.pages.vehicle;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;

import com.aurgho.framework.base.BasePage;

/**
 * Shared behaviour of the five steps of the Tricentis quote wizard.
 * Every field has a stable id; validation is shown with an "invalid" class and a hidden error span.
 */
public abstract class QuoteFormPage extends BasePage {

    protected QuoteFormPage(WebDriver driver) {
        super(driver);
    }

    /** True if the field exists and is shown for the current product (fields differ per product). */
    protected boolean isPresent(String id) {
        return !driver.findElements(By.id(id)).isEmpty() && driver.findElement(By.id(id)).isDisplayed();
    }

    protected void typeById(String id, String value) {
        type(By.id(id), value);
    }

    protected void selectByText(String id, String visibleText) {
        WebElement select = waitForVisible(By.id(id));
        new Select(select).selectByVisibleText(visibleText);
    }

    /**
     * Radio buttons and checkboxes are hidden inputs styled through their parent label,
     * so the label is what a user (and Selenium) can click.
     */
    protected void clickStyledOption(String inputId) {
        click(By.xpath("//input[@id='" + inputId + "']/parent::label"));
    }

    protected boolean isChecked(String inputId) {
        return driver.findElement(By.id(inputId)).isSelected();
    }

    /** The red number next to a step name: how many required fields are still empty or invalid. */
    public int remainingRequiredFields(String stepLinkId) {
        String text = driver.findElement(By.cssSelector("#" + stepLinkId + " .counter")).getText().trim();
        return text.isEmpty() ? 0 : Integer.parseInt(text);
    }

    /** Leaves the field (so validation runs) by pressing TAB. */
    protected void blur(String id) {
        driver.findElement(By.id(id)).sendKeys(org.openqa.selenium.Keys.TAB);
    }

    public boolean isFieldInvalid(String id) {
        WebElement field = driver.findElement(By.xpath("//*[@id='" + id + "']/ancestor::div[contains(@class,'idealforms-field')]"));
        return String.valueOf(field.getDomAttribute("class")).contains("invalid");
    }

    /** The validation message of a field. It is hidden until hover, so read it from the DOM. */
    public String fieldError(String id) {
        WebElement error = driver.findElement(By.xpath(
                "//*[@id='" + id + "']/ancestor::div[contains(@class,'idealforms-field')]//span[contains(@class,'error')]"));
        return String.valueOf(error.getDomProperty("textContent")).trim();
    }

    /** Sets a text field and leaves it, so the page validates the value. */
    public void enterAndValidate(String id, String value) {
        typeById(id, value);
        blur(id);
    }

    protected void clickAndWaitFor(String buttonId, String nextFieldId) {
        click(By.id(buttonId));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id(nextFieldId)));
    }
}
