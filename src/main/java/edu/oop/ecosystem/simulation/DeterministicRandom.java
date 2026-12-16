package edu.oop.ecosystem.simulation;

/**
 * Простой генератор псевдослучайных чисел.
 * Его состояние можно сохранить в файл и восстановить.
 */
public class DeterministicRandom {
    private long state;

    public DeterministicRandom(long seed) {
        this.state = seed;
    }

    public long getState() {
        return state;
    }

    public long nextLong() {
        state = state * 6364136223846793005L + 1442695040888963407L;
        return state;
    }

    public int nextInt(int bound) {
        if (bound <= 0) {
            throw new IllegalArgumentException("Bound must be positive");
        }
        return (int) Long.remainderUnsigned(nextLong(), bound);
    }

    public double nextDouble() {
        return (nextLong() >>> 11) * 0x1.0p-53;
    }
}