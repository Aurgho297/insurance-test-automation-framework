package com.aurgho.tests.ui.broker;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

import org.testng.annotations.Test;

import com.aurgho.framework.pages.broker.BrokerHomePage;
import com.aurgho.framework.pages.broker.BrokerLoginPage;

/** Customer accounts on the insurance broker portal. */
public class BrokerAccountTest extends BrokerTestBase {

    @Test(description = "BR01 - Login page shows email, password and the Log in button")
    public void loginPageIsDisplayed() {
        assertTrue(new BrokerLoginPage(driver()).open().isLoginFormDisplayed());
    }

    @Test(description = "BR02 - A newly registered customer can log in and sees their email in the header")
    public void registeredCustomerCanLogIn() {
        BrokerHomePage home = registerAndLogin();

        assertTrue(home.isSignedIn(), "Customer is not signed in");
        assertEquals(home.signedInEmail(), user.email());
    }

    @Test(description = "BR03 - Logging out returns to the login page")
    public void logoutReturnsToLogin() {
        BrokerLoginPage login = registerAndLogin().logout();

        assertTrue(login.isLoginFormDisplayed(), "Login form not shown after logout");
    }

    @Test(description = "BR04 - A wrong password does not sign the customer in")
    public void wrongPasswordIsRejected() {
        registerAndLogin().logout()
                .loginExpectingFailure(user.email(), "WrongPassword1");

        assertFalse(new BrokerHomePage(driver()).isSignedIn(), "Customer must not be signed in with a wrong password");
    }
}
