import java.util.stream.IntStream;

public class RaceConditionExerciseFunctional {

    public static void main(String[] args) {
        int iterationsPerThread = 1_000_000;
        int threads = 2;
        long start = System.nanoTime();

        int total = IntStream.range(0, threads)
                .parallel()
                .map(t -> countManyTimes(iterationsPerThread))
                .sum();

        long ms = (System.nanoTime() - start) / 1_000_000;
        System.out.println("Expected = " + (threads * iterationsPerThread));
        System.out.println("Actual = " + total + "   (" + ms + " ms)");
    }

    private static int countManyTimes(int n) {
        return IntStream.range(0, n).map(i -> 1).sum();
    }
}
