package engine;

import confirmation.TradeConfirmer;
import model.Order;
import model.Trade;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;

public class MatchingEngine implements Runnable {

    private final BlockingQueue<Order> orderQueue;

    private final List<Order> unmatchedBuyOrders =
            new ArrayList<>();

    private final List<Order> unmatchedSellOrders =
            new ArrayList<>();

    private final TradeConfirmer tradeConfirmer;

    private final List<CompletableFuture<Void>> confirmationFutures;

    private int matchedTrades = 0;

    /*
     * volatile is sufficient here because we only need
     * visibility of updates across threads.
     *
     * It would NOT be sufficient for a counter because
     * count++ is not atomic.
     */
    private volatile boolean marketOpen = true;

    /*
     * ReentrantLock with tryLock() allows the engine
     * to back off instead of waiting forever.
     *
     * synchronized would block indefinitely.
     */
    private final ReentrantLock orderBookLock =
            new ReentrantLock();

    public MatchingEngine(
            BlockingQueue<Order> orderQueue,
            TradeConfirmer tradeConfirmer,
            List<CompletableFuture<Void>> confirmationFutures) {

        this.orderQueue = orderQueue;
        this.tradeConfirmer = tradeConfirmer;
        this.confirmationFutures = confirmationFutures;
    }

    @Override
    public void run() {

        System.out.println("Matching Engine Started...");

        while (marketOpen || !orderQueue.isEmpty()) {

            try {

                Order order =
                        orderQueue.poll(200,
                                TimeUnit.MILLISECONDS);

                if (order == null) {
                    continue;
                }

                processOrder(order);

            } catch (InterruptedException e) {

                Thread.currentThread().interrupt();

                System.out.println(
                        "Matching Engine Interrupted"
                );
            }
        }

        System.out.println("Matching Engine Stopped.");
    }

    private void processOrder(Order order) {

        try {

            if (orderBookLock.tryLock(50,
                    TimeUnit.MILLISECONDS)) {

                try {

                    if ("BUY".equalsIgnoreCase(
                            order.getSide())) {

                        processBuyOrder(order);

                    } else {

                        processSellOrder(order);
                    }

                } finally {

                    orderBookLock.unlock();
                }

            } else {

                System.out.println(
                        "Could not acquire lock. Skipping order temporarily."
                );
            }

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();
        }
    }

    private void processBuyOrder(Order buyOrder) {

        Iterator<Order> iterator =
                unmatchedSellOrders.iterator();

        while (iterator.hasNext()) {

            Order sellOrder = iterator.next();

            if (buyOrder.getPrice()
                    >= sellOrder.getPrice()) {

                iterator.remove();

                createTrade(
                        buyOrder,
                        sellOrder
                );

                return;
            }
        }

        unmatchedBuyOrders.add(buyOrder);
    }

    private void processSellOrder(Order sellOrder) {

        Iterator<Order> iterator =
                unmatchedBuyOrders.iterator();

        while (iterator.hasNext()) {

            Order buyOrder = iterator.next();

            if (buyOrder.getPrice()
                    >= sellOrder.getPrice()) {

                iterator.remove();

                createTrade(
                        buyOrder,
                        sellOrder
                );

                return;
            }
        }

        unmatchedSellOrders.add(sellOrder);
    }

    private void createTrade(
            Order buyOrder,
            Order sellOrder) {

        Trade trade =
                new Trade(
                        buyOrder,
                        sellOrder,
                        sellOrder.getPrice()
                );

        matchedTrades++;

        System.out.println(
                "MATCH FOUND -> " + trade
        );

        CompletableFuture<Void> future =
                tradeConfirmer.confirmTrade(trade);

        confirmationFutures.add(future);
    }

    public void closeMarket() {
        marketOpen = false;
    }

    public int getMatchedTrades() {
        return matchedTrades;
    }

    public int getRemainingUnmatchedOrders() {

        return unmatchedBuyOrders.size()
                + unmatchedSellOrders.size();
    }
}