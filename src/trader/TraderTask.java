package trader;

import model.Order;

import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.Callable;

public class TraderTask implements Callable<Integer> {

    private final String traderName;
    private final List<Order> orders;
    private final BlockingQueue<Order> orderQueue;

    public TraderTask(String traderName,
                      List<Order> orders,
                      BlockingQueue<Order> orderQueue) {

        this.traderName = traderName;
        this.orders = orders;
        this.orderQueue = orderQueue;
    }

    @Override
    public Integer call() throws Exception {

        int submittedOrders = 0;

        for (Order order : orders) {

            /*
             * BlockingQueue is chosen because multiple trader
             * threads can safely submit orders while the
             * matching engine consumes them concurrently.
             *
             * It provides built-in thread safety, unlike a
             * normal ArrayList which would require manual locking.
             */
            orderQueue.put(order);

            System.out.println(
                    "[" + traderName + "] Submitted -> " + order
            );

            submittedOrders++;

            /*
             * Simulate delay between order submissions.
             * Required by assignment.
             */
            Thread.sleep(100);
        }

        System.out.println(
                "[" + traderName + "] Finished submitting orders."
        );

        return submittedOrders;
    }
}