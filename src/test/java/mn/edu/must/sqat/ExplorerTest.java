package mn.edu.must.sqat;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static mn.edu.must.sqat.GumballMachine.State.*;

/** Enumerates all 3 * sum(4^d, d=0..5) = 4095 runs using iterative deepening. */
class ExplorerTest {
    private static final String[] EVENTS = {"insertCoin", "ejectCoin", "turnCrank", "refill(2)"};
    private static final int[] INITIAL_STOCKS = {0, 1, 3};

    private static void apply(GumballMachine m, int event) {
        switch (event) {
            case 0 -> m.insertCoin();
            case 1 -> m.ejectCoin();
            case 2 -> m.turnCrank();
            case 3 -> m.refill(2);
            default -> throw new IllegalArgumentException("Unknown event " + event);
        }
    }

    private static String invariantFailure(GumballMachine m) {
        if (m.getGumballs() < 0) return "I1: gumballs < 0";
        if ((m.getState() == SOLD_OUT) != (m.getGumballs() == 0))
            return "I2: SOLD_OUT <=> gumballs == 0";
        if (m.hasCoin() != (m.getState() == READY))
            return "I3: hasCoin <=> READY";
        return null;
    }

    private static String sequenceName(int[] events) {
        StringBuilder s = new StringBuilder("[");
        for (int i = 0; i < events.length; i++) {
            if (i > 0) s.append(", ");
            s.append(EVENTS[events[i]]);
        }
        return s.append("]").toString();
    }

    @Test void allSequencesDepthZeroThroughFive_preserveInvariants() {
        long checked = 0;
        long violations = 0;
        String shortest = "NONE";

        // Increasing depth guarantees that the first counterexample is shortest.
        for (int depth = 0; depth <= 5; depth++) {
            int sequencesAtDepth = 1 << (2 * depth); // 4^depth
            for (int initial : INITIAL_STOCKS) {
                for (int encoding = 0; encoding < sequencesAtDepth; encoding++) {
                    int[] seq = new int[depth];
                    int code = encoding;
                    for (int j = depth - 1; j >= 0; j--) {
                        seq[j] = code % EVENTS.length;
                        code /= EVENTS.length;
                    }

                    GumballMachine m = new GumballMachine(initial);
                    String firstFailure = invariantFailure(m);
                    for (int event : seq) {
                        apply(m, event);
                        if (firstFailure == null) firstFailure = invariantFailure(m);
                    }
                    checked++; // one complete sequence, counted once even if several invariants fail
                    if (firstFailure != null) {
                        violations++;
                        if ("NONE".equals(shortest)) {
                            shortest = "initial=" + initial + "; sequence=" + sequenceName(seq)
                                    + "; invariant=" + firstFailure
                                    + "; finalState=" + m.getState()
                                    + "; gumballs=" + m.getGumballs()
                                    + "; hasCoin=" + m.hasCoin();
                        }
                    }
                }
            }
        }
        System.out.println("CHECKER_TOTAL=" + checked);
        System.out.println("CHECKER_VIOLATIONS=" + violations);
        System.out.println("SHORTEST_COUNTEREXAMPLE=" + shortest);
        assertEquals(4095, checked, "Must visit every sequence including empty sequences");
        assertEquals(0, violations, "One or more FSM invariants violated; " + shortest);
    }
}
