package interpreter.model.stmt;

import static org.junit.jupiter.api.Assertions.*;

import interpreter.exceptions.MyException;
import interpreter.exceptions.TypeCheckException;
import interpreter.model.adt.IDictionary;
import interpreter.model.adt.MyDictionary;
import interpreter.model.exp.IExp;
import interpreter.model.exp.ValueExp;
import interpreter.model.exp.VarExp;
import interpreter.model.type.BoolType;
import interpreter.model.type.IType;
import interpreter.model.type.IntType;
import interpreter.model.type.RefType;
import interpreter.model.type.StringType;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IntValue;
import interpreter.model.value.StringValue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class StmtTypeCheckTest {
    private IDictionary<String, IType> typeEnv;

    @BeforeEach
    void setUp() {
        typeEnv = new MyDictionary<>();
    }

    private static IExp num(int n) {
        return new ValueExp(new IntValue(n));
    }

    private static IExp bool(boolean b) {
        return new ValueExp(new BoolValue(b));
    }

    @Test
    void declarationAddsTheVariable() throws MyException {
        new VarDeclStmt("v", new IntType()).typecheck(typeEnv);
        assertEquals(new IntType(), typeEnv.lookup("v"));
    }

    @Test
    void declaringTwiceIsRejected() throws MyException {
        new VarDeclStmt("v", new IntType()).typecheck(typeEnv);
        assertThrows(TypeCheckException.class,
                () -> new VarDeclStmt("v", new BoolType()).typecheck(typeEnv));
    }

    @Test
    void assignmentWithTheRightTypeIsAccepted() {
        IStmt prg = new CompStmt(new VarDeclStmt("v", new IntType()), new AssignStmt("v", num(2)));
        assertDoesNotThrow(() -> prg.typecheck(typeEnv));
    }

    @Test
    void assignmentWithTheWrongTypeIsRejected() {
        IStmt prg = new CompStmt(new VarDeclStmt("v", new IntType()), new AssignStmt("v", bool(true)));
        assertThrows(TypeCheckException.class, () -> prg.typecheck(typeEnv));
    }

    @Test
    void assignmentToAnUndeclaredVariableIsRejected() {
        assertThrows(TypeCheckException.class, () -> new AssignStmt("x", num(1)).typecheck(typeEnv));
    }

    @Test
    void ifConditionMustBeBoolean() {
        IStmt prg = new IfStmt(num(1), new NopStmt(), new NopStmt());
        assertThrows(TypeCheckException.class, () -> prg.typecheck(typeEnv));
    }

    @Test
    void variableDeclaredInsideIfIsUnknownAfterIt() {
        IStmt prg = new CompStmt(
                new IfStmt(bool(true), new VarDeclStmt("x", new IntType()), new VarDeclStmt("x", new IntType())),
                new PrintStmt(new VarExp("x")));
        assertThrows(TypeCheckException.class, () -> prg.typecheck(typeEnv));
    }

    @Test
    void whileConditionMustBeBoolean() {
        IStmt prg = new WhileStmt(num(1), new NopStmt());
        assertThrows(TypeCheckException.class, () -> prg.typecheck(typeEnv));
    }

    @Test
    void variableDeclaredInsideForkIsUnknownAfterIt() {
        IStmt prg = new CompStmt(
                new ForkStmt(new VarDeclStmt("x", new IntType())),
                new PrintStmt(new VarExp("x")));
        assertThrows(TypeCheckException.class, () -> prg.typecheck(typeEnv));
    }

    @Test
    void newWithTheRightTypeIsAccepted() {
        IStmt prg = new CompStmt(new VarDeclStmt("r", new RefType(new IntType())), new NewStmt("r", num(20)));
        assertDoesNotThrow(() -> prg.typecheck(typeEnv));
    }

    @Test
    void newWithTheWrongTypeIsRejected() {
        IStmt prg = new CompStmt(new VarDeclStmt("r", new RefType(new IntType())), new NewStmt("r", bool(true)));
        assertThrows(TypeCheckException.class, () -> prg.typecheck(typeEnv));
    }

    @Test
    void writeHeapWithTheWrongTypeIsRejected() {
        IStmt prg = new CompStmt(new VarDeclStmt("r", new RefType(new IntType())), new WriteHeapStmt("r", bool(true)));
        assertThrows(TypeCheckException.class, () -> prg.typecheck(typeEnv));
    }

    @Test
    void openRFileNeedsAString() {
        assertThrows(TypeCheckException.class, () -> new OpenRFileStmt(num(1)).typecheck(typeEnv));
        assertDoesNotThrow(() -> new OpenRFileStmt(new ValueExp(new StringValue("test.in"))).typecheck(typeEnv));
    }

    @Test
    void readFileNeedsAnIntVariable() {
        IStmt prg = new CompStmt(new VarDeclStmt("b", new BoolType()),
                new ReadFileStmt(new ValueExp(new StringValue("test.in")), "b"));
        assertThrows(TypeCheckException.class, () -> prg.typecheck(typeEnv));
    }

    @Test
    void stringVariableCanHoldAFileName() throws MyException {
        new VarDeclStmt("f", new StringType()).typecheck(typeEnv);
        assertEquals(new StringType(), typeEnv.lookup("f"));
    }
}