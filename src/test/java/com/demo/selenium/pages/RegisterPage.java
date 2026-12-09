package com.demo.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Page Object for /register (register.jsp).
 */
public class RegisterPage extends BasePage {

    private final By usernameInput = By.id("username");
    private final By emailInput = By.id("email");
    private final By passwordInput = By.id("password");
    private final By confirmPasswordInput = By.id("confirmPassword");
    private final By registerButton = By.id("btn-register");
    private final By errorMsg = By.id("error-msg");
    private final By loginLink = By.id("link-login");

    public RegisterPage(WebDriver driver) {
        super(driver);
    }

    public RegisterPage open() {
        openPath("/register");
        waitForVisible(usernameInput);
        return this;
    }

    public void register(String username, String email, String password, String confirmPassword) {
        type(usernameInput, username);
        type(emailInput, email);
        type(passwordInput, password);
        type(confirmPasswordInput, confirmPassword);
        click(registerButton);
    }

    public boolean isErrorVisible() {
        waitForVisible(errorMsg);
        return isElementVisible(errorMsg);
    }

    public String getErrorMessage() {
        return getText(errorMsg);
    }

    public String getUsernameValue() {
        return getValue(usernameInput);
    }

    public String getEmailValue() {
        return getValue(emailInput);
    }

    public void clickLoginLink() {
        click(loginLink);
    }
}
