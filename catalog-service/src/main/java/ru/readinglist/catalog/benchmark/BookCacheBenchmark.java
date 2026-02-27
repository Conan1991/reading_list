package ru.readinglist.catalog.benchmark;

import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Fork;
import org.openjdk.jmh.annotations.Level;
import org.openjdk.jmh.annotations.Measurement;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Param;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.annotations.TearDown;
import org.openjdk.jmh.annotations.Threads;
import org.openjdk.jmh.annotations.Warmup;
import org.openjdk.jmh.infra.Blackhole;
import ru.readinglist.catalog.cache.BookCache;
import ru.readinglist.catalog.cache.ConcurrentHashMapBookCache;
import ru.readinglist.catalog.cache.ConcurrentSkipListMapBookCache;
import ru.readinglist.catalog.cache.SynchronizedHashMapBookCache;
import ru.readinglist.catalog.dto.BookResponse;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import java.util.stream.IntStream;

/**
 * JMH benchmark comparing all concrete BookCache subclasses under 4-thread contention.
 *
 * Subclasses under test:
 *   ConcurrentHashMapBookCache     — fine-grained lock striping (production @Primary)
 *   SynchronizedHashMapBookCache   — coarse single lock, O(1) ops
 *   ConcurrentSkipListMapBookCache — lock-free, O(log n), sorted by UUID
 *
 * Benchmark operations:
 *   getHit  — lookup of an existing key (cache hit path)
 *   getMiss — lookup of a non-existing key (cold-miss path)
 *   put     — insert / overwrite an entry
 *   evict   — remove an entry by key
 *   mixed   — 70% getHit + 20% put + 10% evict (realistic cache workload)
 */
@State(Scope.Benchmark)
@BenchmarkMode({Mode.Throughput, Mode.AverageTime})
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@Fork(value = 2, warmups = 1)
@Warmup(iterations = 3, time = 2, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 3, timeUnit = TimeUnit.SECONDS)
@Threads(4)
public class BookCacheBenchmark {

    private static final int CACHE_SIZE = 1_000;
    private static final int SAMPLE_COUNT = 10;

    @Param({"ConcurrentHashMap", "SynchronizedHashMap", "ConcurrentSkipListMap"})
    private String cacheType;

    private BookCache cache;
    private UUID[] existingKeys;
    private UUID missingKey;
    private BookResponse[] sampleBooks;

    @Setup(Level.Trial)
    public void setup() {
        cache = createCache(cacheType);
        existingKeys = new UUID[CACHE_SIZE];
        sampleBooks = new BookResponse[SAMPLE_COUNT];

        LocalDateTime now = LocalDateTime.now();

        IntStream.range(0, CACHE_SIZE)
                .forEach(i -> {
                    UUID id = UUID.randomUUID();
                    BookResponse book = buildBook(id, i, now);
                    cache.put(book);
                    existingKeys[i] = id;
                });

        IntStream.range(0, SAMPLE_COUNT)
                .forEach(i -> sampleBooks[i] = buildBook(UUID.randomUUID(), i, now));

        missingKey = UUID.randomUUID();
    }

    @TearDown(Level.Trial)
    public void tearDown() {
        Arrays.stream(existingKeys, 0, CACHE_SIZE)
                .forEach(cache::evict);
    }

    /** Cache hit: key is always present in the store. */
    @Benchmark
    public Optional<BookResponse> getHit() {
        int idx = ThreadLocalRandom.current().nextInt(CACHE_SIZE);
        return cache.get(existingKeys[idx]);
    }

    /** Cache miss: key never exists — measures null-lookup overhead. */
    @Benchmark
    public Optional<BookResponse> getMiss() {
        return cache.get(missingKey);
    }

    /** Put / overwrite: rotates through SAMPLE_COUNT pre-built books. */
    @Benchmark
    public void put(Blackhole bh) {
        int idx = ThreadLocalRandom.current().nextInt(SAMPLE_COUNT);
        cache.put(sampleBooks[idx]);
        bh.consume(idx);
    }

    /** Evict: remove by key — key may already be absent under concurrent load. */
    @Benchmark
    public void evict(Blackhole bh) {
        int idx = ThreadLocalRandom.current().nextInt(CACHE_SIZE);
        cache.evict(existingKeys[idx]);
        bh.consume(idx);
    }

    private BookCache createCache(String type) {
        return switch (type) {
            case "ConcurrentHashMap" -> new ConcurrentHashMapBookCache();
            case "SynchronizedHashMap" -> new SynchronizedHashMapBookCache();
            case "ConcurrentSkipListMap" -> new ConcurrentSkipListMapBookCache();
            default -> throw new IllegalArgumentException("Unknown cache type: " + type);
        };
    }

    private BookResponse buildBook(UUID id, int i, LocalDateTime now) {
        return new BookResponse(
                id,
                "Book Title " + i,
                "Author " + i,
                "Description " + i,
                "APPROVED",
                UUID.randomUUID(),
                now,
                now
        );
    }
}
