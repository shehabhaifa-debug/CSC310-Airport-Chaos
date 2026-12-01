package airport;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Random;
import java.time.LocalDateTime;

public class Benchmark {

    private static final int REPEATS = 5;

    private static volatile long sink;

    private static Flight makeFlight(int i) {

        LocalDateTime start =
            LocalDateTime.of(2026, 11, 27, 0, 0)
                         .plusMinutes(i * 7L);

        return new Flight(
            "F" + i,
            "AA", "JFK", "BOS", "R1",
            start, start.plusMinutes(5),
            (i % 3) + 1,
            "SCHEDULED"
        );
    }

    private static double milliseconds(long ns) {
        return ns / 1000000.0;
    }

    public static void hashBenchmark() {

        System.out.println("\n=== HASH BENCHMARK ===");

        int capacity = 8192;

        double[] factors = {0.25, 0.50, 0.69};

        for (double factor : factors) {

            FlightHashTable table =
                new FlightHashTable(capacity);

            int n = (int) (capacity * factor);

            String[] ids = new String[n];

            for (int i = 0; i < n; i++) {

                Flight flight = makeFlight(i);
                table.insert(flight);
                ids[i] = flight.flightId;
            }

            table.resetCounters();

            long start = System.nanoTime();

            for (int r = 0; r < REPEATS; r++) {

                for (String id : ids) {

                    if (table.find(id) != null)
                        sink++;
                }
            }

            long elapsed = System.nanoTime() - start;

            double operations = (double) n * REPEATS;

            System.out.printf(
                "Load: %.3f | Flights: %d | "
                + "Avg lookup: %.1f ns | "
                + "Avg probes: %.3f%n",
                table.loadFactor(),
                n,
                elapsed / operations,
                table.getProbes() / operations
            );
        }
    }

    public static void bstBenchmark() {

        System.out.println("\n=== BST BENCHMARK ===");

        int[] sizes = {100, 500, 1000, 2000};

        for (int n : sizes) {

            ArrayList<Flight> sorted = new ArrayList<>();

            for (int i = 0; i < n; i++)
                sorted.add(makeFlight(i));

            ArrayList<Flight> shuffled =
                new ArrayList<>(sorted);

            Collections.shuffle(shuffled, new Random(42));

            System.out.println("\nFlights: " + n);

            measureBST("Sorted", sorted);
            measureBST("Shuffled", shuffled);
        }
    }

    private static void measureBST(
            String label, ArrayList<Flight> flights) {

        long insertTime = 0;
        long searchTime = 0;

        for (int r = 0; r < REPEATS; r++) {

            RunwayBST tree = new RunwayBST();

            long start = System.nanoTime();

            for (Flight f : flights)
                tree.insert(f);

            insertTime += System.nanoTime() - start;

            start = System.nanoTime();

            for (Flight f : flights) {

                if (tree.search(
                    f.startTime, f.flightId) != null)
                    sink++;
            }

            searchTime += System.nanoTime() - start;
        }

        System.out.printf(
            "%s | Insert: %.3f ms | Search: %.3f ms%n",
            label,
            milliseconds(insertTime) / REPEATS,
            milliseconds(searchTime) / REPEATS
        );
    }

