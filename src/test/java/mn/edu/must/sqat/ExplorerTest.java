package mn.edu.must.sqat;

import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static mn.edu.must.sqat.GumballMachine.State.*;

class ExplorerTest {

    private final String[] events = {
        "insertCoin", "ejectCoin", "turnCrank", "refill(2)"
    };

    private void apply(GumballMachine m, int event) {
        switch (event) {
            case 0 -> m.insertCoin();
            case 1 -> m.ejectCoin();
            case 2 -> m.turnCrank();
            case 3 -> m.refill(2);
        }
    }

    private List<String> checkInvariants(GumballMachine m) {
        List<String> broken = new ArrayList<>();

        if (m.getGumballs() < 0)
            broken.add("I1");

        if ((m.getState() == SOLD_OUT) != (m.getGumballs() == 0))
            broken.add("I2");

        if (m.hasCoin() != (m.getState() == READY))
            broken.add("I3");

        return broken;
    }

    @Test
    void exploreAllSequences() {
        int checked = 0;
        int violations = 0;
        String firstCounterexample = null;

        for (int depth = 0; depth <= 5; depth++) {
            for (int initial : new int[]{0, 1, 3}) {
                int combinations = (int) Math.pow(4, depth);

                for (int code = 0; code < combinations; code++) {
                    GumballMachine m = new GumballMachine(initial);
                    List<String> sequence = new ArrayList<>();
                    int value = code;

                    for (int step = 0; step < depth; step++) {
                        int event = value % 4;
                        value /= 4;

                        sequence.add(events[event]);
                        apply(m, event);
                    }

                    checked++;
                    List<String> broken = checkInvariants(m);

                    if (!broken.isEmpty()) {
                        violations++;

                        if (firstCounterexample == null) {
                            firstCounterexample =
                                "Initial gumballs: " + initial +
                                "\nDepth: " + depth +
                                "\nSequence: " + sequence +
                                "\nBroken invariants: " + broken +
                                "\nState: " + m.getState() +
                                "\nGumballs: " + m.getGumballs() +
                                "\nHas coin: " + m.hasCoin();
                        }
                    }
                }
            }
        }

        System.out.println("Checked sequences: " + checked);
        System.out.println("Violating sequences: " + violations);
        System.out.println("Shortest counterexample:");

        System.out.println(
            firstCounterexample == null
                ? "None"
                : firstCounterexample
        );

        assertEquals(4095, checked);
        assertEquals(0, violations, "Invariant violation detected");
    }
}