package airport;

import java.time.LocalDateTime;
import java.util.ArrayList;

public class AirportSystem {

    FlightHashTable registry;
    RunwayBST[] runways;

    public AirportSystem() {

        registry = new FlightHashTable();
        initializeRunways();
    }

    private void initializeRunways() {

        runways = new RunwayBST[5];

        for (int i = 0; i < 5; i++) {
            runways[i] = new RunwayBST();
        }
    }

    public void load(String filename) throws Exception {

        FlightHashTable newRegistry = Main.loadCSV(filename);
        RunwayBST[] newRunways = new RunwayBST[5];

        for (int i = 0; i < 5; i++) {
            newRunways[i] = new RunwayBST();
        }

        for (Flight flight : newRegistry.getAllFlights()) {

            int index = runwayIndex(flight.runway);

            if (!newRunways[index].insert(flight)) {

                throw new IllegalArgumentException(
                    "Conflicting flight: " + flight.flightId
                );
            }
        }

        registry = newRegistry;
        runways = newRunways;

        System.out.println("Loaded " + registry.size()
                           + " flights successfully.");
    }

    private int runwayIndex(String runway) {

        if (!runway.matches("R[1-5]"))
            throw new IllegalArgumentException("Invalid runway");

        return runway.charAt(1) - '1';
    }

    public RunwayBST getRunway(String runway) {

        return runways[runwayIndex(runway)];
    }

    public Flight find(String id) {

        return registry.find(id);
    }

    public boolean add(Flight flight) {

        if (registry.find(flight.flightId) != null)
            return false;

        RunwayBST tree = getRunway(flight.runway);

        if (!tree.insert(flight))
            return false;

        if (!registry.insert(flight)) {

            tree.delete(flight);
            return false;
        }

        return true;
    }

    public boolean cancel(String id) {

        Flight flight = registry.find(id);

        if (flight == null || !flight.isActive())
            return false;

        if (!getRunway(flight.runway).delete(flight))
            return false;

        flight.status = "CANCELLED";

        return true;
    }

    public boolean reschedule(String id,
                              LocalDateTime newStart) {

        Flight flight = registry.find(id);

        if (flight == null || !flight.isActive())
            return false;

        if (newStart.isBefore(flight.originalStartTime))
            return false;

        RunwayBST tree = getRunway(flight.runway);

        LocalDateTime oldStart = flight.startTime;
        LocalDateTime oldEnd = flight.endTime;
        String oldStatus = flight.status;

        LocalDateTime newEnd =
            newStart.plusMinutes(flight.getDuration());

        if (!tree.delete(flight))
            return false;

        flight.startTime = newStart;
        flight.endTime = newEnd;

        flight.status =
            newStart.equals(flight.originalStartTime)
            ? "SCHEDULED" : "DELAYED";

        if (!tree.insert(flight)) {

            flight.startTime = oldStart;
            flight.endTime = oldEnd;
            flight.status = oldStatus;

            tree.insert(flight);

            return false;
        }

        return true;
    }

    public ArrayList<Flight> checkConflict(
            String runway,
            LocalDateTime start,
            LocalDateTime end) {

        if (!start.isBefore(end))
            throw new IllegalArgumentException(
                "Invalid time interval"
            );

        return getRunway(runway).conflicts(start, end);
    }

    public void listRunway(String runway) {

        for (Flight flight : getRunway(runway).inorder()) {
            System.out.println(flight);
        }
    }

    public void setTrace(boolean enabled) {

        registry.trace = enabled;

        for (RunwayBST tree : runways) {
            tree.trace = enabled;
        }
    }

    public void printStats() {

        registry.printStats();

        int scheduled = 0;
        int delayed = 0;
        int cancelled = 0;

        for (Flight flight : registry.getAllFlights()) {

            if (flight.status.equals("SCHEDULED"))
                scheduled++;

            else if (flight.status.equals("DELAYED"))
                delayed++;

            else if (flight.status.equals("CANCELLED"))
                cancelled++;
        }

        System.out.println("\n--- Runway Statistics ---");

        for (int i = 0; i < 5; i++) {

            System.out.println("R" + (i + 1)
                + ": " + runways[i].size()
                + " active flights");
        }

        System.out.println("\nScheduled: " + scheduled);
        System.out.println("Delayed: " + delayed);
        System.out.println("Cancelled: " + cancelled);
    }

    public boolean checkConsistency() {

        int active = 0;
        int treeCount = 0;

        for (Flight flight : registry.getAllFlights()) {

            Flight stored = getRunway(flight.runway)
                .search(flight.startTime, flight.flightId);

            if (flight.isActive()) {

                active++;

                if (stored != flight)
                    return false;

            } else if (stored != null) {

                return false;
            }
        }

        for (RunwayBST tree : runways) {

            Flight previous = null;

            for (Flight flight : tree.inorder()) {

                treeCount++;

                if (!flight.isActive())
                    return false;

                if (registry.find(flight.flightId) != flight)
                    return false;

                if (previous != null &&
                    previous.endTime.isAfter(flight.startTime))
                    return false;

                previous = flight;
            }
        }

        return active == treeCount;
    }
}