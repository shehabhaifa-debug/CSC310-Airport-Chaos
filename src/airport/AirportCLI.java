package airport;

import java.util.Scanner;
import java.util.ArrayList;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.io.BufferedReader;
import java.io.FileReader;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class AirportCLI {

    private final AirportSystem airport =
        new AirportSystem();

    private final CrisisRecovery crisis =
        new CrisisRecovery(airport);

    private boolean trace = false;

    private LocalDateTime time(String value) {
        return LocalDateTime.parse(value, Flight.FORMAT);
    }

    private void menu() {

        System.out.println("\n================================");
        System.out.println("          AIRPORT CHAOS");
        System.out.println("================================");
        System.out.println("1.  Load CSV");
        System.out.println("2.  List runway");
        System.out.println("3.  Find flight");
        System.out.println("4.  Add flight");
        System.out.println("5.  Cancel flight");
        System.out.println("6.  Reschedule flight");
        System.out.println("7.  Check conflict");
        System.out.println("8.  Runway closure");
        System.out.println("9.  Emergency insertion");
        System.out.println("10. Mass cancellation");
        System.out.println("11. Sort by priority");
        System.out.println("12. Sort by ID");
        System.out.println("13. Disruption analysis");
        System.out.println("14. Matrix multiplication");
        System.out.println("15. Perfect hashing");
        System.out.println("16. Statistics");
        System.out.println("17. Toggle TRACE");
        System.out.println("18. Run batch file");
        System.out.println("19. Benchmark");
        System.out.println("0.  Exit");
        System.out.print("Choose an option: ");
    }

    private String ask(Scanner scanner, String prompt) {

        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private String quoted(String text) {
        return "\"" + text + "\"";
    }

    public void start() {

        Scanner scanner = new Scanner(System.in);

        while (true) {

            menu();

            String choice = scanner.nextLine().trim();

            try {

                switch (choice) {

                    case "1":
                        execute("LOAD " + quoted(
                            ask(scanner, "CSV filename: ")));
                        break;

                    case "2":
                        execute("LIST_RUNWAY " +
                            ask(scanner, "Runway: "));
                        break;

                    case "3":
                        execute("FIND " +
                            ask(scanner, "Flight ID: "));
                        break;

                    case "4":

                        String id = ask(scanner, "Flight ID: ");
                        String airline = ask(scanner, "Airline: ");
                        String origin = ask(scanner, "Origin: ");
                        String destination =
                            ask(scanner, "Destination: ");
                        String runway = ask(scanner, "Runway: ");
                        String start = ask(scanner, "Start time: ");
                        String end = ask(scanner, "End time: ");
                        String priority = ask(scanner, "Priority: ");

                        execute("ADD " + id + " " + airline
                            + " " + origin + " " + destination
                            + " " + runway
                            + " " + quoted(start)
                            + " " + quoted(end)
                            + " " + priority);
                        break;

                    case "5":
                        execute("CANCEL " +
                            ask(scanner, "Flight ID: "));
                        break;

                    case "6":
                        execute("RESCHEDULE " +
                            ask(scanner, "Flight ID: ") + " " +
                            quoted(ask(scanner, "New start: ")));
                        break;

                    case "7":
                        execute("CHECK_CONFLICT " +
                            ask(scanner, "Runway: ") + " " +
                            quoted(ask(scanner, "Start time: ")) +
                            " " +
                            quoted(ask(scanner, "End time: ")));
                        break;

                    case "8":
                        execute("RUNWAY_CLOSURE " +
                            ask(scanner, "Runway: ") + " " +
                            quoted(ask(scanner, "Closure start: "))
                            + " " +
                            quoted(ask(scanner, "Closure end: ")));
                        break;

                    case "9":

                        LocalDateTime candidate =
                            crisis.emergencyInsert(false);

                        if (candidate != null &&
                            airport.find("EM90001") == null) {

                            String answer = ask(scanner,
                                "Accept alternative? (yes/no): ");

                            if (answer.equalsIgnoreCase("yes"))
                                crisis.emergencyInsert(true);
                        }
                        break;

                    case "10":
                        execute("MASS_CANCEL " +
                            quoted(ask(scanner, "Start time: "))
                            + " " +
                            quoted(ask(scanner, "End time: ")));
                        break;

                    case "11":
                        execute("SORT_PRIORITY");
                        break;

                    case "12":
                        execute("SORT_ID");
                        break;

                    case "13":
                        execute("ANALYZE");
                        break;

                    case "14":
                        execute("MATRIX");
                        break;

                    case "15":
                        execute("PERFECT_HASH");
                        break;

                    case "16":
                        execute("STATS");
                        break;

                    case "17":
                        execute("TRACE " +
                            (trace ? "OFF" : "ON"));
                        break;

                    case "18":
                        runBatch(ask(scanner, "Batch filename: "));
                        break;

                    case "19":
                        execute("BENCHMARK");
                        break;

                    case "0":
                        System.out.println("Goodbye!");
                        return;

                    default:
                        System.out.println("Invalid option.");
                }

            } catch (Exception e) {

                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private ArrayList<String> tokenize(String line) {

        ArrayList<String> tokens = new ArrayList<>();

        Matcher matcher = Pattern.compile(
            "\"([^\"]*)\"|(\\S+)").matcher(line);

        while (matcher.find()) {

            tokens.add(matcher.group(1) != null
                ? matcher.group(1)
                : matcher.group(2));
        }

        return tokens;
    }

    private void require(ArrayList<String> tokens, int n) {

        if (tokens.size() != n)
            throw new IllegalArgumentException(
                "Incorrect number of arguments");
    }

    public void execute(String line) throws Exception {

        ArrayList<String> t = tokenize(line);

        if (t.isEmpty())
            return;

        switch (t.get(0).toUpperCase()) {

            case "LOAD":
                require(t, 2);
                airport.load(t.get(1));
                airport.setTrace(trace);
                break;

            case "LIST_RUNWAY":
                require(t, 2);
                airport.listRunway(t.get(1));
                break;

            case "FIND":
                require(t, 2);
                Flight found = airport.find(t.get(1));

                System.out.println(found == null
                    ? "Flight not found."
                    : found.toString());
                break;

            case "ADD":
                require(t, 9);

                Flight flight = new Flight(
                    t.get(1), t.get(2), t.get(3),
                    t.get(4), t.get(5),
                    time(t.get(6)), time(t.get(7)),
                    Integer.parseInt(t.get(8)),
                    "SCHEDULED"
                );

                System.out.println(airport.add(flight)
                    ? "Flight added."
                    : "Rejected: duplicate ID or conflict.");
                break;

            case "CANCEL":
                require(t, 2);

                System.out.println(airport.cancel(t.get(1))
                    ? "Flight cancelled."
                    : "Cancellation failed.");
                break;

            case "RESCHEDULE":
                require(t, 3);

                System.out.println(
                    airport.reschedule(t.get(1), time(t.get(2)))
                    ? "Flight rescheduled."
                    : "Rescheduling failed.");
                break;

            case "CHECK_CONFLICT":
                require(t, 4);

                ArrayList<Flight> conflicts =
                    airport.checkConflict(
                        t.get(1), time(t.get(2)), time(t.get(3)));

                if (conflicts.isEmpty())
                    System.out.println("No conflicts.");
                else
                    for (Flight f : conflicts)
                        System.out.println("Conflict: " + f);
                break;

            case "RUNWAY_CLOSURE":
                require(t, 4);

                crisis.runwayClosure(
                    t.get(1), time(t.get(2)), time(t.get(3)));
                break;

            case "EMERGENCY_INSERT":

                if (t.size() == 1)
                    crisis.emergencyInsert(false);

                else if (t.size() == 2 &&
                         t.get(1).equalsIgnoreCase("ACCEPT"))
                    crisis.emergencyInsert(true);

                else
                    throw new IllegalArgumentException(
                        "Use EMERGENCY_INSERT or EMERGENCY_INSERT ACCEPT");
                break;

            case "MASS_CANCEL":
                require(t, 3);

                crisis.massCancel(time(t.get(1)), time(t.get(2)));
                break;

            case "SORT_PRIORITY":
                require(t, 1);

                printFlights(SortingAlgorithms.countingSort(
                    airport.registry.getAllFlights(), trace));
                break;

            case "SORT_ID":
                require(t, 1);

                printFlights(SortingAlgorithms.radixSort(
                    airport.registry.getAllFlights(), trace));
                break;

            case "ANALYZE":

                if (t.size() > 2)
                    throw new IllegalArgumentException(
                        "Use ANALYZE or ANALYZE YYYY-MM-DD");

                LocalDate date = t.size() == 2
                    ? LocalDate.parse(t.get(1))
                    : LocalDate.of(2026, 11, 27);

                DisruptionAnalysis.analyze(airport, date);
                break;

            case "MATRIX":
                require(t, 1);
                matrixReport();
                break;

            case "PERFECT_HASH":
                require(t, 1);
                PerfectHashing.main(new String[0]);
                break;

            case "STATS":
                require(t, 1);
                airport.printStats();

                System.out.println("Consistency: " +
                    (airport.checkConsistency() ? "PASS" : "FAIL"));
                break;

            case "TRACE":
                require(t, 2);

                if (!t.get(1).equalsIgnoreCase("ON") &&
                    !t.get(1).equalsIgnoreCase("OFF"))
                    throw new IllegalArgumentException(
                        "TRACE requires ON or OFF");

                trace = t.get(1).equalsIgnoreCase("ON");

                airport.setTrace(trace);

                System.out.println("TRACE: " +
                    (trace ? "ON" : "OFF"));
                break;

            case "BENCHMARK":
                require(t, 1);
                Benchmark.runAll();
                break;

            default:
                throw new IllegalArgumentException(
                    "Unknown command: " + t.get(0));
        }
    }

    private void printFlights(ArrayList<Flight> flights) {

        for (Flight f : flights)
            System.out.println(f);

        System.out.println("Total flights: " + flights.size());
    }

    private void matrixReport() {

        ArrayList<Flight> flights =
            airport.registry.getAllFlights();

        ArrayList<String> airports =
            MatrixAlgorithms.getAirports(flights);

        long[][] a =
            MatrixAlgorithms.buildMatrix(flights, airports);

        System.out.println("Airports: " + airports);
        System.out.println("Flight-count matrix:");

        MatrixAlgorithms.printMatrix(a);

        long[][] classical =
            MatrixAlgorithms.classical(a, a);

        long[][] strassen =
            MatrixAlgorithms.strassen(a, a);

        System.out.println("Two-leg route-count proxy:");

        MatrixAlgorithms.printMatrix(strassen);

        System.out.println("Matrix comparison: " +
            (MatrixAlgorithms.equal(classical, strassen)
                ? "PASS" : "FAIL"));
    }

    public void runBatch(String filename) throws Exception {

        try (BufferedReader reader =
                new BufferedReader(new FileReader(filename))) {

            String line;
            int number = 0;

            while ((line = reader.readLine()) != null) {

                number++;

                line = line.trim();

                if (line.isEmpty() || line.startsWith("#"))
                    continue;

                System.out.println("\n> " + line);

                try {

                    execute(line);

                } catch (Exception e) {

                    System.out.println("Line " + number
                        + " error: " + e.getMessage());
                }
            }
        }

        System.out.println("Batch execution finished.");
    }
}