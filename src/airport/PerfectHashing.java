package airport;

import java.util.ArrayList;
import java.util.Random;

public class PerfectHashing {

    private static final int P = 1009;

    private static final int[] RULE_IDS = {
        101, 107, 113, 127, 131,
        149, 157, 163, 173, 181,
        193, 211, 223, 227, 239,
        251, 263, 269, 277, 283
    };

    private final Random random = new Random(42);

    private int firstA;
    private int firstB;

    private SecondaryTable[] tables;

    private static class SecondaryTable {

        int a;
        int b;
        int[] values;

        SecondaryTable(int size) {
            values = new int[size];
        }
    }

    public PerfectHashing() {
        build();
    }

    private int hash(int key, int a, int b, int m) {

        long value = Math.floorMod(
            (long) a * key + b, P);

        return (int) (value % m);
    }

    private int randomA() {
        return 1 + random.nextInt(P - 1);
    }

    private int randomB() {
        return random.nextInt(P);
    }

    private void build() {

        int n = RULE_IDS.length;

        ArrayList<ArrayList<Integer>> buckets;

        // Choose first-level parameters
        while (true) {

            firstA = randomA();
            firstB = randomB();

            buckets = new ArrayList<>();

            for (int i = 0; i < n; i++)
                buckets.add(new ArrayList<>());

            for (int id : RULE_IDS) {

                int index = hash(
                    id, firstA, firstB, n);

                buckets.get(index).add(id);
            }

            int total = 0;

            for (ArrayList<Integer> bucket : buckets) {

                int s = bucket.size();

                total += s * s;
            }

            if (total <= 4 * n)
                break;
        }

        tables = new SecondaryTable[n];

        // Build collision-free secondary tables
        for (int i = 0; i < n; i++) {

            ArrayList<Integer> bucket = buckets.get(i);

            int s = bucket.size();

            if (s == 0)
                continue;

            int capacity = s * s;

            while (true) {

                SecondaryTable table =
                    new SecondaryTable(capacity);

                table.a = randomA();
                table.b = randomB();

                boolean collision = false;

                for (int id : bucket) {

                    int index = hash(
                        id, table.a, table.b, capacity);

                    if (table.values[index] != 0) {

                        collision = true;
                        break;
                    }

                    table.values[index] = id;
                }

                if (!collision) {

                    tables[i] = table;
                    break;
                }
            }
        }
    }

    public boolean contains(int id) {

        if (id <= 0)
            return false;

        int firstIndex = hash(
            id, firstA, firstB, tables.length);

        SecondaryTable table = tables[firstIndex];

        if (table == null)
            return false;

        int secondIndex = hash(
            id, table.a, table.b, table.values.length);

        return table.values[secondIndex] == id;
    }

    public int storage() {

        int total = 0;

        for (SecondaryTable table : tables) {

            if (table != null)
                total += table.values.length;
        }

        return total;
    }

    public void printStats() {

        System.out.println("Rule IDs: " + RULE_IDS.length);

        System.out.println("Prime p: " + P);

        System.out.println("First-level a: " + firstA);

        System.out.println("First-level b: " + firstB);

        System.out.println("First-level slots: "
                           + tables.length);

        System.out.println("Second-level slots: "
                           + storage());

        System.out.println("Total logical slots: "
                           + (tables.length + storage()));

        System.out.println("\n--- Secondary Tables ---");

        for (int i = 0; i < tables.length; i++) {

            SecondaryTable table = tables[i];

            if (table == null)
                continue;

            System.out.print("Bucket " + i
                + " | Capacity: " + table.values.length
                + " | Rules: ");

            for (int value : table.values) {

                if (value != 0)
                    System.out.print(value + " ");
            }

            System.out.println();
        }
    }

    public static void main(String[] args) {

        PerfectHashing perfect = new PerfectHashing();

        System.out.println("=== PERFECT HASHING ===");

        perfect.printStats();

        System.out.println("\n--- Present ID Tests ---");

        boolean passed = true;

        for (int id : RULE_IDS) {

            boolean found = perfect.contains(id);

            System.out.println(id + ": "
                + (found ? "PASS" : "FAIL"));

            if (!found)
                passed = false;
        }

        System.out.println("\n--- Absent ID Tests ---");

        int[] absent = {100, 102, 999, 0, -5, 1110};

        for (int id : absent) {

            boolean missing = !perfect.contains(id);

            System.out.println(id + ": "
                + (missing ? "PASS" : "FAIL"));

            if (!missing)
                passed = false;
        }

        System.out.println("\nPerfect hashing test: "
            + (passed ? "PASS" : "FAIL"));
    }
}