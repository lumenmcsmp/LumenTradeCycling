package dev.lumenmc.tradecycling;

/**
 * One reroll at a time: the next one is only sent after the server's answer to the last has arrived (a new offers
 * object) and the minimum pause has passed. Without this, on a slow connection a second reroll was already on its way
 * when the wanted trade showed up, and replaced it.
 */
final class RerollGate {
    private final long minPauseMs;
    private final long timeoutMs;
    private Object offersWhenSent;
    private long sentAtMs;

    RerollGate(long minPauseMs, long timeoutMs) {
        this.minPauseMs = minPauseMs;
        this.timeoutMs = timeoutMs;
    }

    void reset() {
        offersWhenSent = null;
    }

    void sent(Object offers, long nowMs) {
        offersWhenSent = offers;
        sentAtMs = nowMs;
    }

    boolean maySend(Object currentOffers, long nowMs) {
        return offersWhenSent == null || currentOffers != offersWhenSent && nowMs - sentAtMs >= minPauseMs;
    }

    /** True when the server never answered the last reroll. */
    boolean timedOut(Object currentOffers, long nowMs) {
        return offersWhenSent != null && currentOffers == offersWhenSent && nowMs - sentAtMs >= timeoutMs;
    }
}
