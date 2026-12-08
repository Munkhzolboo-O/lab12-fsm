package mn.edu.must.sqat;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static mn.edu.must.sqat.GumballMachine.State.*;

class ExplorerTest {

    private final String[] events = {
        "insertCoin", "ejectCoin", "turnCrank", "refill(2)"
    };

    private int checked = 0;
    private int violations = 0;
    private String first = null;

    @Test
    void exploreAllSequences() {
        for (int depth = 0; depth <= 5; depth++) {
            for (int initial : new int[]{0, 1, 3}) {
                explore(initial, new int[depth], 0);
            }
        }

        System.out.println("Checked sequences: " + checked);
        System.out.println("Violating sequences: " + violations);
        System.out.println("Shortest counterexample: " + first);

        assertEquals(4095, checked);
        assertEquals(0, violations, "Invariant violations found");
    }

    private void explore(int initial, int[] sequence, int pos) {
        if (pos < sequence.length) {
            for (int e = 0; e < events.length; e++) {
                sequence[pos] = e;
                explore(initial, sequence, pos + 1);
            }
            return;
        }

        GumballMachine m = new GumballMachine(initial);
        String path = "";

        for (int e : sequence) {
            if (!path.isEmpty()) path += " -> ";
            path += events[e];

            switch (e) {
                case 0: m.insertCoin(); break;
                case 1: m.ejectCoin(); break;
                case 2: m.turnCrank(); break;
                case 3: m.refill(2); break;
            }
        }

        checked++;

        String broken = "";
        if (m.getGumballs() < 0) broken += "I1 ";
        if ((m.getState() == SOLD_OUT) != (m.getGumballs() == 0))
            broken += "I2 ";
        if (m.hasCoin() != (m.getState() == READY))
            broken += "I3 ";

        if (!broken.isEmpty()) {
            violations++;
            if (first == null) {
                first = "initial=" + initial
                    + ", sequence=" + path
                    + ", violated=" + broken;
            }
        }
    }
}
