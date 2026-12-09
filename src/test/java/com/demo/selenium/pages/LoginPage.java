package com.demo.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Page Object for /login (login.jsp).
 */
public class LoginPage extends BasePage {

    private final By loginForm = By.id("login-form");
    private final By usernameInput = By.id("username");
    private final By passwordInput = By.id("password");
    private final By loginButton = By.id("btn-login");
    private final By errorMsg = By.id("error-msg");
    private final By successMsg = By.id("success-msg");
    private final By registerLink = By.id("link-register");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public LoginPage open() {
        openPath("/login");
        waitForVisible(loginForm);
        return this;
    }

    public void login(String username, String password) {
        type(usernameInput, username);
        type(passwordInput, password);
        click(loginButton);
    }

    public boolean isLoginFormVisible() {
        waitForVisible(loginForm);
        return isElementVisible(loginForm);
    }

    public boolean isSuccessVisible() {
        waitForVisible(successMsg);
        return isElementVisible(successMsg);
    }

    public String getSuccessMessage() {
        return getText(successMsg);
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

    public void clickRegisterLink() {
        click(registerLink);
    }
}
