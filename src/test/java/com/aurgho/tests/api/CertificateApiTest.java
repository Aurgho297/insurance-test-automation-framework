package com.aurgho.tests.api;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.matchesPattern;

import java.util.Map;

import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import com.aurgho.framework.api.CertificateBuilder;
import com.aurgho.framework.api.CoiApiClient;
import com.aurgho.tests.data.TestDataProviders;

import io.restassured.response.Response;

/** Uploading Certificates of Insurance: the happy path and every validation rule. */
public class CertificateApiTest extends CoiApiTestBase {

    private String vendorId;

    @BeforeClass(alwaysRun = true)
    public void createVendor() {
        vendorId = CoiApiClient.createVendorId("Acme Builders", "STANDARD");
    }

    @Test(description = "API17 - Valid certificate is stored (201) and echoes every coverage line")
    public void uploadValidCertificate() {
        Map<String, Object> body = CertificateBuilder.standardCompliant().insurer("Safe Harbor Mutual").build();

        CoiApiClient.uploadCertificate(vendorId, body)
                .then().statusCode(201)
                .body("id", matchesPattern("C-\\d+"))
                .body("vendorId", equalTo(vendorId))
                .body("insurer", equalTo("Safe Harbor Mutual"))
                .body("coverages", hasSize(3))
                .body("coverages.type", hasItem("WORKERS_COMPENSATION"));

        CoiApiClient.authorized().get("/vendors/{id}/certificates", vendorId)
                .then().statusCode(200)
                .body("insurer", hasItem("Safe Harbor Mutual"));
    }

    @Test(description = "API18 - Certificate for an unknown vendor returns 404")
    public void uploadForUnknownVendor() {
        CoiApiClient.uploadCertificate("V-424242", CertificateBuilder.standardCompliant().build())
                .then().statusCode(404)
                .body("error", equalTo("VENDOR_NOT_FOUND"));
    }

    /**
     * Each Excel row names one way a certificate can be invalid, the field that should be reported,
     * and words the error message must contain.
     */
    @Test(description = "API19 - Invalid certificates are rejected with 400 and a field-level error (data-driven)",
          dataProvider = "invalidCertificates", dataProviderClass = TestDataProviders.class)
    public void invalidCertificateIsRejected(String scenario, String expectedField, String expectedMessage) {
        Map<String, Object> body = buildInvalid(scenario);

        Response response = CoiApiClient.uploadCertificate(vendorId, body);

        response.then().statusCode(400)
                .body("error", equalTo("VALIDATION_FAILED"))
                .body("details.field", hasItem(expectedField))
                .body("details.find { it.field == '" + expectedField + "' }.message", containsString(expectedMessage));
    }

    /** Turns a scenario name from the Excel sheet into a request body with exactly that problem. */
    private Map<String, Object> buildInvalid(String scenario) {
        CertificateBuilder b = CertificateBuilder.standardCompliant();
        switch (scenario) {
            case "MISSING_INSURER" -> b.insurer(null);
            case "BLANK_INSURER" -> b.insurer("   ");
            case "SHORT_POLICY_NUMBER" -> b.policyNumber("P1");
            case "POLICY_NUMBER_WITH_SYMBOLS" -> b.policyNumber("POL#12$45");
            case "ADDITIONAL_INSURED_NOT_BOOLEAN" -> b.additionalInsured("yes");
            case "NO_COVERAGES" -> b = CertificateBuilder.empty();
            case "UNKNOWN_COVERAGE_TYPE" -> b.setCoverageField("AUTO_LIABILITY", "type", "FLOOD");
            case "NEGATIVE_LIMIT" -> b.setCoverageField("GENERAL_LIABILITY", "perOccurrenceLimit", -1000);
            case "ZERO_LIMIT" -> b.setCoverageField("GENERAL_LIABILITY", "aggregateLimit", 0);
            case "AGGREGATE_BELOW_PER_OCCURRENCE" -> b.setCoverageField("GENERAL_LIABILITY", "aggregateLimit", 500_000);
            case "EXPIRY_BEFORE_EFFECTIVE" -> b.setCoverageField("AUTO_LIABILITY", "expiryDate", CertificateBuilder.daysFromToday(-60));
            case "BAD_DATE_FORMAT" -> b.setCoverageField("WORKERS_COMPENSATION", "effectiveDate", "01/15/2026");
            case "DUPLICATE_COVERAGE_TYPE" -> b.withCoverage("AUTO_LIABILITY", 1_000_000, 1_000_000, -10, 300);
            default -> throw new IllegalArgumentException("Unknown scenario in Excel: " + scenario);
        }
        return b.build();
    }
}
