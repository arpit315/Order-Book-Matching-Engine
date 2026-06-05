import confirmation.TradeConfirmer;
import engine.MatchingEngine;
import model.Order;
import trader.TraderTask;

import java.io.BufferedReader;
import java.io.FileReader;
import java.util.*;
import java.util.concurrent.*;

public class Main {

    public static void main(String[] args) {

        List<Order> orders = new ArrayList<>();

        try {

            /*
             * I am taking the input from the file orders.txt
             * Sample input file:

             * TRADER_A BUY 102 10
             * TRADER_B SELL 100 10
             * TRADER_C BUY 99 5
             * TRADER_D SELL 105 5
             * TRADER_E BUY 106 5
             */

            BufferedReader reader =
                    new BufferedReader(
                            new FileReader("src/orders.txt")
                    );

            String line;

            while ((line = reader.readLine()) != null) {

                String[] parts = line.split("\\s+");

                String trader = parts[0];
                String side = parts[1];
                int price = Integer.parseInt(parts[2]);
                int quantity = Integer.parseInt(parts[3]);

                orders.add(
                        new Order(
                                trader,
                                side,
                                price,
                                quantity
                        )
                );
            }

            reader.close();

        } catch (Exception e) {
            e.printStackTrace();
            return;
        }

        /*
         * FR-1
         * Group orders by trader.
         */

        Map<String, List<Order>> traderOrders =
                new HashMap<>();

        for (Order order : orders) {

            traderOrders
                    .computeIfAbsent(
                            order.getTraderName(),
                            k -> new ArrayList<>()
                    )
                    .add(order);
        }

        BlockingQueue<Order> orderQueue =
                new LinkedBlockingQueue<>();

        List<model.Trade> tradeHistory =
                new ArrayList<>();

        List<CompletableFuture<Void>>
                confirmationFutures =
                new ArrayList<>();

        /*
         * Fixed thread pool is chosen because
         * number of traders is known beforehand.
         *
         * Cached thread pool may create
         * unnecessary threads.
         */

        ExecutorService traderPool =
                Executors.newFixedThreadPool(
                        traderOrders.size()
                );

        TradeConfirmer confirmer =
                new TradeConfirmer(
                        traderPool,
                        tradeHistory
                );

        MatchingEngine engine =
                new MatchingEngine(
                        orderQueue,
                        confirmer,
                        confirmationFutures
                );

        Thread engineThread =
                new Thread(engine);

        engineThread.start();

        List<Future<Integer>> traderFutures =
                new ArrayList<>();

        int totalOrdersSubmitted = 0;

        try {

            /*
             * FR-2
             * Submit trader tasks.
             */

            for (Map.Entry<String,
                    List<Order>> entry
                    : traderOrders.entrySet()) {

                TraderTask task =
                        new TraderTask(
                                entry.getKey(),
                                entry.getValue(),
                                orderQueue
                        );

                Future<Integer> future =
                        traderPool.submit(task);

                traderFutures.add(future);
            }

            /*
             * Wait for traders to finish.
             */

            for (Future<Integer> future
                    : traderFutures) {

                totalOrdersSubmitted +=
                        future.get();
            }

            /*
             * FR-4
             * Close market after traders finish.
             */

            engine.closeMarket();

            engineThread.join();

            /*
             * Collect all confirmation futures
             * and wait together.
             *
             * Calling get() immediately after
             * creation would serialize execution
             * and defeat asynchronous processing.
             */

            CompletableFuture
                    .allOf(
                            confirmationFutures
                                    .toArray(
                                            new CompletableFuture[0]
                                    )
                    )
                    .join();

            System.out.println("\n========== FINAL SUMMARY ==========");

            System.out.println(
                    "Orders Submitted : "
                            + totalOrdersSubmitted
            );

            System.out.println(
                    "Trades Matched   : "
                            + engine.getMatchedTrades()
            );

            System.out.println(
                    "Confirm Success  : "
                            + confirmer.getSuccessfulConfirmations()
            );

            System.out.println(
                    "Confirm Failed   : "
                            + confirmer.getFailedConfirmations()
            );

            System.out.println(
                    "Unmatched Orders : "
                            + engine.getRemainingUnmatchedOrders()
            );

        } catch (Exception e) {

            e.printStackTrace();

        } finally {

            traderPool.shutdown();

            try {

                if (!traderPool.awaitTermination(
                        5,
                        TimeUnit.SECONDS)) {

                    traderPool.shutdownNow();
                }

            } catch (InterruptedException e) {

                traderPool.shutdownNow();

                Thread.currentThread().interrupt();
            }
        }
    }
}