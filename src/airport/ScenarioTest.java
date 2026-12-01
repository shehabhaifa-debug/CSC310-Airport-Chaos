package airport;

import java.time.LocalDateTime;

public class ScenarioTest {

    private static LocalDateTime time(String value) {

        return LocalDateTime.parse(value, Flight.FORMAT);
    }

    public static void main(String[] args) {

        try {

            AirportSystem airport = new AirportSystem();

            CrisisRecovery crisis = new CrisisRecovery(airport);

            // SCENARIO A
            System.out.println("\n==========================");
            System.out.println("SCENARIO A: RUNWAY CLOSURE");
            System.out.println("==========================");

            airport.load("airport_flights.csv");

            crisis.runwayClosure(
                "R1",
                time("2026-11-27 09:00"),
                time("2026-11-27 11:00")
            );

            airport.printStats();

            // SCENARIO B
            System.out.println("\n==========================");
            System.out.println("SCENARIO B: EMERGENCY INSERT");
            System.out.println("==========================");

            airport.load("airport_flights.csv");

            System.out.println("Checking proposed slot...");
            crisis.emergencyInsert(false);

            System.out.println("\nAccepting alternative slot...");
            crisis.emergencyInsert(true);

            airport.printStats();

            // SCENARIO C
            System.out.println("\n==========================");
            System.out.println("SCENARIO C: MASS CANCEL");
            System.out.println("==========================");

            airport.load("airport_flights.csv");

            crisis.massCancel(
                time("2026-11-27 14:00"),
                time("2026-11-27 15:00")
            );

            airport.printStats();

            System.out.println("\n==========================");
            System.out.println("ALL SCENARIOS EXECUTED");
            System.out.println("==========================");

        } catch (Exception e) {

            System.out.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}