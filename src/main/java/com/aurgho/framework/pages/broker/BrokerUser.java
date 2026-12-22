package com.aurgho.framework.pages.broker;

import java.util.UUID;

/**
 * A broker-portal customer. Every test user gets a unique email so tests never clash.
 * The password is a dummy value for this public practice site.
 */
public record BrokerUser(
        String title, String firstName, String surname, String phone,
        String birthYear, String birthMonth, String birthDay,
        boolean fullLicence, String licencePeriodYears, String occupation,
        String street, String city, String county, String postcode,
        String email, String password) {

    public static BrokerUser random() {
        String unique = UUID.randomUUID().toString().substring(0, 8);
        return new BrokerUser("Mr", "Aurgho", "Tester", "9876543210",
                "1990", "June", "15",
                true, "5", "Accountant",
                "221 Test Street", "Ahmedabad", "Gujarat", "380001",
                "qa.broker." + unique + "@example.com", "Demo" + unique);
    }
}
