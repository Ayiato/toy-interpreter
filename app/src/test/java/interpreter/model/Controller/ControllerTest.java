package interpreter.model.Controller;

import static org.junit.jupiter.api.Assertions.*;

import interpreter.controller.Controller;
import interpreter.model.PrgState;
import interpreter.model.exp.ReadHeapExp;
import interpreter.model.exp.ValueExp;
import interpreter.model.exp.VarExp;
import interpreter.model.stmt.CompStmt;
import interpreter.model.stmt.ForkStmt;
import interpreter.model.stmt.IStmt;
import interpreter.model.stmt.NewStmt;
import interpreter.model.stmt.NopStmt;
import interpreter.model.stmt.PrintStmt;
import interpreter.model.stmt.VarDeclStmt;
import interpreter.model.type.IntType;
import interpreter.model.type.RefType;
import interpreter.model.value.IntValue;
import interpreter.model.value.RefValue;
import interpreter.repository.Repository;
import interpreter.view.Examples;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ControllerTest {
    @TempDir
    Path dir;

    private PrgState run(IStmt program) throws Exception {
        PrgState state = PrgState.of(program);
        new Controller(new Repository(state, dir.resolve("log.txt").toString()), false).allStep();
        return state;
    }

    @Test
    void removeCompletedPrgKeepsOnlyTheRunningStates() throws Exception {
        PrgState running = PrgState.of(new NopStmt());
        PrgState done = PrgState.of(new NopStmt());
        done.oneStep();
        Controller controller = new Controller(new Repository(running, dir.resolve("log.txt").toString()), false);
        assertEquals(List.of(running), controller.removeCompletedPrg(List.of(running, done)));
    }

    @Test
    void example1PrintsTwo() throws Exception {
        PrgState state = run(Examples.EX1);
        assertTrue(state.getExeStack().isEmpty());
        assertEquals(new IntValue(2), state.getOut().get(0));
    }

    @Test
    void example2PrintsEighteen() throws Exception {
        PrgState state = run(Examples.EX2);
        assertTrue(state.getExeStack().isEmpty());
        assertEquals(new IntValue(18), state.getOut().get(0));
    }

    @Test
    void example3PrintsTwo() throws Exception {
        PrgState state = run(Examples.EX3);
        assertTrue(state.getExeStack().isEmpty());
        assertEquals(new IntValue(2), state.getOut().get(0));
    }

    @Test
    void logFileContainsTheFourSectionsInOrder() throws Exception {
        run(Examples.EX1);
        String log = Files.readString(dir.resolve("log.txt"));
        int a = log.indexOf("ExeStack:"), b = log.indexOf("SymTable:"),
                c = log.indexOf("Out:"), d = log.indexOf("FileTable:");
        assertTrue(0 <= a && a < b && b < c && c < d);
    }

    @Test
    void fileExampleReadsBothNumbersAndClosesTheFile() throws Exception {
        Path in = dir.resolve("test.in");
        Files.writeString(in, "15\n50\n");
        PrgState s = run(Examples.fileExample(in.toString()));
        assertEquals(new IntValue(15), s.getOut().get(0));
        assertEquals(new IntValue(50), s.getOut().get(1));
        assertTrue(s.getFileTable().toMap().isEmpty());
    }

    @Test
    void fileExampleWithEmptyFilePrintsZeros() throws Exception {
        Path in = dir.resolve("empty.in");
        Files.writeString(in, "");
        PrgState s = run(Examples.fileExample(in.toString()));
        assertEquals(new IntValue(0), s.getOut().get(0));
        assertEquals(new IntValue(0), s.getOut().get(1));
    }

    @Test
    void example5PrintsFive() throws Exception {
        assertEquals(new IntValue(5), run(Examples.EX5).getOut().get(0));
    }

    @Test
    void example6PrintsTheReferences() throws Exception {
        PrgState s = run(Examples.EX6);
        assertEquals(new RefValue(1, new IntType()), s.getOut().get(0));
        assertEquals(new RefValue(2, new RefType(new IntType())), s.getOut().get(1));
        assertEquals(Map.of(1, new IntValue(20), 2, new RefValue(1, new IntType())), s.getHeap().getContent());
    }

    @Test
    void example7Prints20And25() throws Exception {
        PrgState s = run(Examples.EX7);
        assertEquals(List.of(new IntValue(20), new IntValue(25)), s.getOut().toList());
    }

    @Test
    void example8Prints20And35() throws Exception {
        PrgState s = run(Examples.EX8);
        assertEquals(List.of(new IntValue(20), new IntValue(35)), s.getOut().toList());
        assertEquals(Map.of(1, new IntValue(30)), s.getHeap().getContent());
    }

    @Test
    void example9Prints20WithTheSafeCollector() throws Exception {
        assertEquals(List.of(new IntValue(20)), run(Examples.EX9).getOut().toList());
    }

    @Test
    void example10CountsDown() throws Exception {
        PrgState s = run(Examples.EX10);
        assertEquals(List.of(new IntValue(4), new IntValue(3), new IntValue(2), new IntValue(1), new IntValue(0)),
                s.getOut().toList());
    }

    @Test
    void example11GivesTheResultOfTheLab() throws Exception {
        PrgState main = PrgState.of(Examples.EX11);
        Repository repo = new Repository(main, dir.resolve("log.txt").toString());
        new Controller(repo, false).allStep();
        PrgState child = repo.getPrgList().getFirst();

        assertNotEquals(main.getId(), child.getId());
        assertEquals(new IntValue(10), main.getSymTable().lookup("v"));
        assertEquals(new IntValue(32), child.getSymTable().lookup("v"));
        assertEquals(new RefValue(1, new IntType()), child.getSymTable().lookup("a"));
        assertEquals(Map.of(1, new IntValue(30)), main.getHeap().getContent());
        assertEquals(List.of(new IntValue(10), new IntValue(30), new IntValue(30), new IntValue(32)),
                main.getOut().toList().stream().sorted(Comparator.comparing(Object::toString)).toList());
    }

    @Test
    void theCollectorKeepsALocationUsedOnlyByAChildThread() throws Exception {
        IStmt program = new CompStmt(new VarDeclStmt("a", new RefType(new IntType())),
                new CompStmt(new ForkStmt(new CompStmt(
                        new NewStmt("a", new ValueExp(new IntValue(5))),
                        new PrintStmt(new ReadHeapExp(new VarExp("a"))))),
                        new CompStmt(new NopStmt(), new CompStmt(new NopStmt(), new NopStmt()))));
        assertEquals(List.of(new IntValue(5)), run(program).getOut().toList());
    }

    @Test
    void theLogShowsTheIdOfEveryThread() throws Exception {
        run(Examples.EX11);
        String log = Files.readString(dir.resolve("log.txt"));
        assertEquals(2, log.lines().filter(line -> line.startsWith("Id: ")).distinct().count());
    }
}