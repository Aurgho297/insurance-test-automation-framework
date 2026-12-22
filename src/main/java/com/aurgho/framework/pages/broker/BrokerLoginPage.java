package com.aurgho.framework.pages.broker;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import com.aurgho.framework.base.BasePage;
import com.aurgho.framework.utils.ConfigReader;

/** Guru99 Insurance Broker System - login (index.php). */
public class BrokerLoginPage extends BasePage {

    private final By email = By.id("email");
    private final By password = By.id("password");
    private final By loginButton = By.cssSelector("input[name='submit'][value='Log in']");

    public BrokerLoginPage(WebDriver driver) {
        super(driver);
    }

    public BrokerLoginPage open() {
        driver.get(ConfigReader.get("brokerAppUrl") + "/index.php");
        return this;
    }

    public boolean isLoginFormDisplayed() {
        return isDisplayed(email) && isDisplayed(password) && isDisplayed(loginButton);
    }

    public BrokerHomePage login(String userEmail, String userPassword) {
        type(email, userEmail);
        type(password, userPassword);
        click(loginButton);
        return new BrokerHomePage(driver);
    }

    /** Attempts a login and stays on the login page (for negative tests). */
    public BrokerLoginPage loginExpectingFailure(String userEmail, String userPassword) {
        type(email, userEmail);
        type(password, userPassword);
        click(loginButton);
        return this;
    }
}
