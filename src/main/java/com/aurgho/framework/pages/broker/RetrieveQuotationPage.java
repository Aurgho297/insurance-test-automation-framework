package com.aurgho.framework.pages.broker;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import com.aurgho.framework.base.BasePage;
import com.aurgho.framework.utils.ConfigReader;

/** "Retrieve Quotation" tab and its result page (retrieve_quotation.php). */
public class RetrieveQuotationPage extends BasePage {

    private final By idBox = By.cssSelector("#tabs-3 input[name='id']");
    private final By retrieveButton = By.id("getquote");
    private final By resultRows = By.cssSelector("table tr");

    public RetrieveQuotationPage(WebDriver driver) {
        super(driver);
    }

    /** Opens the signed-in area, goes to the Retrieve tab and looks up a quotation. */
    public static RetrieveQuotationPage fromHome(WebDriver driver) {
        driver.get(ConfigReader.get("brokerAppUrl") + "/header.php");
        return new BrokerHomePage(driver).openRetrieveQuotation();
    }

    /** Returns the saved quotation as field name -> value, e.g. "Registration" -> "GJ01AB1234". */
    public Map<String, String> retrieve(String quotationId) {
        type(idBox, quotationId);
        click(retrieveButton);
        waitForVisible(By.xpath("//td[normalize-space()='Insurance Name']"));
        Map<String, String> values = new LinkedHashMap<>();
        for (WebElement row : driver.findElements(resultRows)) {
            List<WebElement> cells = row.findElements(By.tagName("td"));
            if (cells.size() == 2) {
                values.put(cells.get(0).getText().trim(), cells.get(1).getText().trim());
            }
        }
        values.remove("Insurance Name"); // header row
        return values;
    }
}
