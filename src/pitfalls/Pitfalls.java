package pitfalls;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class Pitfalls {

    public static void main(String[] args) throws Exception {

        System.out.println("\n===== DEMO 1 : Race Condition =====");
        raceConditionDemo();

        System.out.println("\n===== DEMO 2 : Deadlock =====");
        deadlockDemo();

        System.out.println("\n===== DEMO 3 : Volatile Not Enough =====");
        volatileCounterDemo();

        System.out.println("\n===== DEMO 4 : CompletableFuture get() Too Early =====");
        completableFutureDemo();
    }

    /*
     * DEMO 1
     * Race Condition
     */
    private static void raceConditionDemo() throws Exception {

        List<Integer> unsafeList = new ArrayList<>();

        Runnable task = () -> {
            for (int i = 0; i < 1000; i++) {
                unsafeList.add(i);
            }
        };

        Thread t1 = new Thread(task);
        Thread t2 = new Thread(task);

        t1.start();
        t2.start();

        t1.join();
        t2.join();

        System.out.println(
                "Expected Size = 2000"
        );

        System.out.println(
                "Actual Size   = "
                        + unsafeList.size()
        );

        /*
         * FIX
         */

        List<Integer> safeList =
                Collections.synchronizedList(
                        new ArrayList<>()
                );

        Thread t3 = new Thread(() -> {
            for (int i = 0; i < 1000; i++) {
                safeList.add(i);
            }
        });

        Thread t4 = new Thread(() -> {
            for (int i = 0; i < 1000; i++) {
                safeList.add(i);
            }
        });

        t3.start();
        t4.start();

        t3.join();
        t4.join();

        System.out.println(
                "Fixed Size    = "
                        + safeList.size()
        );
    }

    /*
     * DEMO 2
     * Deadlock
     */
    private static void deadlockDemo() throws Exception {

        Object lockA = new Object();
        Object lockB = new Object();

        Thread t1 = new Thread(() -> {

            synchronized (lockA) {

                sleep(100);

                synchronized (lockB) {

                    System.out.println(
                            "Thread 1 finished"
                    );
                }
            }
        });

        Thread t2 = new Thread(() -> {

            synchronized (lockB) {

                sleep(100);

                synchronized (lockA) {

                    System.out.println(
                            "Thread 2 finished"
                    );
                }
            }
        });

        t1.start();
        t2.start();

        Thread.sleep(500);

        System.out.println(
                "Potential deadlock observed."
        );

        /*
         * FIX:
         * Always acquire locks in same order.
         */

        System.out.println(
                "Fix: lockA -> lockB everywhere."
        );
    }

    /*
     * DEMO 3
     * volatile is NOT enough
     */
    private static void volatileCounterDemo()
            throws Exception {

        Counter counter = new Counter();

        Thread t1 =
                new Thread(counter::increment);

        Thread t2 =
                new Thread(counter::increment);

        Thread t3 =
                new Thread(counter::increment);

        t1.start();
        t2.start();
        t3.start();

        t1.join();
        t2.join();
        t3.join();

        System.out.println(
                "Expected = 3000"
        );

        System.out.println(
                "Actual   = "
                        + counter.count
        );

        /*
         * FIX
         */

        AtomicInteger safeCounter =
                new AtomicInteger();

        Runnable task = () -> {

            for (int i = 0; i < 1000; i++) {

                safeCounter.incrementAndGet();
            }
        };

        Thread a = new Thread(task);
        Thread b = new Thread(task);
        Thread c = new Thread(task);

        a.start();
        b.start();
        c.start();

        a.join();
        b.join();
        c.join();

        System.out.println(
                "Fixed    = "
                        + safeCounter.get()
        );
    }

    static class Counter {

        /*
         * volatile guarantees visibility
         * but NOT atomicity.
         */
        volatile int count = 0;

        void increment() {

            for (int i = 0; i < 1000; i++) {

                count++;
            }
        }
    }

    /*
     * DEMO 4
     * get() too early
     */
    private static void completableFutureDemo()
            throws Exception {

        ExecutorService executor =
                Executors.newFixedThreadPool(3);

        long start1 =
                System.currentTimeMillis();

        for (int i = 0; i < 3; i++) {

            CompletableFuture<String> future =
                    CompletableFuture.supplyAsync(
                            () -> {
                                sleep(1000);
                                return "Done";
                            },
                            executor
                    );

            /*
             * BAD:
             * Serializes execution.
             */
            future.get();
        }

        long end1 =
                System.currentTimeMillis();

        System.out.println(
                "Using get() immediately: "
                        + (end1 - start1)
                        + " ms"
        );

        long start2 =
                System.currentTimeMillis();

        List<CompletableFuture<String>>
                futures =
                new ArrayList<>();

        for (int i = 0; i < 3; i++) {

            futures.add(
                    CompletableFuture.supplyAsync(
                            () -> {
                                sleep(1000);
                                return "Done";
                            },
                            executor
                    )
            );
        }

        CompletableFuture
                .allOf(
                        futures.toArray(
                                new CompletableFuture[0]
                        )
                )
                .join();

        long end2 =
                System.currentTimeMillis();

        System.out.println(
                "Using allOf().join(): "
                        + (end2 - start2)
                        + " ms"
        );

        executor.shutdown();
    }

    private static void sleep(long ms) {

        try {

            Thread.sleep(ms);

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();
        }
    }
}