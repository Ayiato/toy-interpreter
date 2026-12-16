package interpreter.model.exp;

import static org.junit.jupiter.api.Assertions.*;

import interpreter.exceptions.MyException;
import interpreter.exceptions.TypeCheckException;
import interpreter.model.adt.IDictionary;
import interpreter.model.adt.MyDictionary;
import interpreter.model.type.BoolType;
import interpreter.model.type.IType;
import interpreter.model.type.IntType;
import interpreter.model.type.RefType;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IntValue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ExpTypeCheckTest {
    private IDictionary<String, IType> typeEnv;

    @BeforeEach
    void setUp() {
        typeEnv = new MyDictionary<>();
        typeEnv.put("v", new IntType());
        typeEnv.put("b", new BoolType());
        typeEnv.put("r", new RefType(new IntType()));
    }

    private static IExp num(int n) {
        return new ValueExp(new IntValue(n));
    }

    private static IExp bool(boolean b) {
        return new ValueExp(new BoolValue(b));
    }

    @Test
    void valuesAndVariablesHaveTheirTypes() throws MyException {
        assertEquals(new IntType(), num(2).typecheck(typeEnv));
        assertEquals(new BoolType(), bool(true).typecheck(typeEnv));
        assertEquals(new IntType(), new VarExp("v").typecheck(typeEnv));
    }

    @Test
    void anUndeclaredVariableIsRejected() {
        assertThrows(TypeCheckException.class, () -> new VarExp("x").typecheck(typeEnv));
    }

    @Test
    void arithmeticNeedsIntegers() throws MyException {
        assertEquals(new IntType(), new ArithExp(ArithOp.ADD, new VarExp("v"), num(1)).typecheck(typeEnv));
        assertThrows(TypeCheckException.class,
                () -> new ArithExp(ArithOp.ADD, bool(true), num(1)).typecheck(typeEnv));
    }

    @Test
    void logicNeedsBooleans() throws MyException {
        assertEquals(new BoolType(), new LogicExp(LogicOp.AND, new VarExp("b"), bool(false)).typecheck(typeEnv));
        assertThrows(TypeCheckException.class,
                () -> new LogicExp(LogicOp.OR, num(1), bool(true)).typecheck(typeEnv));
    }

    @Test
    void comparisonsNeedIntegersAndGiveABoolean() throws MyException {
        assertEquals(new BoolType(), new RelationalExp(RelOp.LT, new VarExp("v"), num(3)).typecheck(typeEnv));
        assertThrows(TypeCheckException.class,
                () -> new RelationalExp(RelOp.LT, bool(true), num(3)).typecheck(typeEnv));
    }

    @Test
    void readHeapGivesTheInnerType() throws MyException {
        assertEquals(new IntType(), new ReadHeapExp(new VarExp("r")).typecheck(typeEnv));
        assertThrows(TypeCheckException.class, () -> new ReadHeapExp(new VarExp("v")).typecheck(typeEnv));
    }
}