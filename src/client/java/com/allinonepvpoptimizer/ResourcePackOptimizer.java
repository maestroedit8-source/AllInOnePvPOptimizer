package com.allinonepvpoptimizer;

import java.util.concurrent.CompletableFuture;

/** Narrow in-flight reload deduplication; it never cancels or skips a pack-content reload. */
public final class ResourcePackOptimizer {
    private ResourcePackOptimizer() {
    }

    public static boolean shouldReuseInFlightReload(CompletableFuture<Void> reload) {
        return AllInOnePvPOptimizerClient.isModuleEnabled("resourcePackOptimizer") && reload != null;
    }
}
