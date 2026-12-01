package airport;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class AnalysisTest {

    public static void main(String[] args) {

        try {

            AirportSystem airport = new AirportSystem();

            LocalDate date = LocalDate.of(2026, 11, 27);

            airport.load("airport_flights.csv");

            System.out.println("\n--- No Disruptions ---");

            DisruptionAnalysis.analyze(airport, date);

            CrisisRecovery crisis =
                new CrisisRecovery(airport);

            crisis.runwayClosure(
                "R1",
                LocalDateTime.parse(
                    "2026-11-27 09:00", Flight.FORMAT),
                LocalDateTime.parse(
                    "2026-11-27 11:00", Flight.FORMAT)
            );

            System.out.println("\n--- After Runway Closure ---");

            DisruptionAnalysis.analyze(airport, date);

            airport.load("airport_flights.csv");

            crisis.massCancel(
                LocalDateTime.parse(
                    "2026-11-27 14:00", Flight.FORMAT),
                LocalDateTime.parse(
                    "2026-11-27 15:00", Flight.FORMAT)
            );

            System.out.println("\n--- After Mass Cancellation ---");

            DisruptionAnalysis.analyze(airport, date);

            int[] example = {-2, 3, -1, 5, -4};

            DisruptionAnalysis.Result result =
                DisruptionAnalysis.maximumSubarray(example);

            System.out.println("\n--- General Array Test ---");

            System.out.println("Maximum sum: " + result.sum);

            System.out.println(result.sum == 7 &&
                result.left == 1 && result.right == 3
                ? "PASS" : "FAIL");

        } catch (Exception e) {

            e.printStackTrace();
        }
    }
}