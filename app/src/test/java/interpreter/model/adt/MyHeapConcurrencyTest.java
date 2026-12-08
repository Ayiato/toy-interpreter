package interpreter.model.adt;

import static org.junit.jupiter.api.Assertions.*;

import interpreter.model.value.IntValue;
import java.util.concurrent.Executors;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

class MyHeapConcurrencyTest {

    @Test
    void concurrentAllocationsGetDistinctAddresses() {
        IHeap heap = new MyHeap();
        try (var executor = Executors.newFixedThreadPool(8)) {
            IntStream.range(0, 10_000).forEach(i ->
                    executor.submit(() -> heap.allocate(new IntValue(i))));
        }
        assertEquals(10_000, heap.getContent().size());
    }

    @Test
    void concurrentPrintsLoseNoValue() {
        IList<Integer> out = new MyList<>();
        try (var executor = Executors.newFixedThreadPool(8)) {
            IntStream.range(0, 10_000).forEach(i -> executor.submit(() -> out.add(i)));
        }
        assertEquals(10_000, out.size());
    }

    @Test
    void copyGivesAnIndependentDictionary() throws Exception {
        IDictionary<String, Integer> original = new MyDictionary<>();
        original.put("v", 1);
        IDictionary<String, Integer> copy = original.copy();
        copy.update("v", 2);
        assertEquals(1, original.lookup("v"));
        assertEquals(2, copy.lookup("v"));
    }
}