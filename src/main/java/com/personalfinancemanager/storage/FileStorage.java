package com.personalfinancemanager.storage;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.personalfinancemanager.model.Wallet;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Paths;

// Слой хранения: сохраняет кошелёк в JSON-файл и загружает его обратно (критерий 8).
public class FileStorage {

    // JavaTimeModule учит Jackson работать с LocalDate,
    // а WRITE_DATES_AS_TIMESTAMPS запрещает превращать даты в числа —
    // в файле будут читаемые строки вида "2026-11-29".
    // INDENT_OUTPUT включает красивые отступы в JSON.
    private final ObjectMapper mapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
            .enable(SerializationFeature.INDENT_OUTPUT);

    // Папка для хранения файлов: кросс-платформенный путь (работает и на Mac, и на Windows)
    private final String storageDir = System.getProperty("user.home") + "/.personalfinancemanager";

    public FileStorage() {
        // При создании хранилища сразу проверяем/создаём папку, если её нет
        try {
            Files.createDirectories(Paths.get(storageDir));
        } catch (Exception e) {
            System.out.println("Не удалось создать папку для хранения: " + e.getMessage());
        }
    }

    // Сохраняет кошелёк пользователя в файл: <login>.json (например, anna.json)
    public void save(Wallet wallet) {
        String fileName = wallet.getOwnerLogin() + ".json";
        File file = new File(storageDir, fileName);

        try {
            mapper.writeValue(file, wallet);
            System.out.println("[Storage] Кошелёк пользователя " + wallet.getOwnerLogin()
                    + " сохранён в " + file.getAbsolutePath());
        } catch (Exception e) {
            System.out.println("[Storage] Ошибка при сохранении: " + e.getMessage());
        }
    }

    // Загружает кошелёк по логину. Если файла нет — возвращает null.
    public Wallet load(String login) {
        String fileName = login + ".json";
        File file = new File(storageDir, fileName);

        if (!file.exists()) {
            return null;
        }

        try {
            Wallet wallet = mapper.readValue(file, Wallet.class);
            System.out.println("[Storage] Кошелёк пользователя " + login
                    + " загружен из " + file.getAbsolutePath());
            return wallet;
        } catch (Exception e) {
            System.out.println("[Storage] Ошибка при загрузке: " + e.getMessage());
            return null;
        }
    }
}
