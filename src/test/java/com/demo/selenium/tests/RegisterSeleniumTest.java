package com.demo.selenium.tests;

import com.demo.selenium.pages.LoginPage;
import com.demo.selenium.pages.RegisterPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Selenium E2E tests for /register (TC_SE_01 -> TC_SE_03).
 */
class RegisterSeleniumTest extends BaseSeleniumTest {

    @Test
    @Tag("BR-AUTH-02")
    @DisplayName("TC_SE_01 - Register with valid unique username and email redirects to /login?registered=true")
    void testTC_SE_01_registerValidUserSuccess() {
        String suffix = String.format("%06d", System.currentTimeMillis() % 1_000_000L);
        String username = "sv" + suffix;
        String email = "sv" + suffix + "@fpt.edu.vn";

        RegisterPage registerPage = new RegisterPage(driver).open();
        registerPage.register(username, email, "Pass@123", "Pass@123");

        LoginPage loginPage = new LoginPage(driver);
        loginPage.waitForUrlContains("/login?registered=true");

        assertTrue(loginPage.getCurrentUrl().contains("/login?registered=true"),
                "Expected redirect to /login?registered=true");
        assertTrue(loginPage.isSuccessVisible(),
                "Expected #success-msg to be visible on login page after registration");
    }

    @Test
    @Tag("BR-AUTH-02")
    @DisplayName("TC_SE_02 - Register with weak password stays on /register, shows #error-msg and preserves inputs")
    void testTC_SE_02_registerWeakPasswordFails() {
        String username = "weakuser01";
        String email = "weakuser01@fpt.edu.vn";

        RegisterPage registerPage = new RegisterPage(driver).open();
        registerPage.register(username, email, "abc123", "abc123");

        assertTrue(registerPage.isErrorVisible(), "Expected #error-msg to be visible for weak password");
        assertTrue(registerPage.getCurrentUrl().contains("/register"), "Expected to stay on /register");
        assertEquals(username, registerPage.getUsernameValue(), "Expected #username value to be preserved");
        assertEquals(email, registerPage.getEmailValue(), "Expected #email value to be preserved");
    }

    @Test
    @Tag("BR-AUTH-02")
    @DisplayName("TC_SE_03 - Register with duplicate username (case-insensitive ADMIN) stays on /register and shows #error-msg")
    void testTC_SE_03_registerDuplicateUsernameCaseInsensitiveFails() {
        RegisterPage registerPage = new RegisterPage(driver).open();
        registerPage.register("ADMIN", "dupadmin@fpt.edu.vn", "Pass@123", "Pass@123");

        assertTrue(registerPage.isErrorVisible(), "Expected #error-msg to be visible for duplicate username");
        assertTrue(registerPage.getCurrentUrl().contains("/register"), "Expected to stay on /register");
    }
}
