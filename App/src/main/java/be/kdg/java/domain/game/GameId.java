package be.kdg.java.domain.game;

import java.util.concurrent.atomic.AtomicInteger;

public record GameId(int id) {
    private static final AtomicInteger COUNTER = new AtomicInteger(0);

    public static GameId getNextId() {
        return new GameId(COUNTER.incrementAndGet());
    }
}
