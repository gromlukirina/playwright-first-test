package com.example.tests;

import com.example.tests.pages.EnergogarantLoginPage;  // ⭐ Этот импорт нужен!
import com.microsoft.playwright.*;
import org.junit.jupiter.api.*;
import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import java.util.regex.Pattern;
import io.qameta.allure.Description;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Step;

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
    @Description("Проверка успешного входа в личный кабинет Энергогарант")
    @Severity(SeverityLevel.CRITICAL)
    void successfulLogin() {
        String email = ConfigReader.getProperty("test.email");
        String password = ConfigReader.getProperty("test.password");

        enterCredentials(email, password);
        clickLoginButton();
        verifyDashboard();
    }

    @Step("Ввести логин и пароль")
    void enterCredentials(String email, String password) {
        loginPage.login(email, password);
    }

    @Step("Нажать кнопку 'Войти' и дождаться редиректа")
    void clickLoginButton() {
        page.waitForURL("**/moi-polisy/**",
                new Page.WaitForURLOptions().setTimeout(15000));
    }

    @Step("Проверить переход в личный кабинет")
    void verifyDashboard() {
        assertThat(page).hasURL(Pattern.compile(".*moi-polisy.*"));
        assertThat(page.locator("h1:has-text(\"Мои полисы\")")).isVisible();
    }
}