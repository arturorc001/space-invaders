package com.arturo.invaders;

import com.arturo.invaders.domain.Game;
import com.arturo.invaders.domain.GameConfig;
import com.arturo.invaders.domain.InputState;
import com.arturo.invaders.ui.GameLoop;
import com.arturo.invaders.ui.Renderer;
import com.arturo.invaders.ui.SpriteAtlas;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class App extends Application {

    private static final double DT = 1.0 / 60;

    @Override
    public void start(Stage stage) {
        GameConfig config = GameConfig.defaults();
        Canvas canvas = new Canvas(config.width(), config.height());

        Game game = new Game(config, new SeededRandomSource(System.nanoTime()), 0);
        Renderer renderer = new Renderer(canvas, config, new SpriteAtlas());
        GameLoop loop = new GameLoop(() -> game.update(DT, InputState.NONE), () -> renderer.render(game));

        stage.setTitle("Space Invaders");
        stage.setScene(new Scene(new StackPane(canvas)));
        stage.show();
        loop.start();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
