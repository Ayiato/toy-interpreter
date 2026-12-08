package interpreter.model.stmt;

import static org.junit.jupiter.api.Assertions.*;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.model.exp.RelOp;
import interpreter.model.exp.RelationalExp;
import interpreter.model.exp.ValueExp;
import interpreter.model.exp.VarExp;
import interpreter.model.type.IntType;
import interpreter.model.type.RefType;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IntValue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ExecuteReturnsEmptyTest {
    private PrgState state;

    @BeforeEach
    void setUp() throws MyException {
        state = PrgState.of(new NopStmt());
        state.getExeStack().pop();
    }

    @Test
    void theOldStatementsCreateNoThread() throws MyException {
        assertTrue(new NopStmt().execute(state).isEmpty());
        assertTrue(new VarDeclStmt("v", new IntType()).execute(state).isEmpty());
        assertTrue(new AssignStmt("v", new ValueExp(new IntValue(4))).execute(state).isEmpty());
        assertTrue(new PrintStmt(new VarExp("v")).execute(state).isEmpty());
        assertTrue(new CompStmt(new NopStmt(), new NopStmt()).execute(state).isEmpty());
        assertTrue(new IfStmt(new ValueExp(new BoolValue(true)), new NopStmt(), new NopStmt()).execute(state).isEmpty());
        assertTrue(new WhileStmt(new RelationalExp(RelOp.GT, new VarExp("v"), new ValueExp(new IntValue(0))),
                new NopStmt()).execute(state).isEmpty());
        assertTrue(new VarDeclStmt("r", new RefType(new IntType())).execute(state).isEmpty());
        assertTrue(new NewStmt("r", new ValueExp(new IntValue(20))).execute(state).isEmpty());
        assertTrue(new WriteHeapStmt("r", new ValueExp(new IntValue(30))).execute(state).isEmpty());
    }
}