void main(String[] args) throws Exception {
    IO.println("=== 1. Original (race condition) ===");
    RaceConditionExercise.main(args);

    IO.println("\n=== 2. synchronized ===");
    RaceConditionExerciseSync.main(args);

    IO.println("\n=== 3. AtomicInteger ===");
    RaceConditionExerciseAtomic.main(args);

    IO.println("\n=== 4. No shared state ===");
    RaceConditionExerciseNoSharedState.main(args);

    IO.println("\n=== 5. OOP ===");
    RaceConditionExerciseOOP.main(args);

    IO.println("\n=== 6. Functional / immutable ===");
    RaceConditionExerciseFunctional.main(args);
}