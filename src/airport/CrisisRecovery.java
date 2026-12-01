package airport;

import java.time.LocalDateTime;
import java.util.ArrayList;

public class CrisisRecovery {

    private final AirportSystem airport;

    public CrisisRecovery(AirportSystem airport) {
        this.airport = airport;
    }

    private int compare(Flight a, Flight b) {

        int cmp = Integer.compare(a.priority, b.priority);

        if (cmp != 0)
            return cmp;

        cmp = a.originalStartTime.compareTo(
                b.originalStartTime);

        if (cmp != 0)
            return cmp;

        return a.flightId.compareTo(b.flightId);
    }

    private void orderFlights(ArrayList<Flight> flights) {  

        for (int i = 1; i < flights.size(); i++) {

            Flight current = flights.get(i);
            int j = i - 1;

            while (j >= 0 &&
                   compare(flights.get(j), current) > 0) {

                flights.set(j + 1, flights.get(j));
                j--;
            }

            flights.set(j + 1, current);
        }
    }

    public void runwayClosure(String runway,
                              LocalDateTime start,
                              LocalDateTime end) {

        if (!start.isBefore(end))
            throw new IllegalArgumentException(
                "Invalid closure interval");

        RunwayBST tree = airport.getRunway(runway);

        ArrayList<Flight> affected =
            tree.conflicts(start, end);

        orderFlights(affected);

        int delayed = 0;
        int cancelled = 0;
        long totalDelay = 0;

        System.out.println("\n=== RUNWAY CLOSURE ===");
        System.out.println("Runway: " + runway);
        System.out.println("From: " + start.format(Flight.FORMAT));
        System.out.println("To: " + end.format(Flight.FORMAT));

        for (Flight f : affected) {

            System.out.println("Affected: " + f);
            tree.delete(f);
        }

        for (Flight f : affected) {

            LocalDateTime oldStart = f.startTime;
            LocalDateTime oldEnd = f.endTime;

            LocalDateTime candidate = end;

            LocalDateTime limit =
                f.originalStartTime.plusMinutes(120);

            boolean placed = false;

            while (!candidate.isAfter(limit)) {

                LocalDateTime candidateEnd =
                    candidate.plusMinutes(f.getDuration());

                if (!tree.hasConflict(candidate,
                        candidateEnd, f.flightId)) {

                    f.startTime = candidate;
                    f.endTime = candidateEnd;
                    f.status = "DELAYED";

                    if (!tree.insert(f))
                        throw new IllegalStateException(
                            "Recovery insertion failed");

                    delayed++;
                    totalDelay += f.getDelay();
                    placed = true;

                    break;
                }

                candidate = candidate.plusMinutes(5);
            }

            if (!placed) {

                f.status = "CANCELLED";
                cancelled++;
            }

            System.out.println(
                f.flightId
                + " | Old: "
                + oldStart.format(Flight.FORMAT)
                + " - " + oldEnd.format(Flight.FORMAT)
                + " | New: "
                + (placed
                    ? f.startTime.format(Flight.FORMAT)
                      + " - " + f.endTime.format(Flight.FORMAT)
                    : "NONE")
                + " | " + f.status
            );
        }

        printSummary(affected.size(), delayed,
                     cancelled, totalDelay);
    }

    public LocalDateTime emergencyInsert(
            boolean acceptAlternative) {

        String id = "EM90001";

        if (airport.find(id) != null) {

            System.out.println("Duplicate emergency ID");
            return null;
        }

        LocalDateTime start = LocalDateTime.parse(
            "2026-11-27 09:00", Flight.FORMAT);

        LocalDateTime end = start.plusMinutes(5);

        System.out.println("\n=== EMERGENCY INSERT ===");

        ArrayList<Flight> conflicts =
            airport.checkConflict("R1", start, end);

        LocalDateTime candidate = start;

        if (!conflicts.isEmpty()) {

            System.out.println("Original slot conflicts with:");

            for (Flight f : conflicts)
                System.out.println(f);

            do {

                candidate = candidate.plusMinutes(5);

            } while (airport.getRunway("R1")
                .hasConflict(candidate,
                    candidate.plusMinutes(5), id));

            System.out.println(
                "Earliest available slot: "
                + candidate.format(Flight.FORMAT)
            );

            if (!acceptAlternative) {

                System.out.println("Awaiting confirmation.");
                return candidate;
            }

        } else {

            System.out.println("No conflict.");
        }

        Flight emergency = new Flight(
            id, "EM", "JFK", "BOS", "R1",
            start, end, 1, "SCHEDULED"
        );

        emergency.startTime = candidate;
        emergency.endTime = candidate.plusMinutes(5);

        if (!candidate.equals(start))
            emergency.status = "DELAYED";

        if (airport.add(emergency)) {

            System.out.println("Emergency inserted:");
            System.out.println(emergency);

            printSummary(
                1,
                emergency.status.equals("DELAYED") ? 1 : 0,
                0,
                emergency.getDelay()
            );

        } else {

            System.out.println("Insertion failed.");
        }

        return candidate;
    }

    public void massCancel(LocalDateTime start,
                           LocalDateTime end) {

        if (!start.isBefore(end))
            throw new IllegalArgumentException(
                "Invalid cancellation interval");

        System.out.println("\n=== MASS CANCELLATION ===");

        int cancelled = 0;

        for (int i = 1; i <= 5; i++) {

            String runway = "R" + i;

            ArrayList<Flight> affected =
                airport.getRunway(runway)
                       .rangeSearch(start, end);

            for (Flight f : affected) {

                if (airport.cancel(f.flightId)) {

                    cancelled++;

                    System.out.println(
                        f.flightId + " | " + runway
                        + " | Old: "
                        + f.startTime.format(Flight.FORMAT)
                        + " - "
                        + f.endTime.format(Flight.FORMAT)
                        + " | New: NONE | CANCELLED"
                    );
                }
            }
        }

        printSummary(cancelled, 0, cancelled, 0);
    }

    private void printSummary(int affected,
                              int delayed,
                              int cancelled,
                              long totalDelay) {

        System.out.println("\n--- Crisis Summary ---");
        System.out.println("Affected: " + affected);
        System.out.println("Delayed: " + delayed);
        System.out.println("Cancelled: " + cancelled);
        System.out.println("Total delay minutes: "
                           + totalDelay);

        System.out.println("Consistency: "
            + (airport.checkConsistency()
                ? "PASS" : "FAIL"));
    }
}