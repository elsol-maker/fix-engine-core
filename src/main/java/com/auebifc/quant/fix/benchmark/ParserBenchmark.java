package com.auebifc.quant.fix.benchmark;

import java.nio.ByteBuffer;
import java.util.concurrent.TimeUnit;

import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.runner.Runner;
import org.openjdk.jmh.runner.options.Options;
import org.openjdk.jmh.runner.options.OptionsBuilder;

import com.auebifc.quant.fix.engine.FixMessage;
import com.auebifc.quant.fix.engine.FixParser;

@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.MILLISECONDS)
@State(Scope.Benchmark)
public class ParserBenchmark {
    private ByteBuffer buffer;
    private FixMessage message;

    @Setup
    public void setup() {
        // \u0001 is the ASCII SOH character
        String fixMessage = "8=FIX.4.4\u00019=123\u000135=D\u000149=SENDER\u000156=TARGET\u000134=1\u000152=20200301-12:00:00.000\u00011=ACCOUNT\u000155=SYMBOL\u000154=1\u000138=100\u000140=1\u000115=USD\u000159=0\u000110=123\u0001";
        buffer = ByteBuffer.allocateDirect(fixMessage.length());
        for (char c : fixMessage.toCharArray()) {
            buffer.put((byte) c);
        }
        buffer.flip();
        message = new FixMessage();
    }

    @Benchmark
    public void parseBenchmark() {
        FixParser.parse(buffer, message);
    }

    // --- THE UNRESTRICTED BENCHMARK ---
    public static void main(String[] args) throws Exception {
        Options opt = new OptionsBuilder()
                .include(ParserBenchmark.class.getSimpleName())
                .warmupIterations(5)       // 5 full warmups to trigger C2 JIT compilation
                .measurementIterations(5)  // 5 full measurements for mathematical accuracy
                .forks(1)                  // Spawns a completely clean, isolated JVM
                .build();
        new Runner(opt).run();
    }
}