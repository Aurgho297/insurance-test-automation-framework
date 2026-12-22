package com.aurgho.tests.ui.vehicle;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

import java.math.BigDecimal;
import java.util.Map;

import org.testng.annotations.Test;

import com.aurgho.framework.pages.vehicle.PriceOptionPage;
import com.aurgho.framework.pages.vehicle.ProductDataPage;
import com.aurgho.framework.pages.vehicle.VehicleProduct;
import com.aurgho.tests.BaseTest;

/**
 * Risk-based pricing rules: the premium must reflect the risk being insured.
 * These compare premiums rather than hard-coding them, so they keep working if the rates change.
 */
public class PremiumRulesTest extends BaseTest {

    @Test(description = "PR01 - Plans are priced in ascending order: Silver < Gold < Platinum < Ultimate")
    public void plansArePricedInAscendingOrder() {
        Map<String, BigDecimal> premiums = VehicleQuoteSteps.reachPriceOptions(driver(), VehicleProduct.AUTOMOBILE,
                VehicleQuoteSteps.STANDARD_CAR, "Bonus 1", "No Coverage").allPremiums();

        BigDecimal previous = BigDecimal.ZERO;
        for (Map.Entry<String, BigDecimal> e : premiums.entrySet()) {
            assertTrue(e.getValue().compareTo(previous) > 0, e.getKey() + " should cost more than the plan before it: " + premiums);
            previous = e.getValue();
        }
    }

    @Test(description = "PR02 - A worse claims history (Malus 17) costs more than the best (Super Bonus) for every plan")
    public void worseClaimsHistoryCostsMore() {
        PriceOptionPage best = VehicleQuoteSteps.reachPriceOptions(driver(), VehicleProduct.AUTOMOBILE,
                VehicleQuoteSteps.STANDARD_CAR, "Super Bonus", "No Coverage");
        Map<String, BigDecimal> bestPremiums = best.allPremiums();

        Map<String, BigDecimal> worstPremiums = ProductDataPage.reopen(driver(), VehicleProduct.AUTOMOBILE)
                .fill("Malus 17", "No Coverage").next().allPremiums();

        for (String plan : PriceOptionPage.PLANS) {
            assertTrue(worstPremiums.get(plan).compareTo(bestPremiums.get(plan)) > 0,
                    plan + ": Malus 17 (" + worstPremiums.get(plan) + ") should cost more than Super Bonus (" + bestPremiums.get(plan) + ")");
        }
    }

    @Test(description = "PR03 - Full damage coverage costs more than no damage coverage")
    public void fullCoverageCostsMore() {
        BigDecimal noCover = VehicleQuoteSteps.reachPriceOptions(driver(), VehicleProduct.AUTOMOBILE,
                VehicleQuoteSteps.STANDARD_CAR, "Bonus 1", "No Coverage").premium("Silver");

        BigDecimal fullCover = ProductDataPage.reopen(driver(), VehicleProduct.AUTOMOBILE)
                .fill("Bonus 1", "Full Coverage").next().premium("Silver");

        assertTrue(fullCover.compareTo(noCover) > 0, "Full coverage (" + fullCover + ") should cost more than none (" + noCover + ")");
    }

    @Test(description = "PR04 - Plan features: claims discount and worldwide cover grow with the plan")
    public void planFeaturesMatchTheProductSheet() {
        PriceOptionPage prices = VehicleQuoteSteps.reachPriceOptions(driver(), VehicleProduct.AUTOMOBILE,
                VehicleQuoteSteps.STANDARD_CAR, "Bonus 1", "No Coverage");

        assertEquals(prices.planFeature("Claims Discount (%)", "Silver"), "No");
        assertEquals(prices.planFeature("Claims Discount (%)", "Gold"), "2");
        assertEquals(prices.planFeature("Claims Discount (%)", "Platinum"), "5");
        assertEquals(prices.planFeature("Claims Discount (%)", "Ultimate"), "10");
        assertEquals(prices.planFeature("Worldwide Cover", "Silver"), "No");
        assertEquals(prices.planFeature("Worldwide Cover", "Ultimate"), "Unlimited");
        assertEquals(prices.planFeature("Online Claim", "Silver"), "No");
        assertEquals(prices.planFeature("Online Claim", "Gold"), "Submit");
    }
}
