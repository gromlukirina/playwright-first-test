package com.example.tests;

import com.example.tests.pages.LoginPage;
import com.microsoft.playwright.*;
import org.junit.jupiter.api.*;
import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class EmptyLoginTest {

    Playwright playwright;
    Browser browser;
    Page page;
    LoginPage loginPage;

    @BeforeEach
    void setUp() {
        playwright = Playwright.create();
        browser = playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(false));
        page = browser.newPage();
        page.navigate("https://www.saucedemo.com/");

        // Инициализируем нашу страницу
        loginPage = new LoginPage(page);
    }

    @AfterEach
    void tearDown() {
        browser.close();
        playwright.close();
    }

    @Test
    void loginWithEmptyFields() {
        // 1. Кликаем кнопку входа без ввода данных
        loginPage.clickLoginButton();

        // 2. Получаем элемент ошибки из Page Object
        Locator error = loginPage.getErrorMessage();

        // 3. Проверяем элемент с помощью Playwright Assertions
        assertThat(error).isVisible();
        assertThat(error).containsText("Username is required");
    }
}