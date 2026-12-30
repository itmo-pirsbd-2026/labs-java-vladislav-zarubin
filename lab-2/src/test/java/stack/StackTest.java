package stack;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicIntegerArray;
import java.util.function.IntConsumer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

abstract class StackTest {
    private static final int THREADS = 8;
    private static final int PER_THREAD = 10_000;
    private static final int TOTAL = THREADS * PER_THREAD;

    private final Stack<Integer> stack;

    StackTest(Stack<Integer> stack) {
        this.stack = stack;
    }

    @Test
    void popsLastAddedElementFirst() {
        stack.push(10);
        stack.push(20);

        assertThat(stack.pop()).isEqualTo(20);
        assertThat(stack.pop()).isEqualTo(10);
        assertThat(stack.pop()).isNull();
    }

    @Test
    void peekLeavesTopElementInPlace() {
        assertThat(stack.peek()).isNull();
        stack.push(10);

        assertThat(stack.peek()).isEqualTo(10);
        assertThat(stack.pop()).isEqualTo(10);
    }

    @Test
    void rejectsNullWithoutChangingTheStack() {
        stack.push(10);
        assertThatNullPointerException().isThrownBy(() -> stack.push(null));
        assertThat(stack.pop()).isEqualTo(10);
    }

    @Test
    @Timeout(30)
    void concurrentPushesKeepEveryElement() throws Exception {
        runWorkers(id -> {
            int first = id * PER_THREAD;
            for (int i = 0; i < PER_THREAD; i++) {
                stack.push(first + i);
            }
        });

        AtomicIntegerArray counts = new AtomicIntegerArray(TOTAL);
        checkResult(counts, TOTAL);
    }

    @Test
    @Timeout(30)
    void concurrentPushesAndPopsReturnEveryElementOnce() throws Exception {
        AtomicIntegerArray counts = new AtomicIntegerArray(TOTAL);
        runWorkers(id -> {
            int first = id * PER_THREAD;
            for (int i = 0; i < PER_THREAD; i++) {
                stack.push(first + i);
                recordPop(counts);
            }
        });
        checkResult(counts, 0);
    }

    @Test
    @Timeout(30)
    void separatePushersAndPoppersKeepEveryElementOnce() throws Exception {
        AtomicIntegerArray counts = new AtomicIntegerArray(TOTAL);
        int pushers = THREADS / 2;
        int reserve = (THREADS - pushers) * PER_THREAD;
        for (int i = 0; i < reserve; i++) {
            stack.push(i);
        }

        runWorkers(id -> {
            if (id < pushers) {
                int first = reserve + id * PER_THREAD;
                for (int i = 0; i < PER_THREAD; i++) {
                    stack.push(first + i);
                }
            } else {
                for (int i = 0; i < PER_THREAD; i++) {
                    recordPop(counts);
                }
            }
        });

        checkResult(counts, pushers * PER_THREAD);
    }

    private void runWorkers(IntConsumer task) throws Exception {
        CyclicBarrier start = new CyclicBarrier(THREADS);
        List<Future<Void>> workers = new ArrayList<>();
        try (var pool = Executors.newFixedThreadPool(THREADS)) {
            for (int i = 0; i < THREADS; i++) {
                int id = i;
                workers.add(pool.submit(() -> {
                    start.await();
                    task.accept(id);
                    return null;
                }));
            }
            for (Future<Void> worker : workers) {
                worker.get();
            }
        }
    }

    private void recordPop(AtomicIntegerArray counts) {
        Integer value = stack.pop();
        assertThat(value).isNotNull();
        counts.incrementAndGet(value);
    }

    private void checkResult(AtomicIntegerArray counts, int remaining) {
        for (int i = 0; i < remaining; i++) {
            recordPop(counts);
        }
        for (int i = 0; i < TOTAL; i++) {
            assertThat(counts.get(i)).as("Число %d", i).isEqualTo(1);
        }
        assertThat(stack.pop()).isNull();
    }
}
