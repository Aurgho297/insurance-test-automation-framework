package com.aurgho.tests.api;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.matchesPattern;
import static org.hamcrest.Matchers.containsString;

import java.util.Map;

import org.testng.annotations.Test;

import com.aurgho.framework.api.CoiApiClient;

/** Vendor (contractor) records: create, read, list, delete, and the error cases. */
public class VendorApiTest extends CoiApiTestBase {

    @Test(description = "API08 - Create vendor returns 201, a V-#### id and a Location header")
    public void createVendor() {
        CoiApiClient.authorized()
                .body(Map.of("name", "Northwind Roofing", "requirementProfile", "HIGH_RISK"))
                .post("/vendors")
                .then().statusCode(201)
                .header("Location", matchesPattern("/api/vendors/V-\\d+"))
                .body("id", matchesPattern("V-\\d+"))
                .body("name", equalTo("Northwind Roofing"))
                .body("requirementProfile", equalTo("HIGH_RISK"));
    }

    @Test(description = "API09 - Requirement profile defaults to STANDARD when not given")
    public void profileDefaultsToStandard() {
        CoiApiClient.authorized()
                .body(Map.of("name", "Blue Line Electrical"))
                .post("/vendors")
                .then().statusCode(201)
                .body("requirementProfile", equalTo("STANDARD"));
    }

    @Test(description = "API10 - Created vendor can be read back and appears in the list")
    public void createdVendorCanBeReadAndListed() {
        String id = CoiApiClient.createVendorId("Contoso Scaffolding", "STANDARD");

        CoiApiClient.authorized().get("/vendors/{id}", id)
                .then().statusCode(200)
                .body("id", equalTo(id))
                .body("name", equalTo("Contoso Scaffolding"));

        CoiApiClient.authorized().get("/vendors")
                .then().statusCode(200)
                .body("id", hasItem(id));
    }

    @Test(description = "API11 - Missing vendor name returns 400 with a field-level error")
    public void missingNameIsRejected() {
        CoiApiClient.authorized()
                .body(Map.of("requirementProfile", "STANDARD"))
                .post("/vendors")
                .then().statusCode(400)
                .body("error", equalTo("VALIDATION_FAILED"))
                .body("details[0].field", equalTo("name"));
    }

    @Test(description = "API12 - Unknown requirement profile returns 400")
    public void unknownProfileIsRejected() {
        CoiApiClient.authorized()
                .body(Map.of("name", "Fabrikam Demolition", "requirementProfile", "EXTREME"))
                .post("/vendors")
                .then().statusCode(400)
                .body("details.field", hasItem("requirementProfile"));
    }

    @Test(description = "API13 - Malformed JSON returns 400 INVALID_JSON")
    public void malformedJsonIsRejected() {
        CoiApiClient.authorized()
                .body("{\"name\": \"Broken\"")
                .post("/vendors")
                .then().statusCode(400)
                .body("error", equalTo("INVALID_JSON"));
    }

    @Test(description = "API14 - Unknown vendor id returns 404")
    public void unknownVendorReturns404() {
        CoiApiClient.authorized().get("/vendors/{id}", "V-999999")
                .then().statusCode(404)
                .body("error", equalTo("VENDOR_NOT_FOUND"));
    }

    @Test(description = "API15 - PUT on /vendors is not allowed (405) and the Allow header lists the valid methods")
    public void unsupportedMethodReturns405() {
        CoiApiClient.authorized()
                .body(Map.of("name", "x"))
                .put("/vendors")
                .then().statusCode(405)
                .header("Allow", containsString("POST"))
                .body("error", equalTo("METHOD_NOT_ALLOWED"));
    }

    @Test(description = "API16 - Deleted vendor returns 204, then 404 when read again")
    public void deleteVendor() {
        String id = CoiApiClient.createVendorId("Temporary Vendor", "STANDARD");

        CoiApiClient.deleteVendor(id).then().statusCode(204);
        CoiApiClient.authorized().get("/vendors/{id}", id).then().statusCode(404);
    }
}
