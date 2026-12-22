package com.aurgho.tests.ui.vehicle;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

import java.math.BigDecimal;
import java.util.Map;

import org.testng.annotations.Test;

import com.aurgho.framework.pages.vehicle.InsurantDataPage;
import com.aurgho.framework.pages.vehicle.PriceOptionPage;
import com.aurgho.framework.pages.vehicle.ProductDataPage;
import com.aurgho.framework.pages.vehicle.SendQuotePage;
import com.aurgho.framework.pages.vehicle.VehicleDataPage;
import com.aurgho.framework.pages.vehicle.VehicleInsuranceHomePage;
import com.aurgho.framework.pages.vehicle.VehicleProduct;
import com.aurgho.tests.BaseTest;
import com.aurgho.tests.data.TestDataProviders;

/** Full quote journey for every insurance product, through all five wizard steps. */
public class VehicleQuoteE2ETest extends BaseTest {

    @Test(description = "VQ01 - All four insurance products are offered on the home page")
    public void allProductsAreOffered() {
        VehicleInsuranceHomePage home = new VehicleInsuranceHomePage(driver()).open();

        for (VehicleProduct product : VehicleProduct.values()) {
            assertTrue(home.isProductOffered(product), product + " is not offered");
        }
    }

    @Test(description = "VQ02 - End-to-end quote per product: vehicle, insurant, product, price, send (data-driven from Excel)",
          dataProvider = "vehicleQuotes", dataProviderClass = TestDataProviders.class)
    public void completeQuoteForProduct(VehicleProduct product, Map<String, String> vehicle, String plan) {
        // Step 1: vehicle data - every required field filled
        VehicleDataPage vehiclePage = new VehicleInsuranceHomePage(driver()).open().startQuote(product).fill(vehicle);
        assertEquals(vehiclePage.remainingRequiredFields(), 0, product + ": vehicle step still has required fields");

        // Step 2: insurant
        InsurantDataPage insurant = vehiclePage.next().fillWithValidInsurant();
        assertEquals(insurant.remainingRequiredFields(), 0, product + ": insurant step still has required fields");

        // Step 3: product data
        ProductDataPage productData = insurant.next().fillWithDefaults();
        assertEquals(productData.remainingRequiredFields(), 0, product + ": product step still has required fields");

        // Step 4: a premium is quoted for every plan, and the chosen plan can be selected
        PriceOptionPage prices = productData.next();
        for (String p : PriceOptionPage.PLANS) {
            assertTrue(prices.premium(p).compareTo(BigDecimal.ZERO) > 0, product + ": no premium for " + p);
        }
        prices.selectPlan(plan);
        assertEquals(prices.remainingRequiredFields(PriceOptionPage.STEP_ID), 0, product + ": no plan selected");

        // Step 5: send the quote
        SendQuotePage send = prices.next().fillContactDetails("qa.tester+" + product.name().toLowerCase() + "@example.com");
        assertEquals(send.remainingRequiredFields(), 0, product + ": send step still has required fields");
        assertEquals(send.send().confirmationMessage(), "Sending e-mail success!");
    }

    @Test(description = "VQ03 - Product-specific fields: trucks ask for payload, motorcycles for cylinder capacity, campers for right-hand drive")
    public void vehicleFieldsDependOnProduct() {
        VehicleDataPage truck = new VehicleInsuranceHomePage(driver()).open().startQuote(VehicleProduct.TRUCK);
        assertTrue(truck.isShown("payload") && truck.isShown("totalweight"), "Truck must ask for payload and total weight");

        VehicleDataPage motorcycle = new VehicleInsuranceHomePage(driver()).open().startQuote(VehicleProduct.MOTORCYCLE);
        assertTrue(motorcycle.isShown("cylindercapacity") && motorcycle.isShown("model"), "Motorcycle must ask for model and cylinder capacity");
        assertTrue(!motorcycle.isShown("payload"), "Motorcycle must not ask for payload");

        VehicleDataPage camper = new VehicleInsuranceHomePage(driver()).open().startQuote(VehicleProduct.CAMPER);
        assertTrue(camper.isShown("righthanddriveyes"), "Camper must ask about right-hand drive");
    }
}
