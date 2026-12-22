package com.aurgho.tests.api;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.lessThan;
import static org.hamcrest.Matchers.nullValue;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import org.testng.annotations.Test;

import com.aurgho.framework.api.CertificateBuilder;
import com.aurgho.framework.api.CoiApiClient;
import com.aurgho.tests.data.TestDataProviders;

import io.restassured.response.Response;

/**
 * The business rules: is a vendor's insurance good enough to let them on site?
 * Most cases come from the "ComplianceRules" sheet of testdata.xlsx (a decision table).
 */
public class ComplianceApiTest extends CoiApiTestBase {

    /**
     * Columns: scenario, profile, glPerOccurrence, glAggregate, autoLimit, workersCompLimit, umbrellaLimit,
     * additionalInsured, effectiveInDays, expiresInDays, expectedStatus, expectedDeficiencies, expectedWarnings.
     * A limit of 0 means "coverage not on the certificate". Lists are comma-separated, "-" means none.
     */
    @Test(description = "API20 - Compliance decision table (data-driven from Excel)",
          dataProvider = "complianceRules", dataProviderClass = TestDataProviders.class)
    public void complianceDecisionTable(String scenario, String profile, String glOcc, String glAgg, String auto,
                                        String workersComp, String umbrella, String additionalInsured,
                                        String effectiveInDays, String expiresInDays, String expectedStatus,
                                        String expectedDeficiencies, String expectedWarnings) {
        int eff = Integer.parseInt(effectiveInDays);
        int exp = Integer.parseInt(expiresInDays);
        CertificateBuilder cert = CertificateBuilder.empty()
                .additionalInsured(additionalInsured.equalsIgnoreCase("Y"));
        addIfPresent(cert, "GENERAL_LIABILITY", glOcc, glAgg, eff, exp);
        addIfPresent(cert, "AUTO_LIABILITY", auto, auto, eff, exp);
        addIfPresent(cert, "WORKERS_COMPENSATION", workersComp, workersComp, eff, exp);
        addIfPresent(cert, "UMBRELLA", umbrella, umbrella, eff, exp);

        String vendorId = CoiApiClient.createVendorId("Vendor - " + scenario, profile);
        CoiApiClient.uploadCertificate(vendorId, cert.build()).then().statusCode(201);

        Response result = CoiApiClient.compliance(vendorId);
        result.then().statusCode(200).body("status", equalTo(expectedStatus));

        List<String> actualDeficiencies = result.path("deficiencies.code");
        List<String> actualWarnings = result.path("warnings.code");
        assertCodes(scenario, "deficiencies", expectedDeficiencies, actualDeficiencies);
        assertCodes(scenario, "warnings", expectedWarnings, actualWarnings);
    }

    @Test(description = "API21 - A new vendor with no certificate is NO_CERTIFICATE")
    public void vendorWithoutCertificate() {
        String vendorId = CoiApiClient.createVendorId("Brand New Vendor", "STANDARD");

        CoiApiClient.compliance(vendorId)
                .then().statusCode(200)
                .body("status", equalTo("NO_CERTIFICATE"))
                .body("certificateId", nullValue())
                .body("deficiencies", empty());
    }

    @Test(description = "API22 - The latest certificate decides: a renewed certificate makes the vendor compliant again")
    public void latestCertificateWins() {
        String vendorId = CoiApiClient.createVendorId("Renewing Vendor", "STANDARD");
        CoiApiClient.uploadCertificate(vendorId,
                CertificateBuilder.standardCompliant().setAllCoveragesField("expiryDate", CertificateBuilder.daysFromToday(-5)).build());
        CoiApiClient.compliance(vendorId).then().body("status", equalTo("NON_COMPLIANT"))
                .body("deficiencies.code", hasItem("COVERAGE_EXPIRED"));

        CoiApiClient.uploadCertificate(vendorId, CertificateBuilder.standardCompliant().build());

        CoiApiClient.compliance(vendorId).then().body("status", equalTo("COMPLIANT"));
    }

    @Test(description = "API23 - Compliance response matches its JSON schema and returns within 2 seconds")
    public void complianceResponseContract() {
        String vendorId = CoiApiClient.createVendorId("Contract Check Vendor", "HIGH_RISK");
        CoiApiClient.uploadCertificate(vendorId, CertificateBuilder.standardCompliant().build());

        CoiApiClient.compliance(vendorId)
                .then().statusCode(200)
                .time(lessThan(2000L))
                .body(matchesJsonSchemaInClasspath("schemas/compliance-result.schema.json"))
                .body("requirementProfile", equalTo("HIGH_RISK"));
    }

    @Test(description = "API24 - Compliance for an unknown vendor returns 404")
    public void complianceForUnknownVendor() {
        CoiApiClient.compliance("V-000001").then().statusCode(404).body("error", equalTo("VENDOR_NOT_FOUND"));
    }

    // ----------------------------------------------------------------- helpers

    private static void addIfPresent(CertificateBuilder cert, String type, String occ, String agg, int eff, int exp) {
        long perOccurrence = Long.parseLong(occ);
        if (perOccurrence > 0) {
            cert.withCoverage(type, perOccurrence, Long.parseLong(agg), eff, exp);
        }
    }

    /** Expected codes must all be present, and nothing else (order and repeats are ignored). */
    private static void assertCodes(String scenario, String what, String expected, List<String> actual) {
        List<String> expectedList = expected.equals("-") ? List.of()
                : Arrays.stream(expected.split(",")).map(String::trim).collect(Collectors.toList());
        List<String> actualDistinct = actual.stream().distinct().sorted().collect(Collectors.toList());
        List<String> expectedDistinct = expectedList.stream().distinct().sorted().collect(Collectors.toList());
        assertEquals(actualDistinct, expectedDistinct, scenario + ": unexpected " + what);
        assertTrue(actual.containsAll(expectedList), scenario + ": missing " + what);
    }
}
