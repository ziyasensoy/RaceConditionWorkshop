import java.util.concurrent.atomic.AtomicInteger;

public class RaceConditionExerciseAtomic {
    private static final AtomicInteger counter = new AtomicInteger(0);

    public static void main(String[] args) throws InterruptedException {
        int iterationsPerThread = 1_000_000;
        Thread t1 = new Thread(() -> incrementManyTimes(iterationsPerThread));
        Thread t2 = new Thread(() -> incrementManyTimes(iterationsPerThread));
        long start = System.nanoTime();
        t1.start();
        t2.start();
        t1.join();
        t2.join();
        long ms = (System.nanoTime() - start) / 1_000_000;
        System.out.println("Expected = " + (2 * iterationsPerThread));
        System.out.println("Actual = " + counter.get() + "   (" + ms + " ms)");
    }

    private static void incrementManyTimes(int n) {
        for (int i = 0; i < n; i++) {
            counter.incrementAndGet();
        }
    }
}
