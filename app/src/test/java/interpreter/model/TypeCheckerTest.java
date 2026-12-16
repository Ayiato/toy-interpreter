package interpreter.model;
import static org.junit.jupiter.api.Assertions.*;

import interpreter.exceptions.TypeCheckException;
import interpreter.model.adt.MyDictionary;
import interpreter.model.stmt.IStmt;
import interpreter.view.Examples;
import org.junit.jupiter.api.Test;

import java.util.List;

class TypeCheckerTest {
    @Test
    void allGoodExamplesPassTheTypeChecker() {
        List<IStmt> good = List.of(Examples.EX1, Examples.EX2, Examples.EX3, Examples.EX4,
                Examples.EX5, Examples.EX6, Examples.EX7, Examples.EX8, Examples.EX9,
                Examples.EX10, Examples.EX11);
        for (IStmt program : good)
            assertDoesNotThrow(() -> program.typecheck(new MyDictionary<>()), program.toString());
    }

    @Test
    void assigningABoolToAnIntIsRejected() {
        assertThrows(TypeCheckException.class, () -> Examples.EX12.typecheck(new MyDictionary<>()));
    }

    @Test
    void usingAVariableFromInsideAnIfIsRejected() {
        assertThrows(TypeCheckException.class, () -> Examples.EX13.typecheck(new MyDictionary<>()));
    }
}