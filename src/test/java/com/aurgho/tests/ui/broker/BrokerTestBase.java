package com.aurgho.tests.ui.broker;

import com.aurgho.framework.pages.broker.BrokerHomePage;
import com.aurgho.framework.pages.broker.BrokerLoginPage;
import com.aurgho.framework.pages.broker.BrokerRegistrationPage;
import com.aurgho.framework.pages.broker.BrokerUser;
import com.aurgho.tests.BaseTest;

/** Broker-portal tests each start with a brand-new registered customer, so they never share state. */
public abstract class BrokerTestBase extends BaseTest {

    protected BrokerUser user;

    /** Registers a unique customer and signs them in. */
    protected BrokerHomePage registerAndLogin() {
        user = BrokerUser.random();
        new BrokerRegistrationPage(driver()).open().register(user);
        return new BrokerLoginPage(driver()).open().login(user.email(), user.password());
    }
}