    public static void sortingBenchmark() {

        System.out.println("\n=== SORTING BENCHMARK ===");

        int[] sizes = {1000, 5000, 10000, 50000};

        for (int n : sizes) {

            ArrayList<Flight> flights = new ArrayList<>();

            for (int i = 0; i < n; i++)
                flights.add(makeFlight(i));

            Collections.shuffle(flights, new Random(42));

            long countingTime = 0;
            long radixTime = 0;
            long comparisonPriorityTime = 0;
            long comparisonIdTime = 0;

            for (int r = 0; r < REPEATS; r++) {

                long start = System.nanoTime();

                ArrayList<Flight> counting =
                    SortingAlgorithms.countingSort(
                        flights, false);

                countingTime += System.nanoTime() - start;

                start = System.nanoTime();

                ArrayList<Flight> radix =
                    SortingAlgorithms.radixSort(
                        flights, false);

                radixTime += System.nanoTime() - start;

                ArrayList<Flight> comparisonPriority =
                    new ArrayList<>(flights);

                start = System.nanoTime();

                comparisonPriority.sort(
                    Comparator.comparingInt(f -> f.priority));

                comparisonPriorityTime +=
                    System.nanoTime() - start;

                ArrayList<Flight> comparisonId =
                    new ArrayList<>(flights);

                start = System.nanoTime();

                comparisonId.sort(
                    Comparator.comparing(f -> f.flightId));

                comparisonIdTime +=
                    System.nanoTime() - start;

                if (!counting.equals(comparisonPriority)
                    || !radix.equals(comparisonId)) {

                    throw new IllegalStateException(
                        "Sorting benchmark mismatch");
                }

                sink += counting.size() + radix.size();
            }

            System.out.printf(
                "n=%d | Counting: %.3f ms | "
                + "Priority baseline: %.3f ms%n",
                n,
                milliseconds(countingTime) / REPEATS,
                milliseconds(comparisonPriorityTime)
                    / REPEATS
            );

            System.out.printf(
                "n=%d | Radix: %.3f ms | "
                + "ID baseline: %.3f ms%n",
                n,
                milliseconds(radixTime) / REPEATS,
                milliseconds(comparisonIdTime)
                    / REPEATS
            );
        }
    }

    public static void matrixBenchmark() {

        System.out.println("\n=== MATRIX BENCHMARK ===");

        int[] sizes = {16, 32, 64, 128, 256};

        Random random = new Random(42);

        for (int n : sizes) {

            long[][] a =
                MatrixTest.randomMatrix(n, random);

            long[][] b =
                MatrixTest.randomMatrix(n, random);

            long classicalTime = 0;
            long strassenTime = 0;

            boolean correct = true;

            for (int r = 0; r < REPEATS; r++) {

                long start = System.nanoTime();

                long[][] c1 =
                    MatrixAlgorithms.classical(a, b);

                classicalTime += System.nanoTime() - start;

                start = System.nanoTime();

                long[][] c2 =
                    MatrixAlgorithms.strassen(a, b);

                strassenTime += System.nanoTime() - start;

                if (!MatrixAlgorithms.equal(c1, c2))
                    correct = false;

                sink += c1[0][0] + c2[0][0];
            }

            System.out.printf(
                "%dx%d | Classical: %.3f ms | "
                + "Strassen: %.3f ms | %s%n",
                n, n,
                milliseconds(classicalTime) / REPEATS,
                milliseconds(strassenTime) / REPEATS,
                correct ? "PASS" : "FAIL"
            );
        }
    }

    public static void runAll() {

        System.out.println("==============================");
        System.out.println("     AIRPORT CHAOS BENCHMARK");
        System.out.println("==============================");

        System.out.println("Java: "
            + System.getProperty("java.version"));

        System.out.println("OS: "
            + System.getProperty("os.name"));

        System.out.println("Architecture: "
            + System.getProperty("os.arch"));

        System.out.println("Available processors: "
            + Runtime.getRuntime().availableProcessors());

        System.out.println("Repeats: " + REPEATS);

        System.out.println("Strassen cutoff: "
            + MatrixAlgorithms.CUTOFF);

        // Basic JVM warm-up
        for (int i = 0; i < 3; i++) {

            FlightHashTable table = new FlightHashTable();

            for (int j = 0; j < 1000; j++)
                table.insert(makeFlight(j));

            SortingAlgorithms.radixSort(
                table.getAllFlights(), false);
        }

        hashBenchmark();
        bstBenchmark();
        sortingBenchmark();
        matrixBenchmark();

        System.out.println("\nALL BENCHMARKS COMPLETED");
    }

    public static void main(String[] args) {
        runAll();
    }
}