package com.aurgho.tests.ui.broker;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;

import java.util.Map;

import org.testng.annotations.Test;

import com.aurgho.framework.pages.broker.BrokerHomePage;
import com.aurgho.framework.pages.broker.RetrieveQuotationPage;

/**
 * Defects found in the Guru99 broker portal while automating it (see DEFECTS.md).
 *
 * These tests describe the CORRECT behaviour, so they fail today. They are in the "known-defect"
 * group, which the regular suites exclude; run them on their own with testng-known-defects.xml
 * to check whether a defect has been fixed.
 */
public class BrokerKnownDefectsTest extends BrokerTestBase {

    @Test(groups = "known-defect",
          description = "DEF-01 - Breakdown cover chosen on the quote should be saved (it comes back empty)")
    public void breakdownCoverIsSaved() {
        String id = registerAndLogin().openRequestQuotation()
                .fill("European", false, 0, "GJ01DF0001", 10000, 10000, "Locked Garage")
                .saveAndGetQuotationId();

        Map<String, String> saved = RetrieveQuotationPage.fromHome(driver()).retrieve(id);

        assertEquals(saved.get("Breakdowncover"), "European");
    }

    @Test(groups = "known-defect",
          description = "DEF-02 - Choosing 'No cover' should still give a premium (it shows £NaN)")
    public void noBreakdownCoverStillGivesAPremium() {
        String premium = registerAndLogin().openRequestQuotation()
                .fill("No cover", false, 0, "GJ01DF0002", 10000, 10000, "Locked Garage")
                .calculatePremium()
                .premiumAmount();

        assertFalse(premium.equals("NaN"), "Premium should be a number, got " + premium);
    }

    @Test(groups = "known-defect",
          description = "DEF-03 - Profile tab should show the registered customer's details (it is empty)")
    public void profileShowsCustomerDetails() {
        BrokerHomePage home = registerAndLogin();

        assertEquals(home.profileValue("showfirstname"), user.firstName());
        assertEquals(home.profileValue("showsurname"), user.surname());
    }
}
