package com.aurgho.tests.api;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasItems;
import static org.hamcrest.Matchers.lessThan;

import org.testng.annotations.Test;

import com.aurgho.framework.api.CoiApiClient;

/** Health check, API-key security and the requirement profiles a vendor is measured against. */
public class AuthAndRequirementsApiTest extends CoiApiTestBase {

    @Test(description = "API01 - Health check is public and returns UP")
    public void healthCheckIsPublic() {
        CoiApiClient.unauthenticated()
                .get("/health")
                .then().statusCode(200)
                .body("status", equalTo("UP"))
                .time(lessThan(2000L));
    }

    @Test(description = "API02 - Request without API key is rejected with 401")
    public void missingApiKeyIsRejected() {
        CoiApiClient.unauthenticated()
                .get("/requirements")
                .then().statusCode(401)
                .body("error", equalTo("UNAUTHORIZED"));
    }

    @Test(description = "API03 - Request with a wrong API key is rejected with 401")
    public void wrongApiKeyIsRejected() {
        CoiApiClient.unauthenticated()
                .header(CoiApiClient.API_KEY_HEADER, "not-the-right-key")
                .get("/vendors")
                .then().statusCode(401)
                .body("message", containsString("X-API-Key"));
    }

    @Test(description = "API04 - Requirement profiles list STANDARD and HIGH_RISK")
    public void listsRequirementProfiles() {
        CoiApiClient.authorized()
                .get("/requirements")
                .then().statusCode(200)
                .body("name", hasItems("STANDARD", "HIGH_RISK"));
    }

    @Test(description = "API05 - STANDARD profile requires GL 1M per occurrence / 2M aggregate and matches the JSON schema")
    public void standardProfileHasExpectedLimits() {
        CoiApiClient.authorized()
                .get("/requirements/STANDARD")
                .then().statusCode(200)
                .body(matchesJsonSchemaInClasspath("schemas/requirement-profile.schema.json"))
                .body("requiredCoverages.find { it.type == 'GENERAL_LIABILITY' }.minPerOccurrence", equalTo(1000000))
                .body("requiredCoverages.find { it.type == 'GENERAL_LIABILITY' }.minAggregate", equalTo(2000000))
                .body("additionalInsuredRequired", equalTo(true))
                .body("expiringSoonDays", equalTo(30));
    }

    @Test(description = "API06 - HIGH_RISK profile additionally requires a 5M Umbrella policy")
    public void highRiskProfileRequiresUmbrella() {
        CoiApiClient.authorized()
                .get("/requirements/HIGH_RISK")
                .then().statusCode(200)
                .body("requiredCoverages.type", hasItems("UMBRELLA"))
                .body("requiredCoverages.find { it.type == 'UMBRELLA' }.minPerOccurrence", equalTo(5000000));
    }

    @Test(description = "API07 - Unknown requirement profile returns 404")
    public void unknownProfileReturns404() {
        CoiApiClient.authorized()
                .get("/requirements/LOW_RISK")
                .then().statusCode(404)
                .body("error", equalTo("PROFILE_NOT_FOUND"));
    }
}
