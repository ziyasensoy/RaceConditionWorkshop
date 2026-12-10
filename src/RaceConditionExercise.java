public class RaceConditionExercise {
    private static int counter = 0; // shared mutable state

    public static void main(String[] args) throws InterruptedException {
        int iterationsPerThread = 1_000_000;
        Thread t1 = new Thread(() -> incrementManyTimes(iterationsPerThread));
        Thread t2 = new Thread(() -> incrementManyTimes(iterationsPerThread));
        t1.start();
        t2.start();
        t1.join();
        t2.join();
        System.out.println("Actual = " + counter);
    }

    private static void incrementManyTimes(int n) {
        for (int i = 0; i < n; i++) {
            counter++;
        }
    }
}
