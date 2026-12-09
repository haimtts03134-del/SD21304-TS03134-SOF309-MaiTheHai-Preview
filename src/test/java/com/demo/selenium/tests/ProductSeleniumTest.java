package com.demo.selenium.tests;

import com.demo.selenium.pages.LoginPage;
import com.demo.selenium.pages.ProductPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Selenium E2E tests for /products CRUD & search (TC_SE_07 -> TC_SE_10).
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class ProductSeleniumTest extends BaseSeleniumTest {

    private ProductPage loginAsAdmin() {
        LoginPage loginPage = new LoginPage(driver).open();
        loginPage.login("admin", "Admin@123");
        ProductPage productPage = new ProductPage(driver);
        productPage.waitForUrlContains("/products");
        productPage.isProductTableVisible();
        return productPage;
    }

    @Test
    @Order(1)
    @Tag("BR-PROD-02")
    @DisplayName("TC_SE_07 - Create new product SP099 on /products")
    void testTC_SE_07_createProductSuccess() {
        ProductPage productPage = loginAsAdmin();

        productPage.saveProduct("SP099", "Ban phim test", "550000", "12", "Phu kien");
        productPage.waitForFeedbackBanner();

        assertTrue(productPage.isSuccessVisible(),
                "Expected #success-msg visible after creating SP099, error=" + productPage.getErrorMessageIfPresent());
        assertTrue(productPage.isProductRowPresent("SP099"),
                "Expected tr[data-product-code='SP099'] to appear in #product-table");
    }

    @Test
    @Order(2)
    @Tag("BR-PROD-03")
    @DisplayName("TC_SE_08 - Search products by keyword 'Keychron' and reset with empty keyword")
    void testTC_SE_08_searchAndResetProducts() {
        ProductPage productPage = loginAsAdmin();

        productPage.search("Keychron");
        assertTrue(productPage.isProductRowPresent("SP001"),
                "Expected SP001 to be visible when searching 'Keychron'");
        assertFalse(productPage.isProductRowPresent("SP002"),
                "Expected SP002 not to be visible when searching 'Keychron'");

        productPage.search("");
        assertTrue(productPage.isProductRowPresent("SP001"), "Expected SP001 visible after clearing search");
        assertTrue(productPage.isProductRowPresent("SP002"), "Expected SP002 visible after clearing search");
        assertTrue(productPage.isProductRowPresent("SP003"), "Expected SP003 visible after clearing search");
        assertTrue(productPage.isProductRowPresent("SP004"), "Expected SP004 visible after clearing search");
    }

    @Test
    @Order(3)
    @Tag("BR-PROD-02")
    @DisplayName("TC_SE_09 - Update existing product SP001 (#btn-edit-1) on /products")
    void testTC_SE_09_updateProductSP001() {
        ProductPage productPage = loginAsAdmin();

        productPage.clickEdit(1);
        String updatedName = "Keychron K2 Pro Updated";
        String updatedPrice = "1950000";
        productPage.updateNameAndPrice(updatedName, updatedPrice);
        productPage.waitForFeedbackBanner();

        // Strict BR-PROD-02 enforcement: updating an existing product keeping its own code MUST succeed
        assertTrue(productPage.isSuccessVisible(),
                "BR-PROD-02 violation: expected #success-msg after updating SP001, but got error: "
                        + productPage.getErrorMessageIfPresent());
        assertTrue(productPage.getProductRowText("SP001").contains(updatedName),
                "Expected updated product name '" + updatedName + "' on SP001 row");
    }

    @Test
    @Order(4)
    @Tag("BR-PROD-03")
    @DisplayName("TC_SE_10 - Delete product ID 4 (SP004) via #btn-delete-4 on /products")
    void testTC_SE_10_deleteProductSP004() {
        ProductPage productPage = loginAsAdmin();

        productPage.clickDelete(4);
        productPage.waitForFeedbackBanner();

        assertTrue(productPage.isSuccessVisible(),
                "Expected #success-msg visible after deleting SP004, error=" + productPage.getErrorMessageIfPresent());
        assertFalse(productPage.isProductRowPresent("SP004"),
                "Expected tr[data-product-code='SP004'] to be removed from #product-table");
    }
}
