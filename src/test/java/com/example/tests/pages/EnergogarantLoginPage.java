package com.example.tests.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.TimeoutError;

public class EnergogarantLoginPage {

    private final Page page;

    // :visible — берём только видимый (desktop) экземпляр, не скрытый mobile
    private final String HEADER_LOGIN_BUTTON = "button:has-text(\"Войти\"):visible";
    private final String LK_TYPE_BUTTON      = "button:has-text(\"ЕДИНЫЙ ЛК\"):visible";
    private final String SUBMIT_BUTTON       = "input[type=\"submit\"][value=\"Войти\"]";
    private final String ERROR_MESSAGE       = "[class*=\"error\"]";
    private final String USER_NAME_IN_HEADER = "span.flex-grow.truncate.text-red";

    public EnergogarantLoginPage(Page page) {
        this.page = page;
    }

    // Закрываем попап региона и cookie, если они перекрывают шапку
    private void dismissPopups() {
        String[] texts = {"Да, верно", "ОК"};
        for (String t : texts) {
            Locator b = page.locator("button:has-text(\"" + t + "\"):visible").first();
            if (b.isVisible()) {
                try {
                    b.click(new Locator.ClickOptions().setTimeout(2000));
                } catch (TimeoutError ignored) { }
            }
        }
    }

    public void openLoginModal() {
        dismissPopups();
        page.locator(HEADER_LOGIN_BUTTON).first().click();
        page.locator(LK_TYPE_BUTTON).first().waitFor();
    }

    public void selectUnifiedLK() {
        page.locator(LK_TYPE_BUTTON).first().click();
        page.getByText("Вход в Личный кабинет").first().waitFor();
        page.waitForTimeout(500);
        // убираем остаточную модалку выбора типа ЛК
        page.locator("nrg-sign-in-type-modal")
                .evaluateAll("els => els.forEach(el => el.remove())");
    }

    public void fillCredentials(String email, String password) {
        page.locator("input[name=\"email\"]:visible").first().fill(email);
        page.locator("input[name=\"password\"]:visible").first().fill(password);
    }

    public void clickSubmit() {
        Locator submit = page.locator(SUBMIT_BUTTON);
        try {
            submit.click(new Locator.ClickOptions().setTimeout(5000));
        } catch (TimeoutError e) {
            submit.evaluate("el => el.click()");
        }
    }

    public void login(String email, String password) {
        openLoginModal();
        selectUnifiedLK();
        fillCredentials(email, password);
        clickSubmit();
    }

    public Locator getErrorMessage() {
        return page.locator(ERROR_MESSAGE).first();
    }

    public boolean isUserLoggedIn() {
        return page.locator(USER_NAME_IN_HEADER).isVisible();
    }

    public boolean isOnPoliciesPage() {
        return page.url().contains("moi-polisy");
    }
}