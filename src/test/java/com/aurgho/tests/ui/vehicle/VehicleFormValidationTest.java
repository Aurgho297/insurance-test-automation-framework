package com.aurgho.tests.ui.vehicle;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

import java.time.LocalDate;
import java.util.Map;

import org.testng.annotations.Test;

import com.aurgho.framework.pages.vehicle.InsurantDataPage;
import com.aurgho.framework.pages.vehicle.ProductDataPage;
import com.aurgho.framework.pages.vehicle.VehicleDataPage;
import com.aurgho.framework.pages.vehicle.VehicleInsuranceHomePage;
import com.aurgho.framework.pages.vehicle.VehicleProduct;
import com.aurgho.tests.BaseTest;
import com.aurgho.tests.data.TestDataProviders;

/** Field validation on the quote wizard: required-field counter, boundary values and business rules. */
public class VehicleFormValidationTest extends BaseTest {

    @Test(description = "VV01 - Automobile quote starts with 7 required fields; the counter reaches 0 when all are valid")
    public void requiredFieldCounter() {
        VehicleDataPage page = new VehicleInsuranceHomePage(driver()).open().startQuote(VehicleProduct.AUTOMOBILE);
        assertEquals(page.remainingRequiredFields(), 7);

        page.fill(VehicleQuoteSteps.STANDARD_CAR);

        assertEquals(page.remainingRequiredFields(), 0);
    }

    @Test(description = "VV02 - Boundary values for engine power, list price, mileage and licence plate (data-driven from Excel)",
          dataProvider = "vehicleFieldBoundaries", dataProviderClass = TestDataProviders.class)
    public void fieldBoundaries(String field, String value, String expectValid, String expectedMessage) {
        VehicleDataPage page = new VehicleInsuranceHomePage(driver()).open().startQuote(VehicleProduct.AUTOMOBILE);

        page.enterAndValidate(field, value);

        if (Boolean.parseBoolean(expectValid)) {
            assertFalse(page.isFieldInvalid(field), field + "=" + value + " should be accepted");
        } else {
            assertTrue(page.isFieldInvalid(field), field + "=" + value + " should be rejected");
            assertEquals(page.fieldError(field), expectedMessage);
        }
    }

    @Test(description = "VV03 - Policy start date must be more than one month in the future")
    public void startDateMustBeMoreThanAMonthAhead() {
        ProductDataPage product = new VehicleInsuranceHomePage(driver()).open()
                .startQuote(VehicleProduct.AUTOMOBILE)
                .fill(VehicleQuoteSteps.STANDARD_CAR)
                .next().fillWithValidInsurant()
                .next();

        product.setStartDate(LocalDate.now().plusDays(7));
        assertTrue(product.isFieldInvalid("startdate"), "A start date one week ahead must be rejected");
        assertEquals(product.fieldError("startdate"), "Must be more than one month in the future");

        product.setStartDate(LocalDate.now().plusMonths(2));
        assertFalse(product.isFieldInvalid("startdate"), "A start date two months ahead must be accepted");
    }

    @Test(description = "VV04 - Zip code accepts digits only")
    public void zipCodeDigitsOnly() {
        InsurantDataPage insurant = new VehicleInsuranceHomePage(driver()).open()
                .startQuote(VehicleProduct.AUTOMOBILE)
                .fill(VehicleQuoteSteps.STANDARD_CAR)
                .next();

        insurant.setZipCode("ABC12");
        assertTrue(insurant.isFieldInvalid("zipcode"));
        assertEquals(insurant.fieldError("zipcode"), "Must be only digits");

        insurant.setZipCode("380001");
        assertFalse(insurant.isFieldInvalid("zipcode"));
    }

    @Test(description = "VV05 - A truck without payload and total weight cannot complete the vehicle step")
    public void truckNeedsPayloadAndWeight() {
        Map<String, String> truckWithoutWeights = new java.util.HashMap<>(VehicleQuoteSteps.STANDARD_CAR);
        truckWithoutWeights.put("make", "Volvo");

        VehicleDataPage truck = new VehicleInsuranceHomePage(driver()).open()
                .startQuote(VehicleProduct.TRUCK)
                .fill(truckWithoutWeights);

        assertEquals(truck.remainingRequiredFields(), 2, "Payload and total weight should still be required");
    }
}
