package interpreter.model;

import static org.junit.jupiter.api.Assertions.*;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.exp.ValueExp;
import interpreter.model.stmt.NopStmt;
import interpreter.model.stmt.PrintStmt;
import interpreter.model.value.IntValue;
import org.junit.jupiter.api.Test;

class PrgStateTest {

    @Test
    void idsAreDistinct() {
        PrgState a = PrgState.of(new NopStmt());
        PrgState b = PrgState.of(new NopStmt());
        assertNotEquals(a.getId(), b.getId());
    }

    @Test
    void isNotCompletedWhileTheStackHasStatements() throws MyException {
        PrgState state = PrgState.of(new PrintStmt(new ValueExp(new IntValue(7))));
        assertTrue(state.isNotCompleted());
        state.oneStep();
        assertFalse(state.isNotCompleted());
        assertEquals(new IntValue(7), state.getOut().get(0));
    }

    @Test
    void oneStepOnAnEmptyStackThrows() throws MyException {
        PrgState state = PrgState.of(new NopStmt());
        state.oneStep();
        assertThrows(StatementException.class, state::oneStep);
    }

    @Test
    void theIdIsPrintedFirst() {
        PrgState state = PrgState.of(new NopStmt());
        assertTrue(state.toString().startsWith("Id:"));
        assertTrue(state.toLogString().startsWith("Id: " + state.getId()));
    }
}