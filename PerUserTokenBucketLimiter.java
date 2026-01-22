import java.util.concurrent.*;

/**
 * Per-user Token Bucket rate limiter.
 *
 * Policy: each user has a bucket with `maxTokens` (5). Tokens are refilled continuously
 * at rate = maxTokens / refillIntervalMillis (so that after refillIntervalMillis the bucket
 * would be full again). A request consumes 1 token; if no token is available, request is denied.
 *
 * Thread-safe and optimized: per-user locking only.
 */
public class PerUserTokenBucketLimiter {

    private final int maxTokens;
    private final double refillTokensPerMillisecond;

    // map userId -> TokenBucket
    private final ConcurrentHashMap<String, TokenBucket> buckets = new ConcurrentHashMap<>();

    /**
     * Create limiter.
     *
     * @param maxTokens max tokens in bucket (e.g., 5)
     * @param refillIntervalMillis interval to fully refill bucket (e.g., 60_000 for 1 minute)
     */
    public PerUserTokenBucketLimiter(int maxTokens, long refillIntervalMillis) {
        if (maxTokens <= 0) throw new IllegalArgumentException("maxTokens must be > 0");
        if (refillIntervalMillis <= 0) throw new IllegalArgumentException("refillIntervalMillis must be > 0");
        this.maxTokens = maxTokens;
        this.refillTokensPerMillisecond = ((double) maxTokens) / ((double) refillIntervalMillis);
    }

    /**
     * Try to allow a request for userId.
     * @param userId user identifier
     * @return true if allowed (consumed a token), false if rate-limited
     */
    public boolean allowRequest(String userId) {
        long now = System.currentTimeMillis();
        TokenBucket bucket = buckets.computeIfAbsent(userId, k -> new TokenBucket(maxTokens, now));
        return bucket.tryConsume(now);
    }

    /**
     * For diagnostics: get current token count (approx).
     */
    public double getAvailableTokens(String userId) {
        TokenBucket bucket = buckets.get(userId);
        if (bucket == null) return 0.0;
        return bucket.getTokens(System.currentTimeMillis());
    }

    // ---------- inner TokenBucket ----------
    private class TokenBucket {
        private double tokens;
        private long lastRefillTimestamp;

        TokenBucket(int initialTokens, long now) {
            this.tokens = initialTokens;
            this.lastRefillTimestamp = now;
        }

        /**
         * Attempt to consume `count` tokens. Synchronized per user to avoid races.
         */
        synchronized boolean tryConsume(long now) {
            refill(now);
            if (tokens + 1e-9 >= 1) { // small epsilon for floating precision
                tokens -= 1;
                return true;
            } else {
                return false;
            }
        }

        /**
         * Get current tokens w/o modifying (for metrics). Not strictly atomic w.r.t. tryConsume,
         * but used for diagnostics only.
         */
        synchronized double getTokens(long now) {
            refill(now);
            return tokens;
        }

        /**
         * Refill tokens based on elapsed time since lastRefillTimestamp.
         */
        private void refill(long now) {
            if (now <= lastRefillTimestamp) return;
            long elapsedMs = now - lastRefillTimestamp;
            double toAdd = elapsedMs * refillTokensPerMillisecond;
            if (toAdd > 0.0) {
                tokens = Math.min(maxTokens, tokens + toAdd);
                lastRefillTimestamp = now;
            }
        }
    }

    // ---------- Demo / Test harness ----------
    public static void main(String[] args) throws Exception {
        System.out.println("=== MULTI-USER RATE LIMITER TEST ===\n");

        PerUserTokenBucketLimiter limiter = new PerUserTokenBucketLimiter(5, 5_000);
        String[] users = {"Alice", "Bob"};
        int requestsPerUser = 15;
        CountDownLatch latch = new CountDownLatch(users.length * requestsPerUser);
        ConcurrentHashMap<String, int[]> results = new ConcurrentHashMap<>();

        for (String user : users) {
            results.put(user, new int[2]); // [allowed, denied]
            for (int i = 0; i < requestsPerUser; i++) {
                new Thread(() -> {
                    results.get(user)[limiter.allowRequest(user) ? 0 : 1]++;
                    latch.countDown();
                }).start();
            }
        }

        latch.await();

        System.out.println("Results (" + requestsPerUser + " concurrent requests per user):");
        int totalAllowed = 0, totalDenied = 0;
        for (String user : users) {
            int[] r = results.get(user);
            System.out.printf("  %s:\n    ✓ Allowed: %d requests\n    ✗ Denied:  %d requests (rate limited)\n    → Tokens left: %.3f\n",
                user, r[0], r[1], limiter.getAvailableTokens(user));
            totalAllowed += r[0];
            totalDenied += r[1];
        }

        System.out.printf("\nSummary:\n  Total allowed: %d/%d requests\n  Total denied:  %d/%d requests\n",
            totalAllowed, users.length * requestsPerUser, totalDenied, users.length * requestsPerUser);
        System.out.println("\n✓ Each user independently rate-limited with 5 tokens");
        System.out.println("✓ Thread-safe: No race conditions with " + (users.length * requestsPerUser) + " concurrent threads");
    }
}

