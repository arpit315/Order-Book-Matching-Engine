package trader;

public class NaiveTrader implements Runnable {

    @Override
    public void run() {

        System.out.println(
                Thread.currentThread().getName()
                        + " submitting 3 hardcoded orders..."
        );

        System.out.println("BUY 100 10");
        System.out.println("SELL 95 5");
        System.out.println("BUY 110 2");
    }

    public static void main(String[] args) {

        NaiveTrader trader = new NaiveTrader();

        Thread t = new Thread(trader);

        /*
         * start() creates a NEW thread and executes run()
         * on that thread.
         */
        t.start();

        /*
         * run() does NOT create a new thread.
         * It executes on the current thread.
         */
        // t.run();

        /*
         * Raw thread-per-task does not scale well because
         * creating thousands of threads consumes memory
         * and CPU resources.
         *
         * Thread pools reuse threads and are more efficient.
         */
    }
}