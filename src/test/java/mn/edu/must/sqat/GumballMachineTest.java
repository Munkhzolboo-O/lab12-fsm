package mn.edu.must.sqat;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static mn.edu.must.sqat.GumballMachine.State.*;

class GumballMachineTest {

    private GumballMachine ready(int n) {
        GumballMachine m = new GumballMachine(n);
        m.insertCoin();
        return m;
    }

    private void check(GumballMachine m,
                       GumballMachine.State state,
                       int balls, int dispensed) {
        assertEquals(state, m.getState());
        assertEquals(balls, m.getGumballs());
        assertEquals(dispensed, m.getDispensed());
    }

    @Test
    void initial_idle() {
        check(new GumballMachine(3), IDLE, 3, 0);
    }

    @Test
    void initial_soldOut() {
        check(new GumballMachine(0), SOLD_OUT, 0, 0);
    }

    @Test
    void idle_insertCoin_ready() {
        GumballMachine m = new GumballMachine(3);
        assertTrue(m.insertCoin());
        check(m, READY, 3, 0);
    }

    @Test
    void idle_ejectCoin_idle() {
        GumballMachine m = new GumballMachine(3);
        assertFalse(m.ejectCoin());
        check(m, IDLE, 3, 0);
    }

    @Test
    void idle_turnCrank_idle() {
        GumballMachine m = new GumballMachine(3);
        assertFalse(m.turnCrank());
        check(m, IDLE, 3, 0);
    }

    @Test
    void idle_refill_idle() {
        GumballMachine m = new GumballMachine(3);
        assertTrue(m.refill(2));
        check(m, IDLE, 5, 0);
    }

    @Test
    void ready_insertCoin_ready() {
        GumballMachine m = ready(3);
        assertFalse(m.insertCoin());
        check(m, READY, 3, 0);
    }

    @Test
    void ready_ejectCoin_idle() {
        GumballMachine m = ready(3);
        assertTrue(m.ejectCoin());
        check(m, IDLE, 3, 0);
    }

    @Test
    void ready_turnCrank_idle() {
        GumballMachine m = ready(3);
        assertTrue(m.turnCrank());
        check(m, IDLE, 2, 1);
    }

    @Test
    void ready_turnCrank_soldOut() {
        GumballMachine m = ready(1);
        assertTrue(m.turnCrank());
        check(m, SOLD_OUT, 0, 1);
    }

    @Test
    void ready_refill_ready() {
        GumballMachine m = ready(3);
        assertTrue(m.refill(2));
        check(m, READY, 5, 0);
    }

    @Test
    void soldOut_insertCoin_soldOut() {
        GumballMachine m = new GumballMachine(0);
        assertFalse(m.insertCoin());
        check(m, SOLD_OUT, 0, 0);
    }

    @Test
    void soldOut_ejectCoin_soldOut() {
        GumballMachine m = new GumballMachine(0);
        assertFalse(m.ejectCoin());
        check(m, SOLD_OUT, 0, 0);
    }

    @Test
    void soldOut_turnCrank_soldOut() {
        GumballMachine m = new GumballMachine(0);
        assertFalse(m.turnCrank());
        check(m, SOLD_OUT, 0, 0);
    }

    @Test
    void soldOut_refill_idle() {
        GumballMachine m = new GumballMachine(0);
        assertTrue(m.refill(2));
        check(m, IDLE, 2, 0);
    }

    @Test
    void regression_lastGumballClearsCoin() {
        GumballMachine m = new GumballMachine(1);

        assertTrue(m.insertCoin());
        assertTrue(m.turnCrank());

        check(m, SOLD_OUT, 0, 1);
        assertFalse(m.hasCoin(), "SOLD_OUT must not hold a coin");
    }
}
