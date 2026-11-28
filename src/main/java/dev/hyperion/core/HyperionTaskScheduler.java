package dev.hyperion.core;

import dev.hyperion.config.HyperionConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public final class HyperionTaskScheduler {
    private static final Logger LOGGER = LoggerFactory.getLogger("HyperionScheduler");
    private static HyperionTaskScheduler instance;

    private final ExecutorService chunkAndLightPool;
    private final ExecutorService visibilityPool;

    private HyperionTaskScheduler() {
        int available = Runtime.getRuntime().availableProcessors();
        int configured = HyperionConfig.get().chunkWorkerThreads;
        int chunkWorkers = configured > 0
                ? Math.min(configured, Math.max(1, available - 1))
                : Math.max(2, Math.min(8, available - 2));

        AtomicInteger chunkIdx = new AtomicInteger(1);
        this.chunkAndLightPool = new ThreadPoolExecutor(
                chunkWorkers, chunkWorkers, 30L, TimeUnit.SECONDS,
                new LinkedBlockingQueue<>(4096),
                r -> {
                    Thread t = new Thread(r, "Hyperion-WorldWorker-" + chunkIdx.getAndIncrement());
                    t.setDaemon(true);
                    t.setPriority(Thread.NORM_PRIORITY - 1);
                    return t;
                },
                new ThreadPoolExecutor.CallerRunsPolicy()
        );

        AtomicInteger visIdx = new AtomicInteger(1);
        this.visibilityPool = Executors.newFixedThreadPool(
                Math.max(1, Math.min(2, available / 4)),
                r -> {
                    Thread t = new Thread(r, "Hyperion-VisWorker-" + visIdx.getAndIncrement());
                    t.setDaemon(true);
                    t.setPriority(Thread.MIN_PRIORITY + 1);
                    return t;
                }
        );

        LOGGER.info("Initialized HyperionTaskScheduler: worldWorkers={}", chunkWorkers);
    }

    public static synchronized HyperionTaskScheduler get() {
        if (instance == null) instance = new HyperionTaskScheduler();
        return instance;
    }

    public CompletableFuture<Void> submitWorldTask(Runnable task) {
        return CompletableFuture.runAsync(task, chunkAndLightPool);
    }

    public void submitVisibilityTask(Runnable task) {
        visibilityPool.execute(task);
    }

    public void shutdown() {
        chunkAndLightPool.shutdown();
        visibilityPool.shutdown();
    }
}