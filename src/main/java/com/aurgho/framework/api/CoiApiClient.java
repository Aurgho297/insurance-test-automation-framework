package com.aurgho.framework.api;

import static io.restassured.RestAssured.given;

import java.util.Map;

import com.aurgho.framework.utils.ConfigReader;
import com.aurgho.framework.utils.ExtentManager;
import com.aventstack.extentreports.ExtentTest;

import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

/**
 * Thin RestAssured client for the COI Compliance API.
 * One place for base URL, API key and JSON content type; every call is logged to the Extent report.
 */
public final class CoiApiClient {

    public static final String API_KEY_HEADER = "X-API-Key";

    private CoiApiClient() {
    }

    /** Request with base URL, JSON content type and a valid API key. */
    public static RequestSpecification authorized() {
        return unauthenticated().header(API_KEY_HEADER, ConfigReader.get("coiApiKey"));
    }

    /** Request with base URL and JSON content type but no API key (for auth tests). */
    public static RequestSpecification unauthenticated() {
        return given()
                .baseUri(ConfigReader.get("coiApiBaseUrl"))
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON);
    }

    // ---- convenience calls used by many tests ----

    public static Response createVendor(String name, String profile) {
        return log("POST /vendors", authorized()
                .body(Map.of("name", name, "requirementProfile", profile))
                .post("/vendors"));
    }

    public static String createVendorId(String name, String profile) {
        Response r = createVendor(name, profile);
        if (r.statusCode() != 201) {
            throw new IllegalStateException("Test setup failed: could not create vendor, got " + r.statusCode() + " " + r.asString());
        }
        return r.path("id");
    }

    public static Response uploadCertificate(String vendorId, Object body) {
        return log("POST /vendors/" + vendorId + "/certificates", authorized()
                .body(body)
                .post("/vendors/{id}/certificates", vendorId));
    }

    public static Response compliance(String vendorId) {
        return log("GET /vendors/" + vendorId + "/compliance", authorized()
                .get("/vendors/{id}/compliance", vendorId));
    }

    public static Response deleteVendor(String vendorId) {
        return log("DELETE /vendors/" + vendorId, authorized().delete("/vendors/{id}", vendorId));
    }

    /** Logs method, path, status and time to the console and the current report entry. */
    public static Response log(String call, Response response) {
        String line = call + " -> " + response.statusCode() + " (" + response.time() + " ms)";
        System.out.println("[API] " + line);
        ExtentTest test = ExtentManager.getTest();
        if (test != null) {
            test.info(line);
        }
        return response;
    }
}
