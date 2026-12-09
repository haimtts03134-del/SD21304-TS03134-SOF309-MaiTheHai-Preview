package com.demo.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Page Object for /products (products.jsp).
 */
public class ProductPage extends BasePage {

    private final By welcomeUser = By.id("welcome-user");
    private final By logoutButton = By.id("btn-logout");
    private final By errorMsg = By.id("error-msg");
    private final By successMsg = By.id("success-msg");
    private final By feedbackBanner = By.cssSelector("#success-msg, #error-msg");

    private final By productForm = By.id("product-form");
    private final By productCodeInput = By.id("product-code");
    private final By productNameInput = By.id("product-name");
    private final By productPriceInput = By.id("product-price");
    private final By productQuantityInput = By.id("product-quantity");
    private final By productCategoryInput = By.id("product-category");
    private final By saveButton = By.id("btn-save");
    private final By resetButton = By.id("btn-reset");

    private final By searchInput = By.id("search-input");
    private final By searchButton = By.id("btn-search");
    private final By productTable = By.id("product-table");

    public ProductPage(WebDriver driver) {
        super(driver);
    }

    public ProductPage open() {
        openPath("/products");
        return this;
    }

    public boolean isProductTableVisible() {
        waitForVisible(productTable);
        return isElementVisible(productTable);
    }

    public String getWelcomeText() {
        return getText(welcomeUser);
    }

    public void logout() {
        click(logoutButton);
    }

    public void waitForFeedbackBanner() {
        waitForVisible(feedbackBanner);
    }

    public boolean isSuccessVisible() {
        return isElementVisible(successMsg);
    }

    public String getSuccessMessage() {
        return getText(successMsg);
    }

    public boolean isErrorVisible() {
        return isElementVisible(errorMsg);
    }

    public String getErrorMessageIfPresent() {
        return isElementVisible(errorMsg) ? driver.findElement(errorMsg).getText() : "";
    }

    public boolean isProductFormVisible() {
        waitForVisible(productForm);
        return isElementVisible(productForm);
    }

    public void fillProductForm(String code, String name, String price, String quantity, String category) {
        type(productCodeInput, code);
        type(productNameInput, name);
        type(productPriceInput, price);
        type(productQuantityInput, quantity);
        type(productCategoryInput, category);
    }

    public void saveProduct(String code, String name, String price, String quantity, String category) {
        fillProductForm(code, name, price, quantity, category);
        clickSave();
    }

    public void updateNameAndPrice(String newName, String newPrice) {
        type(productNameInput, newName);
        type(productPriceInput, newPrice);
        clickSave();
    }

    public void clickSave() {
        click(saveButton);
    }

    public void clickReset() {
        click(resetButton);
    }

    public void clickEdit(int id) {
        click(By.id("btn-edit-" + id));
        waitForVisible(productCodeInput);
    }

    public void clickDelete(int id) {
        click(By.id("btn-delete-" + id));
    }

    public String getProductCodeValue() {
        return getValue(productCodeInput);
    }

    public void search(String keyword) {
        type(searchInput, keyword);
        click(searchButton);
        waitForVisible(productTable);
    }

    public By rowByCode(String code) {
        return By.cssSelector("tr[data-product-code='" + code + "']");
    }

    public boolean isProductRowPresent(String code) {
        return isElementVisible(rowByCode(code));
    }

    public String getProductRowText(String code) {
        return getText(rowByCode(code));
    }
}
