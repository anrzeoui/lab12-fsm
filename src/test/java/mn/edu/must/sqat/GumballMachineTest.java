package mn.edu.must.sqat;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static mn.edu.must.sqat.GumballMachine.State.*;

/** One small, independent JUnit test for each required FSM transition. */
class GumballMachineTest {
    @Test void initial_positive_startsIdle() {
        GumballMachine m = new GumballMachine(3);
        assertEquals(IDLE, m.getState());
        assertFalse(m.hasCoin());
        assertEquals(3, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test void initial_zero_startsSoldOut() {
        GumballMachine m = new GumballMachine(0);
        assertEquals(SOLD_OUT, m.getState());
        assertFalse(m.hasCoin());
        assertEquals(0, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test void idle_insertCoin_toReady() {
        GumballMachine m = new GumballMachine(3);
        assertTrue(m.insertCoin());
        assertEquals(READY, m.getState());
        assertTrue(m.hasCoin());
        assertEquals(3, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test void idle_ejectCoin_ignored() {
        GumballMachine m = new GumballMachine(3);
        assertFalse(m.ejectCoin());
        assertEquals(IDLE, m.getState());
        assertFalse(m.hasCoin());
        assertEquals(3, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test void idle_turnCrank_ignored() {
        GumballMachine m = new GumballMachine(3);
        assertFalse(m.turnCrank());
        assertEquals(IDLE, m.getState());
        assertFalse(m.hasCoin());
        assertEquals(3, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test void idle_refillPositive_staysIdle() {
        GumballMachine m = new GumballMachine(2);
        assertTrue(m.refill(3));
        assertEquals(IDLE, m.getState());
        assertFalse(m.hasCoin());
        assertEquals(5, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test void ready_insertCoin_ignored() {
        GumballMachine m = new GumballMachine(3);
        assertTrue(m.insertCoin());
        assertFalse(m.insertCoin());
        assertEquals(READY, m.getState());
        assertTrue(m.hasCoin());
        assertEquals(3, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test void ready_ejectCoin_toIdle() {
        GumballMachine m = new GumballMachine(3);
        assertTrue(m.insertCoin());
        assertTrue(m.ejectCoin());
        assertEquals(IDLE, m.getState());
        assertFalse(m.hasCoin());
        assertEquals(3, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test void ready_turnCrank_nonlast_toIdle() {
        GumballMachine m = new GumballMachine(3);
        assertTrue(m.insertCoin());
        assertTrue(m.turnCrank());
        assertEquals(IDLE, m.getState());
        assertFalse(m.hasCoin());
        assertEquals(2, m.getGumballs());
        assertEquals(1, m.getDispensed());
    }

    @Test void ready_turnCrank_last_toSoldOut() {
        GumballMachine m = new GumballMachine(1);
        assertTrue(m.insertCoin());
        assertTrue(m.turnCrank());
        assertEquals(SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
        assertEquals(1, m.getDispensed());
        // A transition-only oracle: I3 (coin <=> READY) is tested by ExplorerTest.
    }

    @Test void ready_refillPositive_staysReady() {
        GumballMachine m = new GumballMachine(2);
        assertTrue(m.insertCoin());
        assertTrue(m.refill(2));
        assertEquals(READY, m.getState());
        assertTrue(m.hasCoin());
        assertEquals(4, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test void soldOut_insertCoin_ignored() {
        GumballMachine m = new GumballMachine(0);
        assertFalse(m.insertCoin());
        assertEquals(SOLD_OUT, m.getState());
        assertFalse(m.hasCoin());
        assertEquals(0, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test void soldOut_ejectCoin_ignored() {
        GumballMachine m = new GumballMachine(0);
        assertFalse(m.ejectCoin());
        assertEquals(SOLD_OUT, m.getState());
        assertFalse(m.hasCoin());
        assertEquals(0, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test void soldOut_turnCrank_ignored() {
        GumballMachine m = new GumballMachine(0);
        assertFalse(m.turnCrank());
        assertEquals(SOLD_OUT, m.getState());
        assertFalse(m.hasCoin());
        assertEquals(0, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test void soldOut_refillPositive_toIdle() {
        GumballMachine m = new GumballMachine(0);
        assertTrue(m.refill(2));
        assertEquals(IDLE, m.getState());
        assertFalse(m.hasCoin());
        assertEquals(2, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test void idle_refillNonPositive_ignored() {
        GumballMachine m = new GumballMachine(3);
        assertFalse(m.refill(0));
        assertFalse(m.refill(-2));
        assertEquals(IDLE, m.getState());
        assertEquals(3, m.getGumballs());
        assertFalse(m.hasCoin());
        assertEquals(0, m.getDispensed());
    }

    @Test void ready_refillNonPositive_ignored() {
        GumballMachine m = new GumballMachine(3);
        assertTrue(m.insertCoin());
        assertFalse(m.refill(0));
        assertFalse(m.refill(-2));
        assertEquals(READY, m.getState());
        assertEquals(3, m.getGumballs());
        assertTrue(m.hasCoin());
        assertEquals(0, m.getDispensed());
    }

    @Test void soldOut_refillNonPositive_ignored() {
        GumballMachine m = new GumballMachine(0);
        assertFalse(m.refill(0));
        assertFalse(m.refill(-2));
        assertEquals(SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
        assertFalse(m.hasCoin());
        assertEquals(0, m.getDispensed());
    }

    @Test void regression_lastGumball_insertCoin_turnCrank_clearsCoin() {
        GumballMachine m = new GumballMachine(1);
        assertTrue(m.insertCoin());
        assertTrue(m.turnCrank());
        assertEquals(SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
        assertEquals(1, m.getDispensed());
        assertFalse(m.hasCoin(), "I3: SOLD_OUT cannot still have a coin");
    }

}
