package ru.readinglist.catalog.benchmark;

import org.openjdk.jmh.results.format.ResultFormatType;
import org.openjdk.jmh.runner.Runner;
import org.openjdk.jmh.runner.RunnerException;
import org.openjdk.jmh.runner.options.Options;
import org.openjdk.jmh.runner.options.OptionsBuilder;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class BookCacheBenchmarkRunner {

    private static final String RESULT_FILE = "jmh-results/book-cache-benchmark.json";

    public static void main(String[] args) throws RunnerException {
        ensureResultDir();

        Options opt = new OptionsBuilder()
                .include(BookCacheBenchmark.class.getSimpleName())
                .resultFormat(ResultFormatType.JSON)
                .result(RESULT_FILE)
                .build();

        new Runner(opt).run();
    }

    private static void ensureResultDir() {
        try {
            Files.createDirectories(Path.of(RESULT_FILE).getParent());
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot create result directory", e);
        }
    }
}
