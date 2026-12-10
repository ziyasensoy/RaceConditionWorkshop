import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class RaceConditionExerciseNoSharedState {

    public static void main(String[] args) throws Exception {
        int iterationsPerThread = 1_000_000;

        Callable<Integer> task = () -> countManyTimes(iterationsPerThread);

        ExecutorService pool = Executors.newFixedThreadPool(2);
        long start = System.nanoTime();
        try {
            List<Future<Integer>> results = pool.invokeAll(List.of(task, task));

            int total = 0;
            for (Future<Integer> f : results) {
                total += f.get();
            }

            long ms = (System.nanoTime() - start) / 1_000_000;
            System.out.println("Expected = " + (2 * iterationsPerThread));
            System.out.println("Actual = " + total + "   (" + ms + " ms)");
        } finally {
            pool.shutdown();
        }
    }

    private static int countManyTimes(int n) {
        int local = 0;
        for (int i = 0; i < n; i++) {
            local++;
        }
        return local;
    }
}
