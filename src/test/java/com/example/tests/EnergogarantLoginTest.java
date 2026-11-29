package com.example.tests;

import com.example.tests.pages.EnergogarantLoginPage;  // ⭐ Этот импорт нужен!
import com.microsoft.playwright.*;
import org.junit.jupiter.api.*;
import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import java.util.regex.Pattern;

public class EnergogarantLoginTest {

    Playwright playwright;
    Browser browser;
    Page page;
    EnergogarantLoginPage loginPage;

    @BeforeEach
    void setUp() {
        playwright = Playwright.create();
        boolean headless = Boolean.parseBoolean(
                System.getenv().getOrDefault("HEADLESS", "false"));
        browser = playwright.chromium().launch(
                new BrowserType.LaunchOptions().setHeadless(headless));

        page = browser.newPage();
        page.navigate(ConfigReader.getProperty("site.url"));
        loginPage = new EnergogarantLoginPage(page);
    }

    @AfterEach
    void tearDown() {
        browser.close();
        playwright.close();
    }

    @Test
    void loginModalOpensAndShowsLKSelection() {
        loginPage.openLoginModal();
        assertThat(page.locator("button:has-text(\"ЕДИНЫЙ ЛК\")")).isVisible();
    }

    @Test
    void loginWithWrongCredentials() {
        loginPage.login("test@example.com", "WrongPassword123");
        Locator error = loginPage.getErrorMessage();
        assertThat(error).isVisible();
    }

    @Test
    void successfulLogin() {
        String email = ConfigReader.getProperty("test.email");
        String password = ConfigReader.getProperty("test.password");

        loginPage.login(email, password);

        // ждём редирект в личный кабинет
        page.waitForURL("**/moi-polisy/**",
                new Page.WaitForURLOptions().setTimeout(15000));

        // доказательство входа: URL + заголовок страницы полисов
        assertThat(page).hasURL(Pattern.compile(".*moi-polisy.*"));
        assertThat(page.locator("h1:has-text(\"Мои полисы\")")).isVisible();
    }
}