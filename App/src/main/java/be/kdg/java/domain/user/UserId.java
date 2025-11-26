package be.kdg.java.domain.user;

import java.util.concurrent.atomic.AtomicInteger;

public record UserId(int id) {
    private static final AtomicInteger COUNTER = new AtomicInteger(0);

    public static UserId getNextId() {
        return new UserId(COUNTER.incrementAndGet());
    }
}