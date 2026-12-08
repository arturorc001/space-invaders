package com.arturo.invaders.domain;

/** Eventos emitidos por el dominio en cada paso; ui/audio los consumen. */
public sealed interface GameEvent {

    record ShotFired() implements GameEvent {}

    record AlienHit(int row) implements GameEvent {}

    record PlayerHit() implements GameEvent {}

    record WaveCleared(int bonus) implements GameEvent {}

    record GameOver() implements GameEvent {}
}
