package com.aurgho.tests.api;

import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeSuite;

import com.aurgho.coi.CoiApiServer;
import com.aurgho.framework.utils.ConfigReader;

/**
 * Starts the COI Compliance API once for the whole suite, on a free port, and points the tests at it.
 * If -DcoiApiBaseUrl=... is given, the tests use that running instance instead (e.g. a shared test environment).
 */
public abstract class CoiApiTestBase {

    private static CoiApiServer server;

    @BeforeSuite(alwaysRun = true)
    public void startApi() {
        synchronized (CoiApiTestBase.class) {
            startOnce();
        }
    }

    private static void startOnce() {
        if (System.getProperty("coiApiBaseUrl") != null) {
            return; // external instance, or already started by another class
        }
        server = CoiApiServer.start(0, ConfigReader.get("coiApiKey"));
        System.setProperty("coiApiBaseUrl", server.baseUrl());
        System.out.println("[API] COI Compliance API started at " + server.baseUrl());
    }

    @AfterSuite(alwaysRun = true)
    public void stopApi() {
        synchronized (CoiApiTestBase.class) {
            if (server == null) {
                return;
            }
            server.stop();
            server = null;
            System.clearProperty("coiApiBaseUrl");
        }
    }
}
