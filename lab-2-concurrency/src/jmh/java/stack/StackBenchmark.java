package stack;

import java.util.concurrent.TimeUnit;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Fork;
import org.openjdk.jmh.annotations.Measurement;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OperationsPerInvocation;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Param;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.annotations.Warmup;
import org.openjdk.jmh.infra.Blackhole;

@State(Scope.Benchmark)
@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.SECONDS)
@Fork(value = 2, jvmArgsAppend = {"-Xms512m", "-Xmx512m"})
@Warmup(iterations = 3, time = 500, timeUnit = TimeUnit.MILLISECONDS)
@Measurement(iterations = 5, time = 500, timeUnit = TimeUnit.MILLISECONDS)
public class StackBenchmark {
    @Param({"Synchronized", "Treiber"})
    public String implementation;

    private Stack<Integer> stack;

    @Setup
    public void setup() {
        if (implementation.equals("Treiber")) {
            stack = new TreiberStack<>();
        } else {
            stack = new SynchronizedStack<>();
        }
        stack.push(0);
    }

    @Benchmark
    @OperationsPerInvocation(2)
    public Integer pushPop() {
        stack.push(1);
        return stack.pop();
    }

    @Benchmark
    @OperationsPerInvocation(10)
    public Integer readMostly(Blackhole sink) {
        for (int i = 0; i < 8; i++) {
            sink.consume(stack.peek());
        }
        stack.push(1);
        return stack.pop();
    }
}
