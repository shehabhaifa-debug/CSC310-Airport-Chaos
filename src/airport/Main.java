package airport;

import java.io.BufferedReader;
import java.io.FileReader;
import java.time.LocalDateTime;

public class Main {

    public static FlightHashTable loadCSV(String filename)
            throws Exception {

        FlightHashTable registry = new FlightHashTable();

        try (BufferedReader reader =
                new BufferedReader(new FileReader(filename))) {

            String header = reader.readLine();

            String expectedHeader =
                "flight_id,airline,origin,destination,runway,"
                + "start_time,end_time,priority,status";

            if (!expectedHeader.equals(header))
                throw new IllegalArgumentException(
                    "Invalid CSV header");

            String line;
            int lineNumber = 1;

            while ((line = reader.readLine()) != null) {

                lineNumber++;

                if (line.trim().isEmpty())
                    continue;

                try {

                    String[] data = line.split(",", -1);

                    if (data.length != 9)
                        throw new IllegalArgumentException(
                            "Invalid number of columns");

                    if (!data[8].equals("SCHEDULED"))
                        throw new IllegalArgumentException(
                            "Invalid initial status");

                    Flight flight = new Flight(
                        data[0],
                        data[1],
                        data[2],
                        data[3],
                        data[4],
                        LocalDateTime.parse(data[5], Flight.FORMAT),
                        LocalDateTime.parse(data[6], Flight.FORMAT),
                        Integer.parseInt(data[7]),
                        data[8]
                    );

                    if (!registry.insert(flight))
                        throw new IllegalArgumentException(
                            "Duplicate ID: " + data[0]);

                } catch (Exception e) {

                    throw new IllegalArgumentException(
                        "Error at CSV line " + lineNumber
                        + ": " + e.getMessage(), e);
                }
            }
        }

        return registry;
    }

    public static void main(String[] args) {

        AirportCLI cli = new AirportCLI();

        try {

            if (args.length > 0)
                cli.runBatch(args[0]);
            else
                cli.start();

        } catch (Exception e) {

            System.out.println("Error: " + e.getMessage());
        }
    }
}