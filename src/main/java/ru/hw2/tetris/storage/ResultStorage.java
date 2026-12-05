package ru.hw2.tetris.storage;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.function.Supplier;

/** Запись результата партии: одна строка в текстовый файл results.txt (UTF-8), с добавлением в конец. */
public final class ResultStorage {
    public static final String GAME_NAME = "Tetris";
    public static final String RESULT_GAME_OVER = "GameOver";

    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    private final Path file;
    private final Supplier<LocalDateTime> clock;

    public ResultStorage(Path file) {
        this(file, LocalDateTime::now);
    }

    /** Время берётся из clock в момент записи (в тестах можно подменить). */
    public ResultStorage(Path file, Supplier<LocalDateTime> clock) {
        this.file = file;
        this.clock = clock;
    }

    public Path file() {
        return file;
    }

    /** Формирует строку вида «21.10.2026 14:35 Score: 300 Game: Tetris Result: GameOver». */
    public String formatLine(int score, String result) {
        return FORMAT.format(clock.get()) + " Score: " + score + " Game: " + GAME_NAME + " Result: " + result;
    }

    /**
     * Добавляет одну строку в конец файла. Если файла или каталога нет — создаёт.
     * При ошибке бросает IOException (вызывающий код показывает сообщение пользователю).
     */
    public void append(int score, String result) throws IOException {
        Path parent = file.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        String line = formatLine(score, result) + System.lineSeparator();
        Files.writeString(file, line, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }
}
