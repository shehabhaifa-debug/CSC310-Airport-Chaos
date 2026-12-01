package airport;

import java.time.LocalDateTime;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Random;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.charset.StandardCharsets;

public class TestRunner {

    private static int passed = 0;
    private static int failed = 0;

    private static final String CSV =
        "airport_flights.csv";

    private static LocalDateTime time(String value) {

        return LocalDateTime.parse(value, Flight.FORMAT);
    }

    private static void check(String name, boolean result) {

        if (result) {
            passed++;
            System.out.println("PASS: " + name);
        } else {
            failed++;
            System.out.println("FAIL: " + name);
        }
    }

    private static Flight flight(
            String id, String runway,
            String start, String end, int priority) {

        return new Flight(
            id, "AA", "JFK", "BOS", runway,
            time(start), time(end),
            priority, "SCHEDULED"
        );
    }

    public static void main(String[] args) {

        try {

            AirportSystem airport = new AirportSystem();

            airport.load(CSV);

            // TEST 1: CSV loading
            check("CSV loading",
                airport.registry.size() == 1000);

            // TEST 2: Duplicate IDs
            Flight existing = airport.find("B610505");

            check("Duplicate ID rejected",
                existing != null &&
                !airport.registry.insert(existing));

            // TEST 3: Malformed timestamp
            boolean invalidTimeRejected = false;

            try {
                time("2026-11-31 25:00");
            } catch (Exception e) {
                invalidTimeRejected = true;
            }

            check("Malformed timestamp rejected",
                invalidTimeRejected);

            // TEST 4: Missing ID
            check("Missing flight lookup",
                airport.find("UNKNOWN999") == null);

            // TEST 5: Hash collisions and resize
            FlightHashTable hash =
                new FlightHashTable(4);

            boolean valid = true;

            for (int i = 0; i < 100; i++) {

                valid &= hash.insert(flight(
                    "TEST" + i, "R1",
                    "2026-11-27 09:00",
                    "2026-11-27 09:05", 1));
            }

            for (int i = 0; i < 100; i++)
                valid &= hash.find("TEST" + i) != null;

            check("Hash collisions and resize",
                valid && hash.capacity() > 4 &&
                hash.getCollisions() > 0);

            // TEST 6: Tombstones
            boolean deleted = hash.delete("TEST10");

            boolean remaining = true;

            for (int i = 0; i < 100; i++) {

                if (i != 10)
                    remaining &= hash.find(
                        "TEST" + i) != null;
            }

            check("Tombstone deletion",
                deleted && remaining &&
                hash.find("TEST10") == null &&
                hash.size() == 99);

            // BST test flights
            Flight a = flight("A1", "R1",
                "2026-11-27 09:00",
                "2026-11-27 09:05", 1);

            Flight b = flight("B1", "R1",
                "2026-11-27 09:10",
                "2026-11-27 09:15", 2);

            Flight c = flight("C1", "R1",
                "2026-11-27 09:20",
                "2026-11-27 09:25", 3);

            RunwayBST tree = new RunwayBST();

            tree.insert(b);
            tree.insert(a);
            tree.insert(c);

            // TEST 7: Predecessor and successor
            check("BST predecessor and successor",
                tree.predecessor(
                    b.startTime, b.flightId) == a &&
                tree.successor(
                    b.startTime, b.flightId) == c);

            // TEST 8: Root deletion with two children
            boolean rootDeleted = tree.delete(b);

            check("BST two-child root deletion",
                rootDeleted &&
                tree.size() == 2 &&
                tree.search(
                    b.startTime, b.flightId) == null &&
                tree.search(
                    a.startTime, a.flightId) == a &&
                tree.search(
                    c.startTime, c.flightId) == c);

            // TEST 9: Exact boundary nonoverlap
            Flight boundary = flight("BOUNDARY", "R1",
                "2026-11-27 09:05",
                "2026-11-27 09:10", 1);

            check("Exact-boundary nonoverlap",
                tree.insert(boundary));

            // TEST 10: Conflict rejection
            Flight overlap = flight("OVERLAP", "R1",
                "2026-11-27 09:02",
                "2026-11-27 09:07", 1);

            check("Conflicting insertion rejected",
                !tree.insert(overlap));

            // TEST 11: Cross-runway independence
            AirportSystem separate = new AirportSystem();

            Flight other = flight("OTHER", "R2",
                "2026-11-27 09:00",
                "2026-11-27 09:05", 1);

            check("Cross-runway independence",
                separate.add(a) &&
                separate.add(other));

            // TEST 12: Scenario A
            airport.load(CSV);

            CrisisRecovery crisis =
                new CrisisRecovery(airport);

            crisis.runwayClosure(
                "R1",
                time("2026-11-27 09:00"),
                time("2026-11-27 11:00"));

            int delayed = 0;
            int cancelled = 0;
            long totalDelay = 0;

            for (Flight f :
                    airport.registry.getAllFlights()) {

                if (f.status.equals("DELAYED")) {
                    delayed++;
                    totalDelay += f.getDelay();
                }

                if (f.status.equals("CANCELLED"))
                    cancelled++;
            }

            check("Scenario A regression",
                delayed == 1 &&
                cancelled == 17 &&
                totalDelay == 114 &&
                airport.getRunway("R1").size() == 183 &&
                airport.checkConsistency());

            // TEST 13: Maximum subarray
            int[] load = DisruptionAnalysis.buildLoad(
                airport, LocalDate.of(2026, 11, 27));

            DisruptionAnalysis.Result dc =
                DisruptionAnalysis.maximumSubarray(load);

            DisruptionAnalysis.Result bf =
                DisruptionAnalysis.bruteForce(load);

            check("Maximum subarray reference match",
                dc.sum == 18 &&
                dc.sum == bf.sum &&
                dc.left == bf.left &&
                dc.right == bf.right);

            // TEST 14: Scenario B
            airport.load(CSV);

            LocalDateTime alternative =
                crisis.emergencyInsert(false);

            boolean notInserted =
                airport.find("EM90001") == null;

            crisis.emergencyInsert(true);

            Flight emergency =
                airport.find("EM90001");

            check("Scenario B regression",
                notInserted &&
                alternative != null &&
                alternative.equals(
                    time("2026-11-27 23:20")) &&
                emergency != null &&
                emergency.getDelay() == 860 &&
                airport.registry.size() == 1001 &&
                airport.checkConsistency());

            // TEST 15: Scenario C
            airport.load(CSV);

            crisis.massCancel(
                time("2026-11-27 14:00"),
                time("2026-11-27 15:00"));

            cancelled = 0;

            for (Flight f :
                    airport.registry.getAllFlights()) {

                if (f.status.equals("CANCELLED"))
                    cancelled++;
            }

            check("Scenario C regression",
                cancelled == 45 &&
                airport.registry.size() == 1000 &&
                airport.checkConsistency());

            // TEST 16: Counting sort stability
            ArrayList<Flight> input = new ArrayList<>();

            input.add(c);
            input.add(a);
            input.add(b);
            input.add(other);

            ArrayList<Flight> sorted =
                SortingAlgorithms.countingSort(
                    input, false);

            check("Counting sort stability",
                sorted.size() == 4 &&
                sorted.get(0) == a &&
                sorted.get(1) == other &&
                sorted.get(2) == b &&
                sorted.get(3) == c);

            // TEST 17: Radix sort
            ArrayList<Flight> ids =
                SortingAlgorithms.radixSort(
                    input, false);

            check("Radix sort lexicographic order",
                ids.size() == input.size() &&
                SortingAlgorithms.isIdSorted(ids));

            // TEST 18: Strassen odd dimension
            Random random = new Random(42);

            long[][] x =
                MatrixTest.randomMatrix(5, random);

            long[][] y =
                MatrixTest.randomMatrix(5, random);

            check("Strassen odd-dimension match",
                MatrixAlgorithms.equal(
                    MatrixAlgorithms.classical(x, y),
                    MatrixAlgorithms.strassen(x, y, 1)));

            // TEST 19: All-zero maximum subarray
            DisruptionAnalysis.Result zero =
                DisruptionAnalysis.maximumSubarray(
                    new int[288]);

            check("All-zero disruption array",
                zero.sum == 0 &&
                zero.left == 0 &&
                zero.right == 0);

            // TEST 20: Perfect hashing
            PerfectHashing perfect =
                new PerfectHashing();

            int[] rules = {
                101, 107, 113, 127, 131,
                149, 157, 163, 173, 181,
                193, 211, 223, 227, 239,
                251, 263, 269, 277, 283
            };

            boolean perfectResult = true;

            for (int id : rules)
                perfectResult &= perfect.contains(id);

            perfectResult &= !perfect.contains(999);

            check("Perfect hashing lookups",
                perfectResult);

            // TEST 21: Update consistency
            airport.load(CSV);

            Flight f = airport.find("B610505");

            boolean cancelledFlight =
                airport.cancel(f.flightId);

            check("Registry/BST update consistency",
                cancelledFlight &&
                airport.find(f.flightId) == f &&
                f.status.equals("CANCELLED") &&
                airport.checkConsistency());

            // TEST 22: Successful rescheduling
            AirportSystem small = new AirportSystem();

            Flight movable = flight("MOVE1", "R1",
                "2026-11-27 09:00",
                "2026-11-27 09:05", 1);

            small.add(movable);

            boolean moved = small.reschedule(
                "MOVE1", time("2026-11-27 10:00"));

            check("Reschedule consistency",
                moved &&
                movable.getDelay() == 60 &&
                movable.getDuration() == 5 &&
                small.checkConsistency());

            // TEST 23: Duplicate CSV record
            Path temporary =
                Files.createTempFile("airport-test", ".csv");

            String header =
                "flight_id,airline,origin,destination,runway,"
                + "start_time,end_time,priority,status\n";

            String row =
                "DUP1,AA,JFK,BOS,R1,2026-11-27 09:00,"
                + "2026-11-27 09:05,1,SCHEDULED\n";

            boolean rejected = false;

            try {

                Files.write(temporary,
                    (header + row + row)
                    .getBytes(StandardCharsets.UTF_8));

                try {
                    Main.loadCSV(temporary.toString());
                } catch (IllegalArgumentException e) {
                    rejected = e.getMessage()
                                .contains("Duplicate ID");
                }

            } finally {
                Files.deleteIfExists(temporary);
            }

            check("Duplicate CSV record rejected",
                rejected);

        } catch (Exception e) {

            failed++;
            e.printStackTrace();
        }

        System.out.println("\n==========================");
        System.out.println("     FINAL TEST SUMMARY");
        System.out.println("==========================");
        System.out.println("Passed: " + passed);
        System.out.println("Failed: " + failed);
        System.out.println("Total: " + (passed + failed));

        if (failed == 0 && passed == 23) {
            System.out.println("ALL TESTS PASSED");
        } else {
            System.out.println("TESTING INCOMPLETE OR FAILED");
            System.exit(1);
        }
    }
}