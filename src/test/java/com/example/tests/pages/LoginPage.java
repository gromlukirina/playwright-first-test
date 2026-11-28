package com.example.tests.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

public class LoginPage {

    private final Page page;

    // Локаторы для saucedemo.com
    private final String USERNAME_INPUT = "[data-test='username']";
    private final String PASSWORD_INPUT = "[data-test='password']";
    private final String LOGIN_BUTTON = "[data-test='login-button']";
    private final String ERROR_MESSAGE = "[data-test='error']";

    public LoginPage(Page page) {
        this.page = page;
    }

    public void login(String username, String password) {
        page.locator(USERNAME_INPUT).fill(username);
        page.locator(PASSWORD_INPUT).fill(password);
        page.locator(LOGIN_BUTTON).click();
    }

    public void clickLoginButton() {
        page.locator(LOGIN_BUTTON).click();
    }

    public Locator getErrorMessage() {
        return page.locator(ERROR_MESSAGE);
    }
}