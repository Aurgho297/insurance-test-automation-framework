package com.aurgho.framework.pages.vehicle;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** Step 5 - Send Quote: contact details, then the quote is e-mailed. */
public class SendQuotePage extends QuoteFormPage {

    public static final String STEP_ID = "sendquote";

    private final By confirmation = By.cssSelector(".sweet-alert.visible h2, .sweet-alert.showSweetAlert h2");

    public SendQuotePage(WebDriver driver) {
        super(driver);
    }

    /** Fills the contact form with demo values. The password is a dummy for this public practice app. */
    public SendQuotePage fillContactDetails(String email) {
        typeById("email", email);
        typeById("phone", "9876543210");
        typeById("username", "qatester" + (System.currentTimeMillis() % 100000));
        typeById("password", "Demo1234");
        typeById("confirmpassword", "Demo1234");
        typeById("Comments", "Automated test quote, please ignore.");
        return this;
    }

    public int remainingRequiredFields() {
        return remainingRequiredFields(STEP_ID);
    }

    public SendQuotePage send() {
        click(By.id("sendemail"));
        return this;
    }

    /** "Sending e-mail success!" */
    public String confirmationMessage() {
        return getText(confirmation);
    }
}
