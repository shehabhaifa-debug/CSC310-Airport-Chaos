package airport;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Duration;

public class DisruptionAnalysis {

    public static class Result {

        int left;
        int right;
        int sum;

        Result(int left, int right, int sum) {
            this.left = left;
            this.right = right;
            this.sum = sum;
        }
    }

    public static int[] buildLoad(
            AirportSystem airport, LocalDate date) {

        int[] load = new int[288];

        LocalDateTime midnight = date.atStartOfDay();

        for (Flight f : airport.registry.getAllFlights()) {

            if (!f.status.equals("DELAYED") &&
                !f.status.equals("CANCELLED"))
                continue;

            if (!f.originalStartTime.toLocalDate().equals(date))
                continue;

            long minutes = Duration.between(
                midnight, f.originalStartTime
            ).toMinutes();

            int bucket = (int) (minutes / 5);

            load[bucket]++;
        }

        return load;
    }

    // Choose the best result using deterministic ties
    private static Result better(Result a, Result b) {

        if (a.sum != b.sum)
            return a.sum > b.sum ? a : b;

        if (a.left != b.left)
            return a.left < b.left ? a : b;

        return a.right <= b.right ? a : b;
    }

    public static Result maximumSubarray(int[] array) {

        if (array.length == 0)
            return new Result(-1, -1, 0);

        return divide(array, 0, array.length - 1);
    }

    private static Result divide(int[] array,
                                 int low, int high) {

        if (low == high)
            return new Result(low, high, array[low]);

        int mid = low + (high - low) / 2;

        Result left = divide(array, low, mid);

        Result right = divide(array, mid + 1, high);

        Result crossing = cross(array, low, mid, high);

        return better(better(left, right), crossing);
    }

    private static Result cross(int[] array,
                                int low, int mid, int high) {

        int sum = 0;
        int leftSum = Integer.MIN_VALUE;
        int bestLeft = mid;

        for (int i = mid; i >= low; i--) {

            sum += array[i];

            if (sum >= leftSum) {
                leftSum = sum;
                bestLeft = i;
            }
        }

        sum = 0;
        int rightSum = Integer.MIN_VALUE;
        int bestRight = mid + 1;

        for (int i = mid + 1; i <= high; i++) {

            sum += array[i];

            if (sum > rightSum) {
                rightSum = sum;
                bestRight = i;
            }
        }

        return new Result(
            bestLeft, bestRight, leftSum + rightSum
        );
    }

    // O(n^2) reference implementation
    public static Result bruteForce(int[] array) {

        if (array.length == 0)
            return new Result(-1, -1, 0);

        Result best =
            new Result(0, 0, Integer.MIN_VALUE);

        for (int i = 0; i < array.length; i++) {

            int sum = 0;

            for (int j = i; j < array.length; j++) {

                sum += array[j];

                best = better(
                    best, new Result(i, j, sum)
                );
            }
        }

        return best;
    }

    public static void analyze(
            AirportSystem airport, LocalDate date) {

        int[] load = buildLoad(airport, date);

        Result result = maximumSubarray(load);

        Result reference = bruteForce(load);

        LocalDateTime midnight = date.atStartOfDay();

        System.out.println("\n=== DISRUPTION ANALYSIS ===");

        System.out.println("Number of buckets: "
                           + load.length);

        System.out.println("Start index: " + result.left);

        System.out.println("End index: " + result.right);

        System.out.println("Start time: "
            + midnight.plusMinutes(result.left * 5L)
                      .format(Flight.FORMAT));

        System.out.println("End time: "
            + midnight.plusMinutes((result.right + 1) * 5L)
                      .format(Flight.FORMAT));

        System.out.println("Maximum disruption load: "
                           + result.sum);

        boolean match =
            result.sum == reference.sum &&
            result.left == reference.left &&
            result.right == reference.right;

        System.out.println("Reference comparison: "
                           + (match ? "PASS" : "FAIL"));
    }
}