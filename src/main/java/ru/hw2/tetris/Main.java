package ru.hw2.tetris;

import java.nio.file.Path;
import java.util.Random;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import ru.hw2.tetris.controller.GameController;
import ru.hw2.tetris.model.GameModel;
import ru.hw2.tetris.storage.ResultStorage;
import ru.hw2.tetris.storage.SoundPlayer;
import ru.hw2.tetris.view.GameView;

/** Точка входа JavaFX-приложения «Тетрис». */
public class Main extends Application {
    /** Файл результатов лежит в подкаталоге data рабочей папки приложения. */
    private static final Path RESULTS_FILE = Path.of("data", "results.txt");

    @Override
    public void start(Stage stage) {
        GameModel model = new GameModel(new Random());
        GameView view = new GameView();
        GameController controller = new GameController(model, view,
                new ResultStorage(RESULTS_FILE), new SoundPlayer());

        Scene scene = new Scene(view.root(), 560, 640);
        controller.attach(scene);

        stage.setTitle("Тетрис — ДЗ 2, вариант 9");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
