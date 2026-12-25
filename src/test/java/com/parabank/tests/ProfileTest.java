package com.parabank.tests;

import com.parabank.base.BaseTest;
import com.parabank.pages.ProfilePage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class ProfileTest extends BaseTest {
    @Test(groups = "regression", description = "Medium - Functional")
    public void updateContactInformation() {
        DemoSession.requireWrites();
        ProfilePage profile = DemoSession.logIn(driver).openProfile();
        String originalPhone = profile.phone();
        String testPhone = originalPhone.equals("5550101234") ? "5550101235" : "5550101234";
        try {
            profile.updatePhone(testPhone);
            Assert.assertTrue(profile.confirmation().contains("Profile Updated"), "Profile update should be confirmed");
            Assert.assertEquals(profile.reopen().phone(), testPhone, "Updated phone should be saved");
        } finally {
            // Restore the original contact number even if verification fails.
            profile.reopen().updatePhone(originalPhone);
        }
    }
}
