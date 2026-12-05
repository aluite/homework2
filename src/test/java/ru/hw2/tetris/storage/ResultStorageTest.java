package ru.hw2.tetris.storage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ResultStorageTest {

    private static final LocalDateTime T = LocalDateTime.of(2026, 10, 21, 14, 35, 59);

    @Test
    void lineHasRequiredFormat(@TempDir Path dir) {
        ResultStorage s = new ResultStorage(dir.resolve("results.txt"), () -> T);
        assertEquals("21.10.2026 14:35 Score: 300 Game: Tetris Result: GameOver", s.formatLine(300, "GameOver"));
    }

    @Test
    void missingFileAndDirectoryAreCreated(@TempDir Path dir) throws IOException {
        Path file = dir.resolve("data").resolve("results.txt");
        ResultStorage s = new ResultStorage(file, () -> T);
        s.append(100, "GameOver");
        assertTrue(Files.exists(file));
        assertEquals(1, Files.readAllLines(file, StandardCharsets.UTF_8).size());
    }

    @Test
    void twoGamesGiveTwoLinesAndOldContentIsKept(@TempDir Path dir) throws IOException {
        Path file = dir.resolve("results.txt");
        Files.writeString(file, "старая запись" + System.lineSeparator(), StandardCharsets.UTF_8);
        ResultStorage s = new ResultStorage(file, () -> T);
        s.append(200, "GameOver");
        s.append(0, "GameOver");
        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        assertEquals(3, lines.size());
        assertEquals("старая запись", lines.get(0));
        assertTrue(lines.get(1).endsWith("Score: 200 Game: Tetris Result: GameOver"));
        assertTrue(lines.get(2).endsWith("Score: 0 Game: Tetris Result: GameOver"));
    }

    @Test
    void timeIsTakenFromClockAtWriteMoment(@TempDir Path dir) throws IOException {
        LocalDateTime[] now = {T};
        ResultStorage s = new ResultStorage(dir.resolve("results.txt"), () -> now[0]);
        s.append(1, "GameOver");
        now[0] = T.plusMinutes(7);
        s.append(2, "GameOver");
        List<String> lines = Files.readAllLines(dir.resolve("results.txt"), StandardCharsets.UTF_8);
        assertTrue(lines.get(0).startsWith("21.10.2026 14:35 "));
        assertTrue(lines.get(1).startsWith("21.10.2026 14:42 "));
    }

    @Test
    void writeErrorIsReportedAsException(@TempDir Path dir) throws IOException {
        Path blocker = dir.resolve("data");
        Files.writeString(blocker, "я файл, а не каталог"); // вместо каталога data — файл
        ResultStorage s = new ResultStorage(blocker.resolve("results.txt"), () -> T);
        assertThrows(IOException.class, () -> s.append(100, "GameOver"));
    }
}
