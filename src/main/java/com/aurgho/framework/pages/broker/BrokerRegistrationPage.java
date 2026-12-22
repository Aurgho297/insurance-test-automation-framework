package com.aurgho.framework.pages.broker;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.Select;

import com.aurgho.framework.base.BasePage;
import com.aurgho.framework.utils.ConfigReader;

/** Guru99 Insurance Broker System - customer registration (register.php). */
public class BrokerRegistrationPage extends BasePage {

    private final By createButton = By.cssSelector("input[name='submit'][value='Create']");

    public BrokerRegistrationPage(WebDriver driver) {
        super(driver);
    }

    public BrokerRegistrationPage open() {
        driver.get(ConfigReader.get("brokerAppUrl") + "/register.php");
        waitForVisible(By.id("user_firstname"));
        return this;
    }

    public BrokerLoginPage register(BrokerUser u) {
        select("user_title", u.title());
        type(By.id("user_firstname"), u.firstName());
        type(By.id("user_surname"), u.surname());
        type(By.id("user_phone"), u.phone());
        select("user_dateofbirth_1i", u.birthYear());
        select("user_dateofbirth_2i", u.birthMonth());
        select("user_dateofbirth_3i", u.birthDay());
        click(By.id(u.fullLicence() ? "licencetype_t" : "licencetype_f"));
        select("user_licenceperiod", u.licencePeriodYears());
        select("user_occupation_id", u.occupation());
        type(By.id("user_address_attributes_street"), u.street());
        type(By.id("user_address_attributes_city"), u.city());
        type(By.id("user_address_attributes_county"), u.county());
        type(By.id("user_address_attributes_postcode"), u.postcode());
        type(By.id("user_user_detail_attributes_email"), u.email());
        type(By.id("user_user_detail_attributes_password"), u.password());
        type(By.id("user_user_detail_attributes_password_confirmation"), u.password());
        scrollAndClick(createButton);
        return new BrokerLoginPage(driver);
    }

    private void select(String id, String visibleText) {
        new Select(waitForVisible(By.id(id))).selectByVisibleText(visibleText);
    }
}
