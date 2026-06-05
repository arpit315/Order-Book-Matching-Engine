package confirmation;

import model.Trade;

import java.util.List;
import java.util.Random;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.atomic.AtomicInteger;

public class TradeConfirmer {

    private final ExecutorService confirmationExecutor;
    private final List<Trade> tradeHistory;

    private final AtomicInteger successfulConfirmations =
            new AtomicInteger(0);

    private final AtomicInteger failedConfirmations =
            new AtomicInteger(0);

    public TradeConfirmer(ExecutorService confirmationExecutor,
                          List<Trade> tradeHistory) {

        this.confirmationExecutor = confirmationExecutor;
        this.tradeHistory = tradeHistory;
    }

    public CompletableFuture<Void> confirmTrade(Trade trade) {

        return CompletableFuture

                /*
                 * supplyAsync() allows confirmations to run
                 * independently from the matching engine.
                 *
                 * If confirmations were executed directly,
                 * the matching engine would be blocked.
                 */
                .supplyAsync(() -> simulateConfirmation(trade),
                        confirmationExecutor)

                /*
                 * exceptionally() handles failures without
                 * crashing the pipeline.
                 */
                .exceptionally(ex -> {

                    System.out.println(
                            "Confirmation FAILED -> "
                                    + trade
                    );

                    failedConfirmations.incrementAndGet();

                    return false;
                })

                /*
                 * thenAccept() processes the result after
                 * confirmation completes.
                 */
                .thenAccept(success -> {

                    if (success) {

                        /*
                         * synchronized protects trade history
                         * writes from concurrent confirmation
                         * threads.
                         *
                         * Collections.synchronizedList alone
                         * is not sufficient when iteration is
                         * performed elsewhere.
                         */
                        synchronized (tradeHistory) {
                            tradeHistory.add(trade);
                        }

                        successfulConfirmations.incrementAndGet();

                        System.out.println(
                                "Confirmation SUCCESS -> "
                                        + trade
                        );
                    }
                });
    }

    private Boolean simulateConfirmation(Trade trade) {

        try {

            /*
             * Simulate network/database latency.
             */
            Thread.sleep(300);

            Random random = new Random();

            /*
             * ~10% confirmation failures.
             */
            if (random.nextInt(10) == 0) {
                throw new RuntimeException(
                        "Random confirmation failure"
                );
            }

            return true;

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            throw new RuntimeException(e);
        }
    }

    public int getSuccessfulConfirmations() {
        return successfulConfirmations.get();
    }

    public int getFailedConfirmations() {
        return failedConfirmations.get();
    }
}