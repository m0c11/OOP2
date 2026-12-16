package edu.oop.ecosystem.simulation;

/** Сравнивает последовательный и параллельный расчёт на одинаковых данных. */
public class SimulationBenchmark {
    public static String run() {
        int width = 1000;
        int height = 1000;
        int generations = 5;
        long seed = 41L;

        Simulation oneThread = new Simulation(width, height, 100, 25, seed);
        Simulation eightThreads = new Simulation(width, height, 100, 25, seed);

        long startOne = System.nanoTime();
        for (int i = 0; i < generations; i++) {
            oneThread.nextGeneration();
        }
        long oneTime = System.nanoTime() - startOne;

        long startEight = System.nanoTime();
        for (int i = 0; i < generations; i++) {
            eightThreads.nextGenerationParallel(8);
        }
        long eightTime = System.nanoTime() - startEight;

        boolean same = sameWorld(oneThread, eightThreads);
        return "Поле: " + width + " x " + height + " (" + (width * height)
                + " клеток), поколений: " + generations
                + "\n1 поток: " + formatMillis(oneTime) + " мс"
                + "\n8 потоков: " + formatMillis(eightTime) + " мс"
                + "\nРезультаты совпадают: " + (same ? "ДА" : "НЕТ")
                + "\nУскорение: " + String.format("%.2f", (double) oneTime / eightTime) + "x";
    }

    private static boolean sameWorld(Simulation a, Simulation b) {
        var x = a.getWorld();
        var y = b.getWorld();
        if (x.getGeneration() != y.getGeneration()
                || x.getWidth() != y.getWidth() || x.getHeight() != y.getHeight()
                || x.getHerbivoreCount() != y.getHerbivoreCount()
                || x.getPredatorCount() != y.getPredatorCount()) return false;

        for (int row = 0; row < x.getHeight(); row++) {
            for (int col = 0; col < x.getWidth(); col++) {
                if (x.getGrass(row, col) != y.getGrass(row, col)) return false;
            }
        }

        var first = x.getAnimals();
        var second = y.getAnimals();
        for (int i = 0; i < first.size(); i++) {
            var p = first.get(i);
            var q = second.get(i);
            if (p.getClass() != q.getClass()
                    || !p.getPosition().equals(q.getPosition())
                    || p.getEnergy() != q.getEnergy() || p.getAge() != q.getAge()) return false;
        }
        return true;
    }

    private static long formatMillis(long nanos) {
        return nanos / 1_000_000;
    }
}