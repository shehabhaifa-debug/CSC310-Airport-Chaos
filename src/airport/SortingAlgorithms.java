package airport;

import java.util.ArrayList;

public class SortingAlgorithms {

    public static ArrayList<Flight> countingSort(
            ArrayList<Flight> flights, boolean trace) {

        int n = flights.size();

        int[] count = new int[4];

        Flight[] output = new Flight[n];

        // Count each priority
        for (Flight flight : flights) {
            count[flight.priority]++;
        }

        if (trace) {
            System.out.println("Priority 1: " + count[1]);
            System.out.println("Priority 2: " + count[2]);
            System.out.println("Priority 3: " + count[3]);
        }

        // Calculate cumulative counts
        for (int i = 1; i < count.length; i++) {
            count[i] += count[i - 1];
        }

        // Traverse backwards to preserve stability
        for (int i = n - 1; i >= 0; i--) {

            Flight flight = flights.get(i);

            int position = count[flight.priority] - 1;

            output[position] = flight;

            count[flight.priority]--;
        }

        ArrayList<Flight> result = new ArrayList<>();

        for (Flight flight : output) {
            result.add(flight);
        }

        return result;
    }

    private static int characterKey(String id, int position) {

        if (position >= id.length())
            return 0;

        return id.charAt(position) + 1;
    }

    public static ArrayList<Flight> radixSort(
            ArrayList<Flight> flights, boolean trace) {

        ArrayList<Flight> result =
            new ArrayList<>(flights);

        int maxLength = 0;

        for (Flight flight : result) {

            if (flight.flightId.length() > maxLength)
                maxLength = flight.flightId.length();
        }

        // LSD: process rightmost character first
        for (int position = maxLength - 1;
                 position >= 0; position--) {

            int[] count = new int[129];

            Flight[] output = new Flight[result.size()];

            for (Flight flight : result) {

                int key = characterKey(
                    flight.flightId, position);

                count[key]++;
            }

            for (int i = 1; i < count.length; i++) {
                count[i] += count[i - 1];
            }

            for (int i = result.size() - 1; i >= 0; i--) {

                Flight flight = result.get(i);

                int key = characterKey(
                    flight.flightId, position);

                output[count[key] - 1] = flight;

                count[key]--;
            }

            result.clear();

            for (Flight flight : output) {
                result.add(flight);
            }

            if (trace) {

                System.out.println(
                    "Radix pass at position " + position);

                for (int i = 0;
                     i < Math.min(10, result.size()); i++) {

                    System.out.print(
                        result.get(i).flightId + " ");
                }

                System.out.println();
            }
        }

        return result;
    }

    public static boolean isPrioritySorted(
            ArrayList<Flight> flights) {

        for (int i = 1; i < flights.size(); i++) {

            if (flights.get(i - 1).priority >
                flights.get(i).priority)
                return false;
        }

        return true;
    }

    public static boolean isIdSorted(
            ArrayList<Flight> flights) {

        for (int i = 1; i < flights.size(); i++) {

            if (flights.get(i - 1).flightId.compareTo(
                    flights.get(i).flightId) > 0)
                return false;
        }

        return true;
    }
}