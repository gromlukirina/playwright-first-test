package com.example.tests;

import com.microsoft.playwright.*;

public class FirstTest {
    public static void main(String[] args) {
        // 1. Запускаем Playwright (менеджер браузеров)
        Playwright playwright = Playwright.create();

        // 2. Открываем браузер Chromium в видимом режиме
        Browser browser = playwright.chromium().launch(
                new BrowserType.LaunchOptions().setHeadless(false)
        );

        // 3. Создаем новую вкладку (страницу)
        Page page = browser.newPage();

        // 4. Переходим на сайт Playwright
        page.navigate("https://playwright.dev/");

        // 5. Получаем заголовок страницы
        String title = page.title();
        System.out.println("Заголовок страницы: " + title);

        // 6. Проверяем результат (как assert в ручном тестировании)
        if (title.contains("Playwright")) {
            System.out.println("✅ Тест пройден! Заголовок содержит 'Playwright'");
        } else {
            System.out.println("❌ Тест провален! Заголовок не содержит 'Playwright'");
        }

        // 7. Закрываем браузер
        browser.close();
        playwright.close();
    }
}