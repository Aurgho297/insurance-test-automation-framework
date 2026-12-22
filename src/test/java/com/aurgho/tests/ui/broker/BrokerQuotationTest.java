package com.aurgho.tests.ui.broker;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

import java.util.Map;

import org.testng.annotations.Test;

import com.aurgho.framework.pages.broker.RequestQuotationPage;
import com.aurgho.framework.pages.broker.RetrieveQuotationPage;
import com.aurgho.tests.data.TestDataProviders;

/** Motor insurance quotations on the broker portal: premium calculation, save and retrieve. */
public class BrokerQuotationTest extends BrokerTestBase {

    /**
     * Expected premiums in Excel are worked out from the business rule, not copied from the app:
     * value x breakdown % (+30 for windscreen repair), then 30% off with no incidents.
     */
    @Test(description = "BR05 - Premium calculation follows the pricing rule (data-driven from Excel)",
          dataProvider = "brokerPremiums", dataProviderClass = TestDataProviders.class)
    public void premiumCalculation(String value, String breakdown, String windscreen, String incidents,
                                   String expectedPremium, String expectedDiscount) {
        RequestQuotationPage quote = registerAndLogin().openRequestQuotation()
                .fill(breakdown, windscreen.equalsIgnoreCase("Y"), Integer.parseInt(incidents),
                        "GJ01AB1234", 12000, Integer.parseInt(value), "Locked Garage")
                .calculatePremium();

        assertEquals(quote.premiumAmount(), expectedPremium, "Premium for " + quote.calculatedPremiumText());
        assertTrue(quote.calculatedPremiumText().startsWith(expectedDiscount),
                "Expected '" + expectedDiscount + "' in: " + quote.calculatedPremiumText());
    }

    @Test(description = "BR06 - A saved quotation gets an id and can be retrieved with the same vehicle details")
    public void saveAndRetrieveQuotation() {
        String quotationId = registerAndLogin().openRequestQuotation()
                .fill("European", true, 1, "GJ05XY9876", 15000, 22000, "Locked Garage")
                .saveAndGetQuotationId();
        assertTrue(quotationId.matches("\\d+"), "Quotation id should be a number: " + quotationId);

        Map<String, String> saved = RetrieveQuotationPage.fromHome(driver()).retrieve(quotationId);

        assertEquals(saved.get("Registration"), "GJ05XY9876");
        assertEquals(saved.get("Annual mileage"), "15000");
        assertEquals(saved.get("Estimated value"), "22000");
        assertEquals(saved.get("Parking Location"), "Garage");
        assertEquals(saved.get("Windscreenrepair"), "Yes");
        assertEquals(saved.get("incidents"), "1");
    }
}
