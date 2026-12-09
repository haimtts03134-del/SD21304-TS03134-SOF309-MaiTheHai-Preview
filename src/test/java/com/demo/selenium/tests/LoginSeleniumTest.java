package com.demo.selenium.tests;

import com.demo.selenium.pages.LoginPage;
import com.demo.selenium.pages.ProductPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Selenium E2E tests for /login & auth guard (TC_SE_04 -> TC_SE_06).
 */
class LoginSeleniumTest extends BaseSeleniumTest {

    @Test
    @Tag("BR-AUTH-01")
    @DisplayName("TC_SE_04 - Login with valid active account redirects to /products")
    void testTC_SE_04_loginSuccessRedirectsToProducts() {
        LoginPage loginPage = new LoginPage(driver).open();
        loginPage.login("admin", "Admin@123");

        ProductPage productPage = new ProductPage(driver);
        productPage.waitForUrlContains("/products");

        assertTrue(productPage.getCurrentUrl().contains("/products"), "Expected redirect to /products");
        assertTrue(productPage.getWelcomeText().contains("admin"),
                "Expected #welcome-user to contain 'admin'");
        assertTrue(productPage.isProductTableVisible(), "Expected #product-table to be visible");
    }

    @Test
    @Tag("BR-AUTH-01")
    @DisplayName("TC_SE_05 - Login with locked account stays on /login, shows #error-msg and preserves #username")
    void testTC_SE_05_loginLockedUserFails() {
        LoginPage loginPage = new LoginPage(driver).open();
        loginPage.login("lockeduser", "Lock@123");

        assertTrue(loginPage.isErrorVisible(), "Expected #error-msg to be visible for locked account");
        assertTrue(loginPage.getCurrentUrl().contains("/login"), "Expected to stay on /login");
        assertEquals("lockeduser", loginPage.getUsernameValue(), "Expected #username value to be preserved");
    }

    @Test
    @Tag("BR-PROD-01")
    @DisplayName("TC_SE_06 - Direct access to /products without login redirects to /login")
    void testTC_SE_06_accessProductsWithoutLoginRedirectsToLogin() {
        ProductPage productPage = new ProductPage(driver).open();

        LoginPage loginPage = new LoginPage(driver);
        loginPage.waitForUrlContains("/login");

        assertTrue(loginPage.getCurrentUrl().contains("/login"), "Expected redirect to /login");
        assertTrue(loginPage.isLoginFormVisible(), "Expected #login-form to be visible");
    }
}
