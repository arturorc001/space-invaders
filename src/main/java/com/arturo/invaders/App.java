package com.arturo.invaders;

import com.arturo.invaders.audio.SoundPlayer;
import com.arturo.invaders.domain.Game;
import com.arturo.invaders.domain.GameConfig;
import com.arturo.invaders.domain.GameEvent;
import com.arturo.invaders.persistence.HighScoreStore;
import com.arturo.invaders.ui.GameLoop;
import com.arturo.invaders.ui.InputHandler;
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

        HighScoreStore store = new HighScoreStore(HighScoreStore.defaultPath());
        Game game = new Game(config, new SeededRandomSource(System.nanoTime()), store.load());
        Renderer renderer = new Renderer(canvas, config, new SpriteAtlas());
        Scene scene = new Scene(new StackPane(canvas));
        InputHandler input = new InputHandler(scene, canvas, config);
        SoundPlayer sounds = new SoundPlayer();
        GameLoop loop = new GameLoop(() -> step(game, input, sounds, store), () -> renderer.render(game));

        stage.setTitle("Space Invaders");
        stage.setScene(scene);
        stage.show();
        loop.start();
    }

    private static void step(Game game, InputHandler input, SoundPlayer sounds, HighScoreStore store) {
        if (input.consumeMute()) {
            sounds.toggleMute();
        }
        game.update(DT, input.poll());
        for (GameEvent event : game.drainEvents()) {
            sounds.play(event);
            if (event instanceof GameEvent.GameOver) {
                store.save(game.highScore());
            }
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
