package airport;

import java.util.ArrayList;
import java.util.Random;

public class MatrixTest {

    public static long[][] randomMatrix(
            int n, Random random) {

        long[][] matrix = new long[n][n];

        for (int i = 0; i < n; i++)
            for (int j = 0; j < n; j++)
                matrix[i][j] = random.nextInt(10);

        return matrix;
    }

    public static void main(String[] args) {

        try {

            AirportSystem airport = new AirportSystem();

            airport.load("airport_flights.csv");

            ArrayList<Flight> flights =
                airport.registry.getAllFlights();

            ArrayList<String> airports =
                MatrixAlgorithms.getAirports(flights);

            long[][] a =
                MatrixAlgorithms.buildMatrix(flights, airports);

            System.out.println("\n=== AIRPORT MATRIX ===");

            System.out.println("Airports: " + airports);

            System.out.println("Matrix dimension: "
                + a.length + " x " + a.length);

            long total = 0;

            for (long[] row : a)
                for (long value : row)
                    total += value;

            System.out.println("Total flight counts: " + total);

            System.out.println("\nOriginal matrix:");

            MatrixAlgorithms.printMatrix(a);

            long[][] classical =
                MatrixAlgorithms.classical(a, a);

            long[][] strassen =
                MatrixAlgorithms.strassen(a, a);

            System.out.println("\nTwo-leg route-count matrix:");

            MatrixAlgorithms.printMatrix(strassen);

            System.out.println("\nOfficial dataset comparison: "
                + (MatrixAlgorithms.equal(classical, strassen)
                    ? "PASS" : "FAIL"));

            System.out.println("\n=== CORRECTNESS TESTS ===");

            Random random = new Random(42);

            int[] sizes = {1, 2, 3, 5, 8, 17, 32, 33, 64};

            for (int n : sizes) {

                long[][] x = randomMatrix(n, random);
                long[][] y = randomMatrix(n, random);

                long[][] c1 =
                    MatrixAlgorithms.classical(x, y);

                long[][] c2 =
                    MatrixAlgorithms.strassen(x, y, 1);

                System.out.println(
                    n + " x " + n + ": "
                    + (MatrixAlgorithms.equal(c1, c2)
                        ? "PASS" : "FAIL"));
            }

        } catch (Exception e) {

            e.printStackTrace();
        }
    }
}