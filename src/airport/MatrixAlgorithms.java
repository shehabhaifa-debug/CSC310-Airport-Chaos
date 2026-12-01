package airport;

import java.util.ArrayList;

public class MatrixAlgorithms {

    public static final int CUTOFF = 32;

    public static ArrayList<String> getAirports(
            ArrayList<Flight> flights) {

        ArrayList<String> airports = new ArrayList<>();

        for (Flight f : flights) {

            if (!airports.contains(f.origin))
                airports.add(f.origin);

            if (!airports.contains(f.destination))
                airports.add(f.destination);
        }

        // Insertion sort for airport codes
        for (int i = 1; i < airports.size(); i++) {

            String current = airports.get(i);
            int j = i - 1;

            while (j >= 0 &&
                   airports.get(j).compareTo(current) > 0) {

                airports.set(j + 1, airports.get(j));
                j--;
            }

            airports.set(j + 1, current);
        }

        return airports;
    }

    public static long[][] buildMatrix(
            ArrayList<Flight> flights,
            ArrayList<String> airports) {

        int n = airports.size();

        long[][] matrix = new long[n][n];

        for (Flight f : flights) {

            int row = airports.indexOf(f.origin);
            int col = airports.indexOf(f.destination);

            matrix[row][col]++;
        }

        return matrix;
    }

    public static long[][] classical(
            long[][] a, long[][] b) {

        int n = a.length;

        long[][] c = new long[n][n];

        for (int i = 0; i < n; i++) {

            for (int j = 0; j < n; j++) {

                for (int k = 0; k < n; k++) {

                    c[i][j] += a[i][k] * b[k][j];
                }
            }
        }

        return c;
    }

    private static long[][] add(
            long[][] a, long[][] b) {

        int n = a.length;
        long[][] c = new long[n][n];

        for (int i = 0; i < n; i++)
            for (int j = 0; j < n; j++)
                c[i][j] = a[i][j] + b[i][j];

        return c;
    }

    private static long[][] subtract(
            long[][] a, long[][] b) {

        int n = a.length;
        long[][] c = new long[n][n];

        for (int i = 0; i < n; i++)
            for (int j = 0; j < n; j++)
                c[i][j] = a[i][j] - b[i][j];

        return c;
    }

    private static long[][] split(
            long[][] matrix,
            int row, int col, int size) {

        long[][] result = new long[size][size];

        for (int i = 0; i < size; i++)
            for (int j = 0; j < size; j++)
                result[i][j] = matrix[row+i][col+j];

        return result;
    }

    private static void join(
            long[][] source, long[][] target,
            int row, int col) {

        for (int i = 0; i < source.length; i++)
            for (int j = 0; j < source.length; j++)
                target[row+i][col+j] = source[i][j];
    }

    public static long[][] strassen(
            long[][] a, long[][] b) {

        return strassen(a, b, CUTOFF);
    }

    public static long[][] strassen(
            long[][] a, long[][] b, int cutoff) {

        if (cutoff < 1)
            throw new IllegalArgumentException(
                "Invalid cutoff");

        int n = a.length;

        if (n == 0)
            return new long[0][0];

        int size = 1;

        while (size < n)
            size *= 2;

        // Zero-padding
        long[][] paddedA = new long[size][size];
        long[][] paddedB = new long[size][size];

        for (int i = 0; i < n; i++) {

            for (int j = 0; j < n; j++) {

                paddedA[i][j] = a[i][j];
                paddedB[i][j] = b[i][j];
            }
        }

        long[][] paddedResult =
            recursiveStrassen(paddedA, paddedB, cutoff);

        // Crop back to original dimensions
        long[][] result = new long[n][n];

        for (int i = 0; i < n; i++)
            for (int j = 0; j < n; j++)
                result[i][j] = paddedResult[i][j];

        return result;
    }

    private static long[][] recursiveStrassen(
            long[][] a, long[][] b, int cutoff) {

        int n = a.length;

        if (n <= cutoff)
            return classical(a, b);

        int h = n / 2;

        long[][] a11 = split(a, 0, 0, h);
        long[][] a12 = split(a, 0, h, h);
        long[][] a21 = split(a, h, 0, h);
        long[][] a22 = split(a, h, h, h);

        long[][] b11 = split(b, 0, 0, h);
        long[][] b12 = split(b, 0, h, h);
        long[][] b21 = split(b, h, 0, h);
        long[][] b22 = split(b, h, h, h);

        // Seven Strassen subproducts

        long[][] m1 = recursiveStrassen(
            add(a11, a22), add(b11, b22), cutoff);

        long[][] m2 = recursiveStrassen(
            add(a21, a22), b11, cutoff);

        long[][] m3 = recursiveStrassen(
            a11, subtract(b12, b22), cutoff);

        long[][] m4 = recursiveStrassen(
            a22, subtract(b21, b11), cutoff);

        long[][] m5 = recursiveStrassen(
            add(a11, a12), b22, cutoff);

        long[][] m6 = recursiveStrassen(
            subtract(a21, a11),
            add(b11, b12), cutoff);

        long[][] m7 = recursiveStrassen(
            subtract(a12, a22),
            add(b21, b22), cutoff);

        long[][] c11 = add(
            subtract(add(m1, m4), m5), m7);

        long[][] c12 = add(m3, m5);

        long[][] c21 = add(m2, m4);

        long[][] c22 = add(
            add(subtract(m1, m2), m3), m6);

        long[][] result = new long[n][n];

        join(c11, result, 0, 0);
        join(c12, result, 0, h);
        join(c21, result, h, 0);
        join(c22, result, h, h);

        return result;
    }

    public static boolean equal(
            long[][] a, long[][] b) {

        if (a.length != b.length)
            return false;

        for (int i = 0; i < a.length; i++)
            for (int j = 0; j < a.length; j++)
                if (a[i][j] != b[i][j])
                    return false;

        return true;
    }

    public static void printMatrix(long[][] matrix) {

        for (long[] row : matrix) {

            for (long value : row)
                System.out.printf("%6d", value);

            System.out.println();
        }
    }
}