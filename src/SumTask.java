import java.util.concurrent.RecursiveTask;

/**
 * Рекурсивна задача ForkJoin: сума елементів масиву на проміжку [from, to).
 * Поки в підмасиві 20 і більше елементів, він ділиться навпіл на дві підзадачі;
 * коли елементів менше 20, сума рахується звичайним циклом.
 */
public class SumTask extends RecursiveTask<Long> {
    private static final long serialVersionUID = 1L;

    public static final int THRESHOLD = 20;

    private final int[] array;
    private final int from;
    private final int to;

    public SumTask(int[] array, int from, int to) {
        this.array = array;
        this.from = from;
        this.to = to;
    }

    @Override
    protected Long compute() {
        int length = to - from;
        if (length < THRESHOLD) {
            long sum = 0;
            for (int i = from; i < to; i++) {
                sum += array[i];
            }
            return sum;
        }
        int middle = from + length / 2;
        SumTask left = new SumTask(array, from, middle);
        SumTask right = new SumTask(array, middle, to);
        left.fork();                       // ліва половина — асинхронно в іншому потоці пулу
        long rightSum = right.compute();   // права половина — у поточному потоці
        long leftSum = left.join();        // чекаємо на результат лівої половини
        return leftSum + rightSum;
    }
}
