package com.example.tests;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class ConfigReader {

    private static final Properties properties = new Properties();

    static {
        // Файл может отсутствовать (в CI) — это нормально, тогда берём из env
        try (InputStream input = ConfigReader.class.getClassLoader()
                .getResourceAsStream("config.properties")) {
            if (input != null) {
                properties.load(input);
            }
        } catch (IOException e) {
            // игнорируем: значения придут из переменных окружения
        }
    }

    public static String getProperty(String key) {
        // test.email -> TEST_EMAIL, test.password -> TEST_PASSWORD
        String envKey = key.replace('.', '_').toUpperCase();
        String env = System.getenv(envKey);
        if (env != null && !env.isEmpty()) {
            return env;
        }
        String val = properties.getProperty(key);
        if (val == null) {
            throw new RuntimeException("Нет значения для '" + key
                    + "' (ни в env " + envKey + ", ни в config.properties)");
        }
        return val;
    }
}