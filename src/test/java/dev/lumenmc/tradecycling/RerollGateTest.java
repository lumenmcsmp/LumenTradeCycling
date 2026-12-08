package dev.lumenmc.tradecycling;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class RerollGateTest {
    @Test
    void noSecondRerollBeforeTheServerAnswers() {
        RerollGate gate = new RerollGate(250, 5000);
        Object first = new Object();
        assertTrue(gate.maySend(first, 0));
        gate.sent(first, 0);
        assertFalse(gate.maySend(first, 300), "slow server: still the old offers");
        Object answer = new Object();
        assertFalse(gate.maySend(answer, 100), "minimum pause");
        assertTrue(gate.maySend(answer, 300));
    }

    @Test
    void silentServerTimesOut() {
        RerollGate gate = new RerollGate(250, 5000);
        Object offers = new Object();
        gate.sent(offers, 0);
        assertFalse(gate.timedOut(offers, 4999));
        assertTrue(gate.timedOut(offers, 5000));
        assertFalse(gate.timedOut(new Object(), 5000));
        gate.reset();
        assertFalse(gate.timedOut(offers, 6000));
    }
}
