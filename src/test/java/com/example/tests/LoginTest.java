package com.example.tests;

import com.example.tests.pages.LoginPage;
import com.microsoft.playwright.*;
import org.junit.jupiter.api.*;
import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class LoginTest {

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

        // Создаем объект LoginPage
        loginPage = new LoginPage(page);
    }

    @AfterEach
    void tearDown() {
        browser.close();
        playwright.close();
    }

    @Test
    void successfulLogin() {
        // ⭐ Используем метод из LoginPage вместо локаторов
        loginPage.login("standard_user", "secret_sauce");

        // Проверяем, что попали на страницу товаров
        assertThat(page).hasURL("https://www.saucedemo.com/inventory.html");
        assertThat(page.locator(".title")).containsText("Products");
    }

    @Test
    void negativeLogin() {
        // ⭐ Используем метод из LoginPage
        loginPage.login("standard_user", "wrong_password");

        // Получаем элемент ошибки из LoginPage и проверяем его
        Locator error = loginPage.getErrorMessage();
        assertThat(error).isVisible();
        assertThat(error).containsText("Username and password do not match");
    }
}