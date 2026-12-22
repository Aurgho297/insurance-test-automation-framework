package com.aurgho.tests.data;

import java.util.List;
import java.util.Map;

import org.testng.annotations.DataProvider;

import com.aurgho.framework.pages.vehicle.VehicleProduct;
import com.aurgho.framework.utils.ExcelReader;

/** All data providers in one place. Each reads one sheet of testdata.xlsx. */
public final class TestDataProviders {

    private static final String TEST_DATA_FILE = "testdata/testdata.xlsx";

    private TestDataProviders() {
    }

    /** COI compliance decision table (13 columns, see ComplianceApiTest). */
    @DataProvider(name = "complianceRules")
    public static Object[][] complianceRules() {
        return ExcelReader.readSheet(TEST_DATA_FILE, "ComplianceRules");
    }

    /** Columns: scenario, expectedField, expectedMessage */
    @DataProvider(name = "invalidCertificates")
    public static Object[][] invalidCertificates() {
        return ExcelReader.readSheet(TEST_DATA_FILE, "InvalidCertificates");
    }

    /** One row per vehicle product: (product, vehicle field values, plan to pick). */
    @DataProvider(name = "vehicleQuotes")
    public static Object[][] vehicleQuotes() {
        List<Map<String, String>> rows = ExcelReader.readSheetAsMaps(TEST_DATA_FILE, "VehicleQuotes");
        Object[][] data = new Object[rows.size()][];
        for (int i = 0; i < rows.size(); i++) {
            Map<String, String> row = rows.get(i);
            data[i] = new Object[] {VehicleProduct.fromText(row.get("product")), row, row.get("plan")};
        }
        return data;
    }

    /** Columns: field, value, expectValid, expectedMessage (boundary value analysis). */
    @DataProvider(name = "vehicleFieldBoundaries")
    public static Object[][] vehicleFieldBoundaries() {
        return ExcelReader.readSheet(TEST_DATA_FILE, "VehicleFieldBoundaries");
    }

    /** Columns: estimatedValue, breakdownCover, windscreenRepair, incidents, expectedPremium, expectedDiscount */
    @DataProvider(name = "brokerPremiums")
    public static Object[][] brokerPremiums() {
        return ExcelReader.readSheet(TEST_DATA_FILE, "BrokerPremiums");
    }
}
