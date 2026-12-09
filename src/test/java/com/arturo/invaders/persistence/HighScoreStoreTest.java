package com.arturo.invaders.persistence;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

class HighScoreStoreTest {

    @TempDir
    Path dir;

    private Path file() {
        return dir.resolve("sub").resolve("highscore.properties");
    }

    @Test
    void missingFileMeansZero() {
        assertThat(new HighScoreStore(file()).load()).isZero();
    }

    @Test
    void corruptValueMeansZero() throws IOException {
        Files.createDirectories(file().getParent());
        Files.writeString(file(), "highscore=abc\n");
        assertThat(new HighScoreStore(file()).load()).isZero();
    }

    @Test
    void garbageContentMeansZero() throws IOException {
        Files.createDirectories(file().getParent());
        Files.write(file(), new byte[] {0, 1, 2, (byte) 0xFF, '\\', 'u', 'z'});
        assertThat(new HighScoreStore(file()).load()).isZero();
    }

    @Test
    void negativeValueMeansZero() throws IOException {
        Files.createDirectories(file().getParent());
        Files.writeString(file(), "highscore=-5\n");
        assertThat(new HighScoreStore(file()).load()).isZero();
    }

    @Test
    void missingKeyMeansZero() throws IOException {
        Files.createDirectories(file().getParent());
        Files.writeString(file(), "other=7\n");
        assertThat(new HighScoreStore(file()).load()).isZero();
    }

    @Test
    void unreadablePathMeansZero() throws IOException {
        Files.createDirectories(file());
        assertThat(new HighScoreStore(file()).load()).isZero();
    }

    @Test
    void saveCreatesDirectoryAndReloads() {
        HighScoreStore store = new HighScoreStore(file());
        assertThat(store.save(250)).isTrue();
        assertThat(Files.exists(file())).isTrue();
        assertThat(new HighScoreStore(file()).load()).isEqualTo(250);
    }

    @Test
    void savesOnlyWhenItBeatsTheCurrentRecord() {
        HighScoreStore store = new HighScoreStore(file());
        store.save(300);
        assertThat(store.save(100)).isFalse();
        assertThat(store.save(300)).isFalse();
        assertThat(store.load()).isEqualTo(300);
        assertThat(store.save(301)).isTrue();
        assertThat(store.load()).isEqualTo(301);
    }

    @Test
    void failureToWriteDoesNotThrow() throws IOException {
        Path blocker = dir.resolve("blocker");
        Files.writeString(blocker, "x");
        HighScoreStore store = new HighScoreStore(blocker.resolve("highscore.properties"));
        assertThat(store.save(10)).isFalse();
    }

    @Test
    void defaultPathLivesInUserHome() {
        assertThat(HighScoreStore.defaultPath())
                .isEqualTo(Path.of(System.getProperty("user.home"), ".space-invaders", "highscore.properties"));
    }
}
