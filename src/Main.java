import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Random;
import java.util.concurrent.ForkJoinPool;

/**
 * Task 8 (Parallel), Middle Task, завдання 1:
 * сума 1_000_000 випадкових цілих чисел від 0 до 100 за допомогою фреймворку ForkJoin.
 */
public class Main {
    private static final PrintStream out = new PrintStream(System.out, true, StandardCharsets.UTF_8);

    private static final int SIZE = 1_000_000;
    private static final int MAX_VALUE = 100;
    private static final int RUNS = 5;

    public static void main(String[] args) {
        // 1. Створюємо і заповнюємо масив випадковими числами від 0 до 100 включно
        int[] array = new int[SIZE];
        Random random = new Random();
        for (int i = 0; i < SIZE; i++) {
            array[i] = random.nextInt(MAX_VALUE + 1);
        }
        out.printf("Масив: %,d елементів, значення від 0 до %d%n", SIZE, MAX_VALUE);
        out.print("Перші 10 елементів:");
        for (int i = 0; i < 10; i++) {
            out.print(" " + array[i]);
        }
        out.println();

        // 2. Сума за допомогою ForkJoin
        ForkJoinPool pool = ForkJoinPool.commonPool();
        out.println("Потоків у пулі ForkJoin: " + pool.getParallelism());
        out.println("Поріг поділу: підмасив ділиться, поки в ньому не менше " + SumTask.THRESHOLD + " елементів");

        long forkJoinSum = 0;
        long forkJoinTime = Long.MAX_VALUE;
        for (int run = 0; run < RUNS; run++) {   // кілька запусків: перші прогрівають JVM
            long start = System.nanoTime();
            forkJoinSum = pool.invoke(new SumTask(array, 0, array.length));
            forkJoinTime = Math.min(forkJoinTime, System.nanoTime() - start);
        }

        // 3. Для перевірки — звичайна послідовна сума в одному потоці
        long sequentialSum = 0;
        long sequentialTime = Long.MAX_VALUE;
        for (int run = 0; run < RUNS; run++) {
            long start = System.nanoTime();
            long sum = 0;
            for (int value : array) {
                sum += value;
            }
            sequentialSum = sum;
            sequentialTime = Math.min(sequentialTime, System.nanoTime() - start);
        }

        out.println();
        out.printf("Сума (ForkJoin):     %,d   час %.3f мс%n", forkJoinSum, forkJoinTime / 1e6);
        out.printf("Сума (послідовно):   %,d   час %.3f мс%n", sequentialSum, sequentialTime / 1e6);
        out.printf("Середнє значення:    %.4f (очікується близько %.1f)%n",
                (double) forkJoinSum / SIZE, MAX_VALUE / 2.0);
        out.println(forkJoinSum == sequentialSum
                ? "Результати збігаються."
                : "ПОМИЛКА: результати відрізняються!");
    }
}
