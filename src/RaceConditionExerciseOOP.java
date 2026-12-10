public class RaceConditionExerciseOOP {

    private static class Counter {
        private int value = 0;

        synchronized void increment() {
            value++;
        }

        synchronized int get() {
            return value;
        }
    }

    public static void main(String[] args) throws InterruptedException {
        int iterationsPerThread = 1_000_000;
        Counter counter = new Counter();
        Thread t1 = new Thread(() -> incrementManyTimes(counter, iterationsPerThread));
        Thread t2 = new Thread(() -> incrementManyTimes(counter, iterationsPerThread));
        long start = System.nanoTime();
        t1.start();
        t2.start();
        t1.join();
        t2.join();
        long ms = (System.nanoTime() - start) / 1_000_000;
        System.out.println("Expected = " + (2 * iterationsPerThread));
        System.out.println("Actual = " + counter.get() + "   (" + ms + " ms)");
    }

    private static void incrementManyTimes(Counter counter, int n) {
        for (int i = 0; i < n; i++) {
            counter.increment();
        }
    }
}
